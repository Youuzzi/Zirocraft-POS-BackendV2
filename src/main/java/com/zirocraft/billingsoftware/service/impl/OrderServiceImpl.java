package com.zirocraft.billingsoftware.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zirocraft.billingsoftware.config.StoreContext;
import com.zirocraft.billingsoftware.engine.InventoryEngine;
import com.zirocraft.billingsoftware.engine.PricingEngine;
import com.zirocraft.billingsoftware.entity.*;
import com.zirocraft.billingsoftware.entity.enums.*;
import com.zirocraft.billingsoftware.event.OrderEvent;
import com.zirocraft.billingsoftware.exception.BusinessException;
import com.zirocraft.billingsoftware.io.*;
import com.zirocraft.billingsoftware.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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
@SuppressWarnings({"SpellCheckingInspection", "unused"})
public class OrderServiceImpl {

    private final OrderRepository orderRepository;
    private final ShiftRepository shiftRepository;
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final PricingEngine pricingEngine;
    private final InventoryEngine inventoryEngine;
    private final ApplicationEventPublisher eventPublisher;
    private final ObjectMapper objectMapper;

    private static final ZoneId JKT_ZONE = ZoneId.of("Asia/Jakarta");

    // Create Order V9.0 (Immutable Snapshot - Tenant Isolated)
    @Transactional(isolation = Isolation.READ_COMMITTED, rollbackFor = Exception.class)
    public OrderEntity createOrder(OrderRequest request, String email, Long shiftId) {
        validateOrderRequest(request);
        Long storeId = StoreContext.getStoreId(); // [PHASE-1] Fail-closed store context
        String normalizedPaymentType = normalizePaymentType(request.getPaymentType());

        if (request.getIdempotencyKey() != null && orderRepository.existsByIdempotencyKeyAndStoreIdAndDeletedAt(request.getIdempotencyKey(), storeId, 0L)) {
            throw new BusinessException("Transaksi ini sedang diproses atau sudah selesai.");
        }

        // Serialize checkout with shift close/reconciliation. Acquire the shift lock before
        // inventory/item locks so every shift-affecting command follows the same lock order.
        ShiftEntity shift = shiftRepository.findByIdAndStoreIdForUpdate(shiftId, storeId)
                .orElseThrow(() -> new BusinessException("Shift tidak ditemukan!"));
        if (shift.getStatus() != ShiftStatus.OPEN) throw new BusinessException("Gagal: Shift sudah ditutup.");

        UserEntity actor = userRepository.findByStoreIdAndEmailAndDeletedAt(storeId, email, 0L)
                .orElseThrow(() -> new BusinessException("User tidak valid."));

        LocalDate bizDate = shift.getBusinessDate();
        String dateSuffix = bizDate.format(java.time.format.DateTimeFormatter.ofPattern("yyMMdd"));

        Integer count = orderRepository.countOrdersByDate(bizDate, storeId);
        String orderNum = String.format("ZIRO-%s-S%d-%04d", dateSuffix, shift.getId(), (count + 1));

        BigDecimal subTotalServer = BigDecimal.ZERO;
        List<OrderItemEntity> orderItems = new ArrayList<>();

        for (OrderRequest.CartItem reqItem : request.getItems()) {
            ItemEntity dbItem = itemRepository.findByStoreIdAndExternalIdForUpdate(storeId, reqItem.getItemId())
                    .orElseThrow(() -> new BusinessException("Produk '" + reqItem.getName() + "' hilang dari radar!"));

            inventoryEngine.processStockMutation(dbItem, reqItem.getQty(), orderNum, email, "SALE");

            BigDecimal lineTotal = dbItem.getPrice().multiply(new BigDecimal(reqItem.getQty()));
            subTotalServer = subTotalServer.add(lineTotal);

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

        Map<String, BigDecimal> pricing = pricingEngine.calculate(subTotalServer);

        boolean isUnpaid = "PENDING".equals(normalizedPaymentType);
        OrderStatus orderStatus = isUnpaid ? OrderStatus.ACTIVE : OrderStatus.COMPLETED;
        PaymentStatus paymentStatus = isUnpaid ? PaymentStatus.UNPAID : PaymentStatus.PAID;

        OrderEntity order = OrderEntity.builder()
                .storeId(storeId) // [PHASE-1] Explicit store boundary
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
                .paymentMethod(isUnpaid ? null : normalizedPaymentType)
                .fulfillmentStatus(FulfillmentStatus.OPEN)
                .idempotencyKey(request.getIdempotencyKey())
                .build();

        for (OrderItemEntity oi : orderItems) { oi.setOrder(order); }
        order.setItems(orderItems);

        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            updateShiftRevenue(shift, order, "ADD", normalizedPaymentType);
            generateReceiptSnapshot(order);
        }

        OrderEntity savedOrder = orderRepository.save(order);
        eventPublisher.publishEvent(new OrderEvent(email, "CREATE_ORDER", orderNum, "Order Created Successfully", request.getTerminalId(), storeId));

        return savedOrder;
    }

