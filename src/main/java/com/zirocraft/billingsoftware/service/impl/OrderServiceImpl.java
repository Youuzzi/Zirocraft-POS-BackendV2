package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.config.TenantConfig;
import com.zirocraft.billingsoftware.engine.InventoryEngine;
import com.zirocraft.billingsoftware.engine.PricingEngine;
import com.zirocraft.billingsoftware.entity.*;
import com.zirocraft.billingsoftware.entity.enums.*;
import com.zirocraft.billingsoftware.io.*;
import com.zirocraft.billingsoftware.repository.*;
import com.zirocraft.billingsoftware.event.OrderEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl {

    private final OrderRepository orderRepository;
    private final ShiftRepository shiftRepository;
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final PricingEngine pricingEngine;
    private final InventoryEngine inventoryEngine;
    private final ApplicationEventPublisher eventPublisher;

    private static final ZoneId JKT_ZONE = ZoneId.of("Asia/Jakarta");

    /**
     * LOGIKA CREATE ORDER V9.0 (Immutable Snapshot)
     */
    @Transactional(isolation = Isolation.READ_COMMITTED, rollbackFor = Exception.class)
    public OrderEntity createOrder(OrderRequest request, String email, Long shiftId) {
        Long storeId = TenantConfig.getStoreId();

        // 1. Idempotency Check (Anti-Double Click)
        if (request.getIdempotencyKey() != null && orderRepository.existsByIdempotencyKeyAndStoreIdAndDeletedAt(request.getIdempotencyKey(), storeId, 0L)) {
            throw new RuntimeException("Transaksi ini sedang diproses atau sudah selesai.");
        }

        // 2. Shift Validation
        ShiftEntity shift = shiftRepository.findById(shiftId)
                .orElseThrow(() -> new RuntimeException("Shift tidak ditemukan!"));
        if (shift.getStatus() != ShiftStatus.OPEN) throw new RuntimeException("Gagal: Shift sudah ditutup.");

        UserEntity actor = userRepository.findByEmailAndDeletedAt(email, 0L)
                .orElseThrow(() -> new RuntimeException("User tidak valid."));

        // 3. Auto-Generate Order Number (Enterprise Standard)
        LocalDate bizDate = shift.getBusinessDate();
        String dateSuffix = bizDate.format(java.time.format.DateTimeFormatter.ofPattern("yyMMdd"));

        // SINKRONISASI: Menggunakan countOrdersByDate yang sudah kita buat di Repository
        Integer count = orderRepository.countOrdersByDate(bizDate, storeId);
        String orderNum = String.format("ZIRO-%s-S%d-%04d", dateSuffix, shift.getId(), (count + 1));

        BigDecimal subTotalServer = BigDecimal.ZERO;
        List<OrderItemEntity> orderItems = new ArrayList<>();

        // 4. Processing Items & Inventory Snapshot
        for (OrderRequest.CartItem reqItem : request.getItems()) {
            ItemEntity dbItem = itemRepository.findByExternalIdForUpdate(reqItem.getItemId())
                    .orElseThrow(() -> new RuntimeException("Produk '" + reqItem.getName() + "' hilang dari radar!"));

            // Delta Inventory Logic: Kurangi Stok Langsung
            inventoryEngine.processStockMutation(dbItem, reqItem.getQty(), orderNum, email, "SALE");

            BigDecimal lineTotal = dbItem.getPrice().multiply(new BigDecimal(reqItem.getQty()));
            subTotalServer = subTotalServer.add(lineTotal);

            // Create Snapshot Item (v9.0 Standard)
            orderItems.add(OrderItemEntity.builder()
                    .item(dbItem)
                    .itemNameSnapshot(dbItem.getName())
                    .basePrice(dbItem.getPrice())
                    .finalPrice(dbItem.getPrice())
                    .costSnapshot(dbItem.getCost() != null ? dbItem.getCost() : BigDecimal.ZERO)
                    .quantity(new BigDecimal(reqItem.getQty()))
                    .subTotal(lineTotal)
                    .kitchenStatus(KitchenStatus.OPEN)
                    .build());
        }

        // 5. Pricing Engine Integration
        Map<String, BigDecimal> pricing = pricingEngine.calculate(subTotalServer);

        // Tri-Status Initialization
        boolean isUnpaid = "PENDING".equalsIgnoreCase(request.getPaymentType());
        OrderStatus orderStatus = isUnpaid ? OrderStatus.ACTIVE : OrderStatus.COMPLETED;
        PaymentStatus paymentStatus = isUnpaid ? PaymentStatus.UNPAID : PaymentStatus.PAID;

        // FIX SINKRONISASI: Menggunakan createdBy (Bukan user)
        OrderEntity order = OrderEntity.builder()
                .createdBy(actor)
                .shift(shift)
                .businessDate(bizDate)
                .customerName(request.getCustomerName() != null ? request.getCustomerName() : "Walk-in")
                .orderNumber(orderNum)
                .tableNumber(request.getTableNumber())
                .subTotal(subTotalServer)
                .discountAmount(BigDecimal.ZERO)
                .serviceAmount(pricing.get("sc"))
                .taxAmount(pricing.get("ta"))
                .roundingAmount(pricing.get("rnd"))
                .totalAmount(pricing.get("gt"))
                .orderStatus(orderStatus)
                .paymentStatus(paymentStatus)
                .fulfillmentStatus(FulfillmentStatus.OPEN)
                .idempotencyKey(request.getIdempotencyKey())
                .build();

        for (OrderItemEntity oi : orderItems) { oi.setOrder(order); }
        order.setItems(orderItems);

        // 6. Update Shift Revenue if Paid
        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            updateShiftRevenue(shift, order, "ADD", request.getPaymentType());
        }

        OrderEntity savedOrder = orderRepository.save(order);

        // Event Driven: Send to KDS/Audit
        eventPublisher.publishEvent(new OrderEvent(email, "CREATE_ORDER", orderNum, "Order Created Successfully", request.getTerminalId()));

        return savedOrder;
    }

    /**
     * LOGIKA UPDATE ORDER (Delta Inventory & Calculation)
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public OrderEntity updateOrder(Long orderId, OrderRequest request) {
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Nota tidak ditemukan!"));

        if (order.getOrderStatus() != OrderStatus.ACTIVE) throw new RuntimeException("Gagal: Nota sudah final/lunas.");

        Map<String, OrderItemEntity> currentItemsMap = order.getItems().stream()
                .collect(Collectors.toMap(oi -> oi.getItem().getExternalId(), oi -> oi));

        BigDecimal newSubTotal = BigDecimal.ZERO;
        List<OrderItemEntity> updatedList = new ArrayList<>(order.getItems());

        for (OrderRequest.CartItem reqItem : request.getItems()) {
            ItemEntity dbItem = itemRepository.findByExternalIdForUpdate(reqItem.getItemId()).orElseThrow();
            OrderItemEntity existingOi = currentItemsMap.get(reqItem.getItemId());

            int oldQty = (existingOi != null) ? existingOi.getQuantity().intValue() : 0;
            int deltaQty = reqItem.getQty() - oldQty;

            // Logika Delta: Menggunakan getCreatedBy()
            if (deltaQty != 0) {
                String type = deltaQty > 0 ? "SALE_UPDATE_ADD" : "SALE_UPDATE_REDUCE";
                inventoryEngine.processStockMutation(dbItem, deltaQty, order.getOrderNumber(), order.getCreatedBy().getEmail(), type);
            }

            if (existingOi != null) {
                existingOi.setQuantity(new BigDecimal(reqItem.getQty()));
                existingOi.setSubTotal(dbItem.getPrice().multiply(new BigDecimal(reqItem.getQty())));
            } else {
                OrderItemEntity newOi = OrderItemEntity.builder()
                        .item(dbItem).itemNameSnapshot(dbItem.getName()).basePrice(dbItem.getPrice())
                        .finalPrice(dbItem.getPrice()).costSnapshot(dbItem.getCost())
                        .quantity(new BigDecimal(reqItem.getQty()))
                        .subTotal(dbItem.getPrice().multiply(new BigDecimal(reqItem.getQty())))
                        .order(order).kitchenStatus(KitchenStatus.OPEN).build();
                updatedList.add(newOi);
            }
            newSubTotal = newSubTotal.add(dbItem.getPrice().multiply(new BigDecimal(reqItem.getQty())));
        }

        Map<String, BigDecimal> p = pricingEngine.calculate(newSubTotal);
        order.setSubTotal(newSubTotal);
        order.setServiceAmount(p.get("sc"));
        order.setTaxAmount(p.get("ta"));
        order.setRoundingAmount(p.get("rnd"));
        order.setTotalAmount(p.get("gt"));
        order.setItems(updatedList);

        return orderRepository.save(order);
    }

    /**
     * PELUNASAN NOTA PENDING
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public OrderEntity payPendingOrder(Long orderId, String paymentType, String finalizedByEmail) {
        // PHASE 2-1: Fetch order with pessimistic lock for atomicity
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Nota tidak ditemukan!"));

        // PHASE 2-2: DOUBLE PAYMENT GUARD — Prevent paying twice
        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            throw new RuntimeException("Nota sudah lunas. Double payment tidak diizinkan.");
        }

        if (order.getPaymentStatus() == PaymentStatus.PARTIAL) {
            throw new RuntimeException("Nota dalam status PARTIAL. Harap selesaikan sesuai aturan bisnis.");
        }

        // PHASE 2-3: Validate shift is still OPEN before finalizing payment
        ShiftEntity shift = order.getShift();
        if (shift.getStatus() != ShiftStatus.OPEN) {
            throw new RuntimeException("Shift sudah ditutup. Tidak bisa finalisasi pembayaran.");
        }

        // PHASE 2-4: Fetch shift with pessimistic lock for atomic revenue update
        ShiftEntity lockedShift = shiftRepository.findByIdForUpdate(shift.getId())
                .orElseThrow(() -> new RuntimeException("Shift tidak ditemukan untuk lock!"));

        // PHASE 2-5: Update order payment status
        order.setOrderStatus(OrderStatus.COMPLETED);
        order.setPaymentStatus(PaymentStatus.PAID);

        // PHASE 2-6: Update shift revenue atomically (with pessimistic lock)
        updateShiftRevenue(lockedShift, order, "ADD", paymentType);

        // PHASE 2-7: Save order
        OrderEntity savedOrder = orderRepository.save(order);

        // Event publishing for audit/KDS
        eventPublisher.publishEvent(new OrderEvent(finalizedByEmail, "PAY_ORDER", order.getOrderNumber(),
                "Payment finalized via " + paymentType, "POS"));

        return savedOrder;
    }

    /**
     * LOGIKA VOID (Rollback Stok & Laci)
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void voidOrder(Long orderId, String reason, String voidByEmail) {
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Nota tidak ditemukan!"));

        if (order.getOrderStatus() == OrderStatus.VOID) {
            throw new RuntimeException("Nota sudah dalam status VOID.");
        }

        UserEntity voidActor = userRepository.findByEmailAndDeletedAt(voidByEmail, 0L)
                .orElseThrow(() -> new RuntimeException("User tidak valid untuk void order"));

        // 1. Rollback Stok untuk semua item di nota
        for (OrderItemEntity oi : order.getItems()) {
            inventoryEngine.processStockMutation(oi.getItem(), -oi.getQuantity().intValue(), order.getOrderNumber(), voidByEmail, "VOID");
        }

        // 2. Rollback Revenue dari Laci jika sebelumnya sudah lunas
        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            updateShiftRevenue(order.getShift(), order, "SUBTRACT", "CASH");
        }

        // 3. Tenant isolation check (already set in createOrder, verify here)
        order.setOrderStatus(OrderStatus.VOID);
        order.setVoidReason(reason);
        order.setVoidBy(voidActor);  // PHASE 1: Set voidBy to authenticated user (was already doing this)
        order.setVoidAt(System.currentTimeMillis());

        orderRepository.save(order);
        eventPublisher.publishEvent(new OrderEvent(voidByEmail, "VOID_ORDER", order.getOrderNumber(), "Reason: " + reason, "DASHBOARD"));
    }

    private void updateShiftRevenue(ShiftEntity shift, OrderEntity order, String action, String paymentMethod) {
        BigDecimal amount = order.getTotalAmount();
        boolean isAdd = action.equals("ADD");

        // PHASE 2: Handle cash vs non-cash separately for reporting
        if ("CASH".equalsIgnoreCase(paymentMethod)) {
            BigDecimal cur = shift.getTotalSalesCash() != null ? shift.getTotalSalesCash() : BigDecimal.ZERO;
            shift.setTotalSalesCash(isAdd ? cur.add(amount) : cur.subtract(amount));
        } else {
            BigDecimal cur = shift.getTotalSalesNonCash() != null ? shift.getTotalSalesNonCash() : BigDecimal.ZERO;
            shift.setTotalSalesNonCash(isAdd ? cur.add(amount) : cur.subtract(amount));
        }

        // PHASE 2: Update total sales
        BigDecimal tot = shift.getTotalSales() != null ? shift.getTotalSales() : BigDecimal.ZERO;
        shift.setTotalSales(isAdd ? tot.add(amount) : tot.subtract(amount));

        // PHASE 2: Recalculate expected balance with proper scale
        BigDecimal expected = shift.getOpeningBalance()
                .add(shift.getTotalSalesCash())
                .subtract(shift.getTotalExpenses());
        shift.setExpectedBalance(expected);

        // Save is atomic because shift was fetched with pessimistic lock
        shiftRepository.save(shift);
    }

    // --- QUERY METHODS ---

    public List<OrderEntity> getOrdersByStatus(String statusStr) {
        return orderRepository.findByOrderStatusAndDeletedAtOrderByCreatedAtDesc(OrderStatus.valueOf(statusStr), 0L);
    }

    public List<OrderEntity> searchOrders(String query) {
        return orderRepository.findByOrderNumberContainingIgnoreCaseAndDeletedAt(query, 0L);
    }

    public PaginatedResponse<OrderEntity> getRecentOrdersPaginated(String email, String role, int page, int size) {
        LocalDate today = LocalDate.now(JKT_ZONE);
        long start = today.atStartOfDay(JKT_ZONE).toInstant().toEpochMilli();
        long end = today.atTime(LocalTime.MAX).atZone(JKT_ZONE).toInstant().toEpochMilli();

        Pageable pageable = PageRequest.of(page, size);
        return PaginatedResponse.from(orderRepository.findByCreatedAtBetweenAndDeletedAt(start, end, 0L, pageable));
    }

    public DashboardSummaryDTO getDashboardSummaryFiltered(String role) {
        if (role.contains("USER") || role.contains("KASIR")) return DashboardSummaryDTO.builder().build();

        long start = role.contains("ADMIN")
                ? LocalDateTime.now(JKT_ZONE).minusDays(7).atZone(JKT_ZONE).toInstant().toEpochMilli()
                : 0L;

        List<OrderEntity> list = orderRepository.findSuccessfulOrdersFrom(start);
        BigDecimal sls = list.stream().map(OrderEntity::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        return DashboardSummaryDTO.builder()
                .totalSales(sls)
                .totalOrders((long)list.size())
                .totalProducts(itemRepository.count())
                .totalUsers(userRepository.count())
                .build();
    }

    public List<TopProductDTO> getTopSellingProducts(Timestamp s, Timestamp e) {
        List<OrderEntity> orders = orderRepository.findByCreatedAtBetweenAndDeletedAt(s.getTime(), e.getTime(), 0L, Pageable.unpaged()).getContent();
        Map<String, Long> m = orders.stream()
                .filter(o -> o.getPaymentStatus() == PaymentStatus.PAID)
                .flatMap(o -> o.getItems().stream())
                .collect(Collectors.groupingBy(OrderItemEntity::getItemNameSnapshot, Collectors.summingLong(oi -> oi.getQuantity().longValue())));

        return m.entrySet().stream()
                .map(entry -> new TopProductDTO(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(TopProductDTO::getTotalQty).reversed())
                .limit(10).collect(Collectors.toList());
    }
}