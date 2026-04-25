package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.engine.InventoryEngine;
import com.zirocraft.billingsoftware.engine.PricingEngine;
import com.zirocraft.billingsoftware.entity.*;
import com.zirocraft.billingsoftware.io.*;
import com.zirocraft.billingsoftware.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@SuppressWarnings("SpellCheckingInspection")
public class OrderServiceImpl {

    private final OrderRepository orderRepository;
    private final ShiftRepository shiftRepository;
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final PricingEngine pricingEngine;
    private final InventoryEngine inventoryEngine;
    private final AuditServiceImpl auditService;

    private final ZoneId INDONESIA_ZONE = ZoneId.of("Asia/Jakarta");

    /**
     * CREATE ORDER: Membuat transaksi baru (Retail/BOM Aware).
     */
    @Transactional(isolation = Isolation.READ_COMMITTED, rollbackFor = Exception.class)
    public OrderEntity createOrder(OrderRequest request, String email, Long shiftId) {
        log.info("[ZIRO-LOG] Checkout Request: {} | Shift: {}", request.getCustomerName(), shiftId);

        if (request.getIdempotencyKey() != null && orderRepository.existsByIdempotencyKey(request.getIdempotencyKey())) {
            throw new RuntimeException("Transaksi ini sudah diproses.");
        }

        ShiftEntity shift = shiftRepository.findById(shiftId).orElseThrow(() -> new RuntimeException("Shift tidak ditemukan!"));
        if (!"OPEN".equals(shift.getStatus())) throw new RuntimeException("Shift sudah tutup!");

        List<OrderRequest.CartItem> sortedItems = request.getItems().stream()
                .sorted(Comparator.comparing(OrderRequest.CartItem::getName)).toList();

        BigDecimal subTotalServer = BigDecimal.ZERO;
        List<OrderItemEntity> orderItems = new ArrayList<>();
        String orderNum = "ZIRO-" + System.currentTimeMillis();

        for (OrderRequest.CartItem reqItem : sortedItems) {
            ItemEntity dbItem = itemRepository.findByNameForUpdate(reqItem.getName())
                    .orElseThrow(() -> new RuntimeException("Master item hilang: " + reqItem.getName()));

            inventoryEngine.processStockMutation(dbItem, reqItem.getQty(), orderNum, email, "SALE");

            BigDecimal lineTotal = dbItem.getPrice().multiply(new BigDecimal(reqItem.getQty()));
            subTotalServer = subTotalServer.add(lineTotal);

            orderItems.add(OrderItemEntity.builder()
                    .itemName(dbItem.getName()).price(dbItem.getPrice())
                    .quantity(reqItem.getQty()).subTotal(lineTotal).build());
        }

        Map<String, BigDecimal> pricing = pricingEngine.calculate(subTotalServer);

        OrderEntity order = OrderEntity.builder()
                .externalId(UUID.randomUUID().toString())
                .customerName(request.getCustomerName() == null || request.getCustomerName().isEmpty() ? "Walk-in" : request.getCustomerName())
                .orderNumber(orderNum).tableNumber(request.getTableNumber())
                .subTotal(subTotalServer).serviceCharge(pricing.get("sc")).taxAmount(pricing.get("ta"))
                .rounding(pricing.get("rnd")).totalAmount(pricing.get("gt"))
                .paymentType(request.getPaymentType()).userId(email).shiftId(shiftId)
                .status("PENDING".equals(request.getPaymentType()) ? "PENDING" : "COMPLETED")
                .idempotencyKey(request.getIdempotencyKey()).build();

        for(OrderItemEntity oi : orderItems) { oi.setOrder(order); }
        order.setItems(orderItems);

        if ("COMPLETED".equals(order.getStatus())) {
            shift.setTotalSales(shift.getTotalSales().add(order.getTotalAmount()));
            shiftRepository.save(shift);
        }

        return orderRepository.save(order);
    }