    // Update Order (Delta Inventory & Pessimistic Locking - Tenant Isolated)
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public OrderEntity updateOrder(Long orderId, OrderRequest request) {
        validateOrderRequest(request);
        Long storeId = StoreContext.getStoreId();
        Long shiftId = orderRepository.findShiftIdByIdAndStoreIdAndDeletedAt(orderId, storeId, 0L)
                .orElseThrow(() -> new BusinessException("Nota tidak ditemukan!"));
        ShiftEntity lockedShift = shiftRepository.findByIdAndStoreIdForUpdate(shiftId, storeId)
                .orElseThrow(() -> new BusinessException("Shift tidak ditemukan untuk lock!"));
        OrderEntity order = orderRepository.findByIdAndStoreIdAndDeletedAtForUpdate(orderId, storeId, 0L)
                .orElseThrow(() -> new BusinessException("Nota tidak ditemukan!"));

        if (order.getOrderStatus() != OrderStatus.ACTIVE) throw new BusinessException("Gagal: Nota sudah final/lunas. Tidak bisa diupdate.");

        Map<String, OrderItemEntity> currentItemsMap = order.getItems().stream()
                .collect(Collectors.toMap(oi -> oi.getItem().getExternalId(), oi -> oi));

        BigDecimal newSubTotal = BigDecimal.ZERO;


        for (OrderRequest.CartItem reqItem : request.getItems()) {
            ItemEntity dbItem = itemRepository.findByStoreIdAndExternalIdForUpdate(storeId, reqItem.getItemId())
                    .orElseThrow(() -> new BusinessException("Produk '" + reqItem.getName() + "' tidak ditemukan!"));

            OrderItemEntity existingOi = currentItemsMap.remove(reqItem.getItemId());

            int oldQty = (existingOi != null) ? existingOi.getQuantity().intValue() : 0;
            int deltaQty = reqItem.getQty() - oldQty;

            if (deltaQty != 0) {
                String type = deltaQty > 0 ? "SALE_UPDATE_ADD" : "SALE_UPDATE_REDUCE";
                inventoryEngine.processStockMutation(dbItem, deltaQty, order.getOrderNumber(), order.getCreatedBy().getEmail(), type);
            }

            if (existingOi != null) {
                existingOi.setQuantity(new BigDecimal(reqItem.getQty()));
                existingOi.setSubTotal(dbItem.getPrice().multiply(new BigDecimal(reqItem.getQty())));
            } else {
                OrderItemEntity newOi = OrderItemEntity.builder()
                        .item(dbItem)
                        .itemNameSnapshot(dbItem.getName())
                        .basePrice(dbItem.getPrice())
                        .finalPrice(dbItem.getPrice())
                        .costSnapshot(dbItem.getCost() != null ? dbItem.getCost() : BigDecimal.ZERO)
                        .quantity(new BigDecimal(reqItem.getQty()))
                        .subTotal(dbItem.getPrice().multiply(new BigDecimal(reqItem.getQty())))
                        .order(order)
                        .kitchenStatus(KitchenStatus.OPEN)
                        .build();
                order.getItems().add(newOi);
            }
            newSubTotal = newSubTotal.add(dbItem.getPrice().multiply(new BigDecimal(reqItem.getQty())));
        }

        // The request is the complete replacement cart: release every omitted line.
        for (OrderItemEntity removedOi : currentItemsMap.values()) {
            String externalId = removedOi.getItem().getExternalId();
            ItemEntity dbItem = itemRepository.findByStoreIdAndExternalIdForUpdate(storeId, externalId)
                    .orElseThrow(() -> new BusinessException("Produk order tidak ditemukan saat pengembalian stok."));
            inventoryEngine.processStockMutation(
                    dbItem,
                    -removedOi.getQuantity().intValue(),
                    order.getOrderNumber(),
                    order.getCreatedBy().getEmail(),
                    "SALE_UPDATE_REMOVE"
            );
            order.getItems().remove(removedOi);
        }

        Map<String, BigDecimal> p = pricingEngine.calculate(newSubTotal);
        order.setSubTotal(newSubTotal);
        order.setServiceAmount(p.get("sc"));
        order.setTaxAmount(p.get("ta"));
        order.setRoundingAmount(p.get("rnd"));
        order.setTotalAmount(p.get("gt"));


        return orderRepository.save(order);
    }

