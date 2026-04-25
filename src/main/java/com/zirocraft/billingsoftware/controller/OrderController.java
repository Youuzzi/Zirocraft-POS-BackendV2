package com.zirocraft.billingsoftware.controller;

import com.zirocraft.billingsoftware.entity.OrderEntity;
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

    @PostMapping("/create")
    public OrderEntity checkout(@RequestBody OrderRequest request,
                                @RequestParam String email,
                                @RequestParam Long shiftId) {
        return orderService.createOrder(request, email, shiftId);
    }

    @PutMapping("/update/{orderId}")
    @PreAuthorize("hasAnyAuthority('ROLE_OWNER', 'ROLE_ADMIN', 'ROLE_USER')")
    public ResponseEntity<OrderEntity> updateOrder(@PathVariable Long orderId,
                                                   @RequestBody OrderRequest request) {
        return ResponseEntity.ok(orderService.updateOrder(orderId, request));
    }

    @GetMapping("/pending")
    public List<OrderEntity> getPendingOrders() {
        return orderService.getOrdersByStatus("PENDING");
    }

    @PostMapping("/pay/{orderId}")
    public ResponseEntity<OrderEntity> payOrder(@PathVariable Long orderId,
                                                @RequestParam String paymentType) {
        return ResponseEntity.ok(orderService.payPendingOrder(orderId, paymentType));
    }

    @GetMapping("/recent")
    public List<OrderEntity> getRecentOrders(Authentication auth) {
        String email = auth.getName();
        String role = auth.getAuthorities().iterator().next().getAuthority();
        return orderService.getDashboardOrdersFiltered(email, role);
    }

    @GetMapping("/summary")
    public DashboardSummaryDTO getSummary(Authentication auth) {
        String role = auth.getAuthorities().iterator().next().getAuthority();
        return orderService.getDashboardSummaryFiltered(role);
    }

    @GetMapping("/search")
    public List<OrderEntity> search(@RequestParam String query) {
        return orderService.searchOrders(query);
    }

    @GetMapping("/top-products")
    @PreAuthorize("hasAnyAuthority('ROLE_OWNER', 'ROLE_ADMIN')")
    public List<TopProductDTO> getTopProducts(@RequestParam String start, @RequestParam String end) {
        Timestamp startTime = Timestamp.valueOf(start + " 00:00:00");
        Timestamp endTime = Timestamp.valueOf(end + " 23:59:59");
        return orderService.getTopSellingProducts(startTime, endTime);
    }

    @DeleteMapping("/void/{orderId}")
    @PreAuthorize("hasAnyAuthority('ROLE_OWNER', 'ROLE_ADMIN')")
    public ResponseEntity<String> voidOrder(@PathVariable Long orderId,
                                            @RequestParam String reason,
                                            @RequestParam String adminEmail) {
        orderService.voidOrder(orderId, reason, adminEmail);
        return ResponseEntity.ok("VOID BERHASIL");
    }
}