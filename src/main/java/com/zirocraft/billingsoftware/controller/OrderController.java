package com.zirocraft.billingsoftware.controller;

import com.zirocraft.billingsoftware.entity.OrderEntity;
import com.zirocraft.billingsoftware.entity.OrderItemEntity;
import com.zirocraft.billingsoftware.io.*;
import com.zirocraft.billingsoftware.service.impl.OrderServiceImpl;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.sql.Timestamp;
import java.util.List;

@Tag(name = "Orders", description = "Order Management - Creation, Payment, Fulfillment, and Void Operations")
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderServiceImpl orderService;

    /**
     * Buat order / checkout baru
     */
    @Operation(summary = "Create new order", description = "Checkout transaksi baru dengan idempotency & lock stok")
    @PostMapping("/create")
    public ResponseEntity<OrderEntity> checkout(@Valid @RequestBody OrderRequest request,
                                                @RequestParam Long shiftId,
                                                Authentication auth) {
        return ResponseEntity.ok(orderService.createOrder(request, auth.getName(), shiftId));
    }

    /**
     * Update item/kuantitas order ACTIVE
     */
    @Operation(summary = "Update order items", description = "Mengubah kuantitas atau item pada order bertipe ACTIVE")
    @PutMapping("/update/{orderId}")
    @PreAuthorize("hasAnyAuthority('ROLE_OWNER', 'ROLE_ADMIN', 'ROLE_SUPERVISOR', 'ROLE_KASIR')")
    public ResponseEntity<OrderEntity> updateOrder(@PathVariable Long orderId,
                                                   @Valid @RequestBody OrderRequest request) {
        return ResponseEntity.ok(orderService.updateOrder(orderId, request));
    }

    /**
     * Ambil daftar order PENDING
     */
    @Operation(summary = "Get pending orders", description = "Mengambil daftar order yang belum dilunasi")
    @GetMapping("/pending")
    public ResponseEntity<List<OrderEntity>> getPendingOrders() {
        return ResponseEntity.ok(orderService.getPendingOrders());
    }

    /**
     * Finalisasi pelunasan order PENDING
     */
    @Operation(summary = "Pay pending order", description = "Proses pelunasan transaksi pending")
    @PostMapping("/pay/{orderId}")
    public ResponseEntity<OrderEntity> payOrder(@PathVariable Long orderId,
                                                @RequestParam String paymentType,
                                                Authentication auth) {
        return ResponseEntity.ok(orderService.payPendingOrder(orderId, paymentType, auth.getName()));
    }

    /**
     * Riwayat order terbaru (paginated)
     */
    @Operation(summary = "Get recent orders", description = "Mendapatkan riwayat order terbaru dengan pagination")
    @GetMapping("/recent")
    public ResponseEntity<PaginatedResponse<OrderEntity>> getRecentOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        return ResponseEntity.ok(orderService.getRecentOrdersPaginated(page, size));
    }

    /**
     * Ringkasan statistik dashboard
     */
    @Operation(summary = "Get dashboard summary", description = "Statistik ringkasan penjualan sesuai role user")
    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryDTO> getSummary(Authentication auth) {
        String role = auth.getAuthorities().iterator().next().getAuthority();
        return ResponseEntity.ok(orderService.getDashboardSummaryFiltered(role));
    }

    /**
     * Pencarian order berdasar nomor nota
     */
    @Operation(summary = "Search orders", description = "Mencari order berdasarkan nomor nota/order number")
    @GetMapping("/search")
    public ResponseEntity<List<OrderEntity>> search(@RequestParam String query) {
        return ResponseEntity.ok(orderService.searchOrders(query));
    }

    /**
     * Laporan produk terlaris
     */
    @Operation(summary = "Get top products", description = "Laporan produk terlaris berdasarkan rentang tanggal")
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
    @Operation(summary = "Void order", description = "Membatalkan order dan mengembalikan stok barang")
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
    @Operation(summary = "Update kitchen status", description = "Update status dapur untuk item tertentu di KDS")
    @PutMapping("/{orderId}/items/{itemId}/kitchen-status")
    @PreAuthorize("hasAnyAuthority('ROLE_OWNER', 'ROLE_ADMIN', 'ROLE_SUPERVISOR', 'ROLE_WAITER', 'ROLE_KITCHEN')")
    public ResponseEntity<OrderItemEntity> updateItemKitchenStatus(
            @PathVariable Long orderId,
            @PathVariable Long itemId,
            @RequestParam String status) {
        return ResponseEntity.ok(orderService.updateOrderItemKitchenStatus(orderId, itemId, status));
    }

    /**
     * Phase 3: Update status fulfillment order
     */
    @Operation(summary = "Update fulfillment status", description = "Update status pengiriman/penyajian order")
    @PutMapping("/{orderId}/fulfillment-status")
    @PreAuthorize("hasAnyAuthority('ROLE_OWNER', 'ROLE_ADMIN', 'ROLE_SUPERVISOR', 'ROLE_KASIR', 'ROLE_WAITER', 'ROLE_KITCHEN')")
    public ResponseEntity<OrderEntity> updateOrderFulfillmentStatus(
            @PathVariable Long orderId,
            @RequestParam String status) {
        return ResponseEntity.ok(orderService.updateOrderFulfillmentStatus(orderId, status));
    }
}