    /**
     * UPDATE ORDER: Menambah item (Identity Lockdown Terjamin).
     */
    @Transactional(isolation = Isolation.READ_COMMITTED, rollbackFor = Exception.class)
    public OrderEntity updateOrder(Long orderId, OrderRequest request) {
        OrderEntity order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("Nota tidak ditemukan!"));
        if (!"PENDING".equals(order.getStatus())) throw new RuntimeException("Nota lunas!");

        List<OrderRequest.CartItem> sortedItems = request.getItems().stream().sorted(Comparator.comparing(OrderRequest.CartItem::getName)).toList();
        Map<String, OrderItemEntity> currentItemsMap = order.getItems().stream().collect(Collectors.toMap(OrderItemEntity::getItemName, oi -> oi));

        BigDecimal cleanSubTotal = BigDecimal.ZERO;
        List<OrderItemEntity> updatedList = new ArrayList<>(order.getItems());

        for (OrderRequest.CartItem reqItem : sortedItems) {
            ItemEntity dbItem = itemRepository.findByNameForUpdate(reqItem.getName()).orElseThrow(() -> new RuntimeException("Item hilang!"));
            OrderItemEntity existingOi = currentItemsMap.get(reqItem.getName());
            int oldQty = (existingOi != null) ? existingOi.getQuantity() : 0;
            int deltaQty = reqItem.getQty() - oldQty;

            if (deltaQty != 0) {
                String type = deltaQty > 0 ? "SALE_UPDATE_ADD" : "SALE_UPDATE_REDUCE";
                inventoryEngine.processStockMutation(dbItem, deltaQty, order.getOrderNumber(), order.getUserId(), type);
            }

            if (existingOi != null) {
                existingOi.setQuantity(reqItem.getQty());
                existingOi.setSubTotal(dbItem.getPrice().multiply(new BigDecimal(reqItem.getQty())));
            } else {
                OrderItemEntity newOi = OrderItemEntity.builder().itemName(dbItem.getName()).price(dbItem.getPrice()).quantity(reqItem.getQty()).subTotal(dbItem.getPrice().multiply(new BigDecimal(reqItem.getQty()))).order(order).build();
                updatedList.add(newOi);
            }
            cleanSubTotal = cleanSubTotal.add(dbItem.getPrice().multiply(new BigDecimal(reqItem.getQty())));
        }

        Map<String, BigDecimal> p = pricingEngine.calculate(cleanSubTotal);
        order.setSubTotal(cleanSubTotal); order.setServiceCharge(p.get("sc")); order.setTaxAmount(p.get("ta"));
        order.setRounding(p.get("rnd")); order.setTotalAmount(p.get("gt")); order.setItems(updatedList);