    // Pelunasan Nota Pending
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public OrderEntity payPendingOrder(Long orderId, String paymentType, String finalizedByEmail) {
        Long storeId = StoreContext.getStoreId();
        Long shiftId = orderRepository.findShiftIdByIdAndStoreIdAndDeletedAt(orderId, storeId, 0L)
                .orElseThrow(() -> new BusinessException("Nota tidak ditemukan!"));
        ShiftEntity lockedShift = shiftRepository.findByIdAndStoreIdForUpdate(shiftId, storeId)
                .orElseThrow(() -> new BusinessException("Shift tidak ditemukan untuk lock!"));
        OrderEntity order = orderRepository.findByIdAndStoreIdAndDeletedAtForUpdate(orderId, storeId, 0L)
                .orElseThrow(() -> new BusinessException("Nota tidak ditemukan!"));

        String normalizedPaymentType = normalizePaymentType(paymentType);
        if ("PENDING".equals(normalizedPaymentType)) {
            throw new BusinessException("Metode pembayaran harus berupa metode pembayaran yang valid.");
        }
        if (order.getOrderStatus() != OrderStatus.ACTIVE) {
            throw new BusinessException("Hanya order ACTIVE yang dapat dilunasi.");
        }

        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            throw new BusinessException("Nota sudah lunas. Double payment tidak diizinkan.");
        }

        if (order.getPaymentStatus() == PaymentStatus.PARTIAL) {
            throw new BusinessException("Nota dalam status PARTIAL. Harap selesaikan sesuai aturan bisnis.");
        }

        if (lockedShift.getStatus() != ShiftStatus.OPEN) {
            throw new BusinessException("Shift sudah ditutup. Tidak bisa finalisasi pembayaran.");
        }

        order.setOrderStatus(OrderStatus.COMPLETED);
        order.setPaymentStatus(PaymentStatus.PAID);
        order.setPaymentMethod(normalizedPaymentType);

        updateShiftRevenue(lockedShift, order, "ADD", normalizedPaymentType);
        generateReceiptSnapshot(order);

        OrderEntity savedOrder = orderRepository.save(order);
        eventPublisher.publishEvent(new OrderEvent(finalizedByEmail, "PAY_ORDER", order.getOrderNumber(),
                "Payment finalized via " + paymentType, "POS", storeId));

