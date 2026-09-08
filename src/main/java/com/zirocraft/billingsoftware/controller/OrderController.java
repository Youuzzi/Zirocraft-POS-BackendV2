package com.zirocraft.billingsoftware.controller;

import com.zirocraft.billingsoftware.entity.OrderEntity;
import com.zirocraft.billingsoftware.entity.OrderItemEntity;
import com.zirocraft.billingsoftware.io.*;
import com.zirocraft.billingsoftware.service.impl.OrderServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.sql.Timestamp;
import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderServiceImpl orderService;

    /**
     * Buat order / checkout baru
     */
    @PostMapping("/create")
    public ResponseEntity<OrderEntity> checkout(@RequestBody OrderRequest request,
                                                @RequestParam Long shiftId,
                                                Authentication auth) {
        return ResponseEntity.ok(orderService.createOrder(request, auth.getName(), shiftId));
    }

    /**
     * Update item/kuantitas order ACTIVE
     */
    @PutMapping("/update/{orderId}")
    @PreAuthorize("hasAnyAuthority('ROLE_OWNER', 'ROLE_ADMIN', 'ROLE_USER')")
    public ResponseEntity<OrderEntity> updateOrder(@PathVariable Long orderId,
                                                   @RequestBody OrderRequest request) {
        return ResponseEntity.ok(orderService.updateOrder(orderId, request));
    }

    /**
     * Ambil daftar order PENDING
     */
    @GetMapping("/pending")
    public ResponseEntity<List<OrderEntity>> getPendingOrders() {
        return ResponseEntity.ok(orderService.getOrdersByStatus("PENDING"));
    }

    /**
     * Finalisasi pelunasan order PENDING
     */
    @PostMapping("/pay/{orderId}")
    public ResponseEntity<OrderEntity> payOrder(@PathVariable Long orderId,
                                                @RequestParam String paymentType,
                                                Authentication auth) {
        return ResponseEntity.ok(orderService.payPendingOrder(orderId, paymentType, auth.getName()));
    }

    /**
     * Riwayat order terbaru (paginated)
     */
    @GetMapping("/recent")
    public ResponseEntity<PaginatedResponse<OrderEntity>> getRecentOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        return ResponseEntity.ok(orderService.getRecentOrdersPaginated(page, size));
    }

    /**
     * Ringkasan statistik dashboard
     */
    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryDTO> getSummary(Authentication auth) {
        String role = auth.getAuthorities().iterator().next().getAuthority();
        return ResponseEntity.ok(orderService.getDashboardSummaryFiltered(role));
    }

    /**
     * Pencarian order berdasar nomor nota
     */
    @GetMapping("/search")
    public ResponseEntity<List<OrderEntity>> search(@RequestParam String query) {
        return ResponseEntity.ok(orderService.searchOrders(query));
    }

    /**
     * Laporan produk terlaris
     */
    @GetMapping("/top-products")
    @PreAuthorize("hasAnyAuthority('ROLE_OWNER', 'ROLE_ADMIN')")
    public ResponseEntity<List<TopProductDTO>> getTopProducts(@RequestParam String start, @RequestParam String end) {
        Timestamp startTime = Timestamp.valueOf(start + " 00:00:00");
        Timestamp endTime = Timestamp.valueOf(end + " 23:59:59");
        return ResponseEntity.ok(orderService.getTopSellingProducts(startTime, endTime));
    }

    /**
     * Pembatalan / Void order
     */
    @DeleteMapping("/void/{orderId}")
    @PreAuthorize("hasAnyAuthority('ROLE_OWNER', 'ROLE_ADMIN')")
    public ResponseEntity<String> voidOrder(@PathVariable Long orderId,
                                            @RequestParam String reason,
                                            Authentication auth) {
        orderService.voidOrder(orderId, reason, auth.getName());
        return ResponseEntity.ok("VOID BERHASIL");
    }

    /**
     * Phase 3: Update status dapur per item (KDS)
     */
    @PutMapping("/{orderId}/items/{itemId}/kitchen-status")
    @PreAuthorize("hasAnyAuthority('ROLE_USER', 'ROLE_ADMIN', 'ROLE_OWNER')")
    public ResponseEntity<OrderItemEntity> updateItemKitchenStatus(
            @PathVariable Long orderId,
            @PathVariable Long itemId,
            @RequestParam String status) {
        return ResponseEntity.ok(orderService.updateOrderItemKitchenStatus(orderId, itemId, status));
    }

    /**
     * Phase 3: Update status fulfillment order
     */
    @PutMapping("/{orderId}/fulfillment-status")
    @PreAuthorize("hasAnyAuthority('ROLE_USER', 'ROLE_ADMIN', 'ROLE_OWNER')")
    public ResponseEntity<OrderEntity> updateOrderFulfillmentStatus(
            @PathVariable Long orderId,
            @RequestParam String status) {
        return ResponseEntity.ok(orderService.updateOrderFulfillmentStatus(orderId, status));
    }
}