        return orderRepository.save(order);
    }

    /**
     * VOID ORDER: Reversing Transaction (Full BOM Restore).
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void voidOrder(Long orderId, String reason, String adminEmail) {
        OrderEntity order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("Not found"));
        if ("VOID".equals(order.getStatus())) throw new RuntimeException("Sudah void");

        ShiftEntity shift = shiftRepository.findById(order.getShiftId()).orElseThrow(() -> new RuntimeException("Shift tidak ditemukan"));

        for (OrderItemEntity oi : order.getItems()) {
            ItemEntity it = itemRepository.findByNameForUpdate(oi.getItemName()).orElseThrow(() -> new RuntimeException("Item master hilang"));
            inventoryEngine.processStockMutation(it, -oi.getQuantity(), order.getOrderNumber(), adminEmail, "VOID");
        }

        if ("COMPLETED".equals(order.getStatus())) {
            shift.setTotalSales(shift.getTotalSales().subtract(order.getTotalAmount()));
            shiftRepository.save(shift);
        }

        order.setStatus("VOID"); order.setVoidReason(reason); order.setVoidBy(adminEmail); order.setVoidAt(new Timestamp(System.currentTimeMillis()));
        orderRepository.save(order);
        auditService.log(adminEmail, "VOID", order.getOrderNumber(), reason, "SERVER");
    }

    // =========================================================================
    // FIX LOGIC: FILTER BILL PENDING HANYA HARI INI
    // =========================================================================
    public List<OrderEntity> getOrdersByStatus(String status) {
        // Mendapatkan range waktu hari ini (00:00:00 sampai 23:59:59)
        LocalDate today = LocalDate.now(INDONESIA_ZONE);
        Timestamp start = Timestamp.valueOf(today.atStartOfDay());
        Timestamp end = Timestamp.valueOf(today.atTime(LocalTime.MAX));

        log.info("[ZIRO-LOG] Fetching orders with status: {} for date: {}", status, today);

        // Gunakan method repository baru yang memfilter Status DAN Tanggal
        return orderRepository.findByStatusAndCreatedAtBetweenOrderByIdDesc(status, start, end);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public OrderEntity payPendingOrder(Long orderId, String paymentType) {
        OrderEntity order = orderRepository.findById(orderId).orElseThrow();
        ShiftEntity shift = shiftRepository.findById(order.getShiftId()).orElseThrow();
        order.setStatus("COMPLETED"); order.setPaymentType(paymentType);
        shift.setTotalSales(shift.getTotalSales().add(order.getTotalAmount()));
        shiftRepository.save(shift);
        return orderRepository.save(order);
    }

    public List<OrderEntity> searchOrders(String query) {
        return orderRepository.findByOrderNumberContainingIgnoreCaseOrCustomerNameContainingIgnoreCaseOrderByIdDesc(query, query);
    }

    public List<TopProductDTO> getTopSellingProducts(Timestamp s, Timestamp e) {
        List<OrderEntity> orders = orderRepository.findByCreatedAtBetweenAndStatus(s, e, "COMPLETED");
        Map<String, Long> productCount = orders.stream()
                .flatMap(o -> o.getItems().stream())
                .collect(Collectors.groupingBy(OrderItemEntity::getItemName, Collectors.summingLong(OrderItemEntity::getQuantity)));

        return productCount.entrySet().stream()
                .map(entry -> new TopProductDTO(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(TopProductDTO::getTotalQty).reversed())
                .limit(10).collect(Collectors.toList());
    }

    public List<OrderEntity> getDashboardOrdersFiltered(String email, String role) {
        LocalDate today = LocalDate.now(INDONESIA_ZONE);
        Timestamp s = Timestamp.valueOf(today.atStartOfDay());
        Timestamp e = Timestamp.valueOf(today.atTime(LocalTime.MAX));
        if (role.equals("ROLE_USER")) return orderRepository.findByUserIdAndCreatedAtBetweenOrderByIdDesc(email, s, e, PageRequest.of(0, 5));
        return orderRepository.findByCreatedAtBetweenOrderByIdDesc(s, e);
    }

    public DashboardSummaryDTO getDashboardSummaryFiltered(String role) {
        if (role.equals("ROLE_USER")) return DashboardSummaryDTO.builder().totalSales(BigDecimal.ZERO).totalOrders(0L).totalProducts(0L).totalUsers(0L).build();
        Timestamp start = role.equals("ROLE_ADMIN") ? Timestamp.valueOf(LocalDateTime.now(INDONESIA_ZONE).minusDays(7)) : Timestamp.valueOf(LocalDateTime.of(2020, 1, 1, 0, 0));
        List<OrderEntity> list = orderRepository.findByCreatedAtBetweenOrderByIdDesc(start, Timestamp.valueOf(LocalDateTime.now(INDONESIA_ZONE)));
        BigDecimal sls = list.stream().filter(o -> "COMPLETED".equals(o.getStatus())).map(OrderEntity::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        return DashboardSummaryDTO.builder().totalSales(sls).totalOrders((long)list.size()).totalProducts(itemRepository.count()).totalUsers(userRepository.count()).build();
    }
}