        return savedOrder;
    }

    // Logika Void (Rollback Stok & Laci)
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void voidOrder(Long orderId, String reason, String voidByEmail) {
        Long storeId = StoreContext.getStoreId();
        Long shiftId = orderRepository.findShiftIdByIdAndStoreIdAndDeletedAt(orderId, storeId, 0L)
                .orElseThrow(() -> new BusinessException("Nota tidak ditemukan!"));
        ShiftEntity lockedShift = shiftRepository.findByIdAndStoreIdForUpdate(shiftId, storeId)
                .orElseThrow(() -> new BusinessException("Shift tidak ditemukan untuk lock!"));
        OrderEntity order = orderRepository.findByIdAndStoreIdAndDeletedAtForUpdate(orderId, storeId, 0L)
                .orElseThrow(() -> new BusinessException("Nota tidak ditemukan!"));

        if (order.getOrderStatus() == OrderStatus.VOID) {
            throw new BusinessException("Nota sudah dalam status VOID.");
        }

        UserEntity voidActor = userRepository.findByStoreIdAndEmailAndDeletedAt(storeId, voidByEmail, 0L)
                .orElseThrow(() -> new BusinessException("User tidak valid untuk void order"));

        for (OrderItemEntity oi : order.getItems()) {
            inventoryEngine.processStockMutation(oi.getItem(), -oi.getQuantity().intValue(), order.getOrderNumber(), voidByEmail, "VOID");
        }

        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            if (order.getPaymentMethod() == null) {
                throw new IllegalStateException(
                        "Metode pembayaran nota " + order.getOrderNumber() + " tidak tercatat."
                );
            }
            updateShiftRevenue(lockedShift, order, "SUBTRACT", order.getPaymentMethod());
        }

        order.setOrderStatus(OrderStatus.VOID);
        order.setVoidReason(reason);
        order.setVoidBy(voidActor);
        order.setVoidAt(System.currentTimeMillis());

        orderRepository.save(order);
        eventPublisher.publishEvent(new OrderEvent(voidByEmail, "VOID_ORDER", order.getOrderNumber(), "Reason: " + reason, "DASHBOARD", storeId));
    }

    // Update Status Kitchen Item
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public OrderItemEntity updateOrderItemKitchenStatus(Long orderId, Long itemId, String newStatusStr) {
        Long storeId = StoreContext.getStoreId();
        Long shiftId = orderRepository.findShiftIdByIdAndStoreIdAndDeletedAt(orderId, storeId, 0L)
                .orElseThrow(() -> new BusinessException("Nota tidak ditemukan!"));
        ShiftEntity lockedShift = shiftRepository.findByIdAndStoreIdForUpdate(shiftId, storeId)
                .orElseThrow(() -> new BusinessException("Shift tidak ditemukan untuk lock!"));
        OrderEntity order = orderRepository.findByIdAndStoreIdAndDeletedAtForUpdate(orderId, storeId, 0L)
                .orElseThrow(() -> new BusinessException("Nota tidak ditemukan!"));

        if (order.getOrderStatus() != OrderStatus.ACTIVE) {
            throw new BusinessException("Hanya order ACTIVE yang bisa diupdate status dapur.");
        }

        KitchenStatus newStatus = KitchenStatus.valueOf(newStatusStr.toUpperCase());
        OrderItemEntity item = order.getItems().stream()
                .filter(oi -> oi.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new BusinessException("Item tidak ditemukan di order ini!"));

        KitchenStatus oldStatus = item.getKitchenStatus();
        item.setKitchenStatus(newStatus);

        String statusChange = String.format("%s → %s", oldStatus, newStatus);
        eventPublisher.publishEvent(new OrderEvent(
                item.getOrder().getCreatedBy().getEmail(),
                "UPDATE_KITCHEN_STATUS",
                order.getOrderNumber(),
                "Item: " + item.getItemNameSnapshot() + " | " + statusChange,
                "KDS",
                storeId
        ));
        return item;
    }

    // Update Status Fulfillment Order
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public OrderEntity updateOrderFulfillmentStatus(Long orderId, String newStatusStr) {
        Long storeId = StoreContext.getStoreId();
        Long shiftId = orderRepository.findShiftIdByIdAndStoreIdAndDeletedAt(orderId, storeId, 0L)
                .orElseThrow(() -> new BusinessException("Nota tidak ditemukan!"));
        ShiftEntity lockedShift = shiftRepository.findByIdAndStoreIdForUpdate(shiftId, storeId)
                .orElseThrow(() -> new BusinessException("Shift tidak ditemukan untuk lock!"));
        OrderEntity order = orderRepository.findByIdAndStoreIdAndDeletedAtForUpdate(orderId, storeId, 0L)
                .orElseThrow(() -> new BusinessException("Nota tidak ditemukan!"));

        if (order.getOrderStatus() != OrderStatus.ACTIVE) {
            throw new BusinessException("Hanya order ACTIVE yang bisa diupdate fulfillment status.");
        }

        FulfillmentStatus newStatus = FulfillmentStatus.valueOf(newStatusStr.toUpperCase());
        FulfillmentStatus oldStatus = order.getFulfillmentStatus();

        if (newStatus.ordinal() < oldStatus.ordinal()) {
            throw new BusinessException("Status fulfillment tidak boleh mundur! " + oldStatus + " → " + newStatus);
        }

        order.setFulfillmentStatus(newStatus);

        eventPublisher.publishEvent(new OrderEvent(
                order.getCreatedBy().getEmail(),
                "UPDATE_FULFILLMENT",
                order.getOrderNumber(),
                oldStatus + " → " + newStatus,
                "DASHBOARD",
                storeId
        ));
        return orderRepository.save(order);
    }

    // Generate Receipt Snapshot JSON
    private void generateReceiptSnapshot(OrderEntity order) {
        try {
            var items = new ArrayList<>();
            if (order.getItems() != null) {
                for (OrderItemEntity oi : order.getItems()) {
                    var itemData = new LinkedHashMap<String, Object>();
                    itemData.put("itemName", oi.getItemNameSnapshot());
                    itemData.put("qty", oi.getQuantity());
                    itemData.put("basePrice", oi.getBasePrice());
                    itemData.put("finalPrice", oi.getFinalPrice());
                    itemData.put("subTotal", oi.getSubTotal());
                    items.add(itemData);
                }
            }

            Map<String, Object> receipt = new LinkedHashMap<>();
            receipt.put("orderNumber", order.getOrderNumber());
            receipt.put("businessDate", order.getBusinessDate());
            receipt.put("customerName", order.getCustomerName());
            receipt.put("tableNumber", order.getTableNumber());
            receipt.put("createdAt", order.getCreatedAt());
            receipt.put("createdBy", order.getCreatedBy() != null ? order.getCreatedBy().getName() : "System");
            receipt.put("items", items);
            receipt.put("subTotal", order.getSubTotal());
            receipt.put("tax", order.getTaxAmount());
            receipt.put("service", order.getServiceAmount());
            receipt.put("discount", order.getDiscountAmount());
            receipt.put("rounding", order.getRoundingAmount());
            receipt.put("total", order.getTotalAmount());
            receipt.put("paymentStatus", order.getPaymentStatus());
            receipt.put("fulfillmentStatus", order.getFulfillmentStatus());
            receipt.put("orderStatus", order.getOrderStatus());

            String receiptJson = objectMapper.writeValueAsString(receipt);
            order.setReceiptSnapshotJson(receiptJson);
        } catch (Exception e) {
            log.warn("Gagal membuat receipt snapshot untuk order {}: {}", order.getOrderNumber(), e.getMessage());
        }
    }

    private void validateOrderRequest(OrderRequest request) {
        if (request == null || request.getItems() == null || request.getItems().isEmpty()) {
            throw new BusinessException("Keranjang belanja tidak boleh kosong.");
        }

        Set<String> itemIds = new HashSet<>();
        for (OrderRequest.CartItem item : request.getItems()) {
            if (item == null || item.getItemId() == null || item.getItemId().isBlank()) {
                throw new BusinessException("Setiap item harus memiliki ID produk yang valid.");
            }
            if (item.getQty() == null || item.getQty() <= 0) {
                throw new BusinessException("Kuantitas setiap item harus lebih besar dari nol.");
            }
            if (!itemIds.add(item.getItemId())) {
                throw new BusinessException("Produk yang sama tidak boleh dikirim lebih dari sekali dalam satu keranjang.");
            }
        }
    }

    private String normalizePaymentType(String paymentType) {
        if (paymentType == null || paymentType.isBlank()) {
            throw new BusinessException("Tipe pembayaran wajib diisi.");
        }

        String normalized = paymentType.trim().toUpperCase(Locale.ROOT);
        if ("PENDING".equals(normalized)) {
            return normalized;
        }

        try {
            return PaymentMethod.valueOf(normalized).name();
        } catch (IllegalArgumentException exception) {
            throw new BusinessException("Metode pembayaran tidak valid.");
        }
    }

    private void updateShiftRevenue(ShiftEntity shift, OrderEntity order, String action, String paymentMethod) {
        BigDecimal amount = order.getTotalAmount();
        boolean isAdd = action.equals("ADD");

        if ("CASH".equalsIgnoreCase(paymentMethod)) {
            BigDecimal cur = shift.getTotalSalesCash() != null ? shift.getTotalSalesCash() : BigDecimal.ZERO;
            shift.setTotalSalesCash(isAdd ? cur.add(amount) : cur.subtract(amount));
        } else {
            BigDecimal cur = shift.getTotalSalesNonCash() != null ? shift.getTotalSalesNonCash() : BigDecimal.ZERO;
            shift.setTotalSalesNonCash(isAdd ? cur.add(amount) : cur.subtract(amount));
        }

        BigDecimal tot = shift.getTotalSales() != null ? shift.getTotalSales() : BigDecimal.ZERO;
        shift.setTotalSales(isAdd ? tot.add(amount) : tot.subtract(amount));

        BigDecimal expected = shift.getOpeningBalance()
                .add(shift.getTotalSalesCash())
                .subtract(shift.getTotalExpenses());
        shift.setExpectedBalance(expected);

        shiftRepository.save(shift);
    }

    // --- QUERY METHODS (TENANT ISOLATED) ---

    public List<OrderEntity> getOrdersByFulfillmentStatus(FulfillmentStatus status) {
        Long storeId = StoreContext.getStoreId();
        return orderRepository.findByStoreIdAndOrderStatusAndFulfillmentStatusAndDeletedAtOrderByCreatedAtDesc(
                storeId, OrderStatus.ACTIVE, status, 0L);
    }

    public List<OrderEntity> getOrdersByStatus(String statusStr) {
        Long storeId = StoreContext.getStoreId();
        return orderRepository.findByStoreIdAndOrderStatusAndDeletedAtOrderByCreatedAtDesc(
                storeId, OrderStatus.valueOf(statusStr), 0L);
    }

    public List<OrderEntity> getPendingOrders() {
        Long storeId = StoreContext.getStoreId();
        return orderRepository.findByStoreIdAndOrderStatusAndPaymentStatusInAndDeletedAtOrderByCreatedAtDesc(
                storeId, OrderStatus.ACTIVE, List.of(PaymentStatus.UNPAID, PaymentStatus.PARTIAL), 0L);
    }

    public List<OrderEntity> searchOrders(String query) {
        Long storeId = StoreContext.getStoreId();
        return orderRepository.findByStoreIdAndOrderNumberContainingIgnoreCaseAndDeletedAt(storeId, query, 0L);
    }

    public PaginatedResponse<OrderEntity> getRecentOrdersPaginated(int page, int size) {
        Long storeId = StoreContext.getStoreId();
        LocalDate today = LocalDate.now(JKT_ZONE);
        long start = today.atStartOfDay(JKT_ZONE).toInstant().toEpochMilli();
        long end = today.atTime(LocalTime.MAX).atZone(JKT_ZONE).toInstant().toEpochMilli();

        Pageable pageable = PageRequest.of(page, size);
        return PaginatedResponse.from(orderRepository.findByStoreIdAndCreatedAtBetweenAndDeletedAt(storeId, start, end, 0L, pageable));
    }

    public DashboardSummaryDTO getDashboardSummaryFiltered(String role) {
        if (role.contains("USER") || role.contains("KASIR")) return DashboardSummaryDTO.builder().build();

        Long storeId = StoreContext.getStoreId();

        long start = role.contains("ADMIN")
                ? LocalDateTime.now(JKT_ZONE).minusDays(7).atZone(JKT_ZONE).toInstant().toEpochMilli()
                : 0L;

        List<OrderEntity> list = orderRepository.findSuccessfulOrdersFrom(start, storeId);
        BigDecimal sls = list.stream().map(OrderEntity::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        return DashboardSummaryDTO.builder()
                .totalSales(sls)
                .totalOrders((long) list.size())
                .totalProducts(itemRepository.countByStoreIdAndDeletedAt(storeId, 0L))
                .totalUsers(userRepository.countByStoreIdAndDeletedAt(storeId, 0L))
                .build();
    }

    public List<TopProductDTO> getTopSellingProducts(Timestamp s, Timestamp e) {
        Long storeId = StoreContext.getStoreId();
        List<OrderEntity> orders = orderRepository.findByStoreIdAndCreatedAtBetweenAndDeletedAt(storeId, s.getTime(), e.getTime(), 0L, Pageable.unpaged()).getContent();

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