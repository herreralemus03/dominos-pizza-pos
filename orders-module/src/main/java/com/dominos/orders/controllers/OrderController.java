package com.dominos.orders.controllers;

import com.dominos.orders.models.*;
import com.dominos.orders.services.OrderOrchestrationService;
import com.dominos.orders.services.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final OrderOrchestrationService orchestrationService;

    // Order endpoints
    @PostMapping
    public ResponseEntity<OrderDto> createOrder(@RequestBody CreateOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orchestrationService.createCompleteOrder(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDto> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    @GetMapping("/number/{orderNumber}")
    public ResponseEntity<OrderDto> getOrderByNumber(@PathVariable String orderNumber) {
        return ResponseEntity.ok(orderService.getOrderByNumber(orderNumber));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OrderDto>> getOrdersByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(orderService.getOrdersByUserId(userId));
    }

    @GetMapping("/user/{userId}/paged")
    public ResponseEntity<Page<OrderDto>> getOrdersByUserIdPaged(@PathVariable Long userId, Pageable pageable) {
        return ResponseEntity.ok(orderService.getOrdersByUserId(userId, pageable));
    }

    @GetMapping("/cash-session/{cashSessionId}")
    public ResponseEntity<Page<OrderDto>> getOrdersByCashSessionIdPaged(@PathVariable Long cashSessionId, Pageable pageable) {
        return ResponseEntity.ok(orderService.getOrdersByCashSessionId(cashSessionId, pageable));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<OrderDto>> getOrdersByStatus(@PathVariable String status) {
        return ResponseEntity.ok(orderService.getOrdersByStatus(status));
    }

    @GetMapping("/status/{status}/paged")
    public ResponseEntity<Page<OrderDto>> getOrdersByStatusPaged(@PathVariable String status, Pageable pageable) {
        return ResponseEntity.ok(orderService.getOrdersByStatus(status, pageable));
    }

    @GetMapping("/recent")
    public ResponseEntity<List<OrderDto>> getRecentOrders(@RequestParam(defaultValue = "7") int days) {
        return ResponseEntity.ok(orderService.getRecentOrders(days));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<OrderDto> updateOrderStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) Long changedBy,
            @RequestParam(required = false) String reason) {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, status, changedBy, reason));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<Void> cancelOrder(
            @PathVariable Long id,
            @RequestParam(required = false) Long cancelledBy,
            @RequestParam(required = false) String reason) {
        orderService.cancelOrder(id, cancelledBy, reason);
        return ResponseEntity.ok().build();
    }

    // Order Items endpoints
    @GetMapping("/{orderId}/items")
    public ResponseEntity<List<OrderItemDto>> getOrderItems(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderService.getOrderItems(orderId));
    }

    // Delivery endpoints
    @GetMapping("/{orderId}/delivery")
    public ResponseEntity<OrderDeliveryDto> getOrderDelivery(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderService.getOrderDelivery(orderId));
    }

    @PutMapping("/{orderId}/delivery/assign")
    public ResponseEntity<OrderDeliveryDto> assignDriver(
            @PathVariable Long orderId,
            @RequestParam Long driverId,
            @RequestParam String driverName,
            @RequestParam(required = false) String driverPhone) {
        return ResponseEntity.ok(orderService.assignDriver(orderId, driverId, driverName, driverPhone));
    }

    @PutMapping("/{orderId}/delivery/status")
    public ResponseEntity<OrderDeliveryDto> updateDeliveryStatus(
            @PathVariable Long orderId,
            @RequestParam String status) {
        return ResponseEntity.ok(orderService.updateDeliveryStatus(orderId, status));
    }

    @GetMapping("/deliveries/pending")
    public ResponseEntity<List<OrderDeliveryDto>> getPendingDeliveries() {
        return ResponseEntity.ok(orderService.getPendingDeliveries());
    }

    // Payment endpoints
    @PostMapping("/{orderId}/payments")
    public ResponseEntity<OrderPaymentDto> addPayment(
            @PathVariable Long orderId,
            @RequestBody OrderPaymentDto paymentDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.addPayment(orderId, paymentDto));
    }

    @PutMapping("/payments/{paymentId}/complete")
    public ResponseEntity<OrderPaymentDto> completePayment(
            @PathVariable Long paymentId,
            @RequestParam String transactionId,
            @RequestParam(required = false) String authorizationCode) {
        return ResponseEntity.ok(orderService.completePayment(paymentId, transactionId, authorizationCode));
    }

    @GetMapping("/{orderId}/payments")
    public ResponseEntity<List<OrderPaymentDto>> getOrderPayments(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderService.getOrderPayments(orderId));
    }

    // Refund endpoints
    @PostMapping("/{orderId}/refunds")
    public ResponseEntity<OrderRefundDto> createRefund(
            @PathVariable Long orderId,
            @RequestBody OrderRefundDto refundDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.createRefund(orderId, refundDto));
    }

    @PutMapping("/refunds/{refundId}/process")
    public ResponseEntity<OrderRefundDto> processRefund(
            @PathVariable Long refundId,
            @RequestParam Long processedBy,
            @RequestParam(required = false) String transactionId) {
        return ResponseEntity.ok(orderService.processRefund(refundId, processedBy, transactionId));
    }

    @GetMapping("/{orderId}/refunds")
    public ResponseEntity<List<OrderRefundDto>> getOrderRefunds(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderService.getOrderRefunds(orderId));
    }

    @GetMapping("/refunds/pending")
    public ResponseEntity<List<OrderRefundDto>> getPendingRefunds() {
        return ResponseEntity.ok(orderService.getPendingRefunds());
    }

    // Status History endpoint
    @GetMapping("/{orderId}/history")
    public ResponseEntity<List<OrderStatusHistoryDto>> getOrderStatusHistory(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderService.getOrderStatusHistory(orderId));
    }

    @PostMapping("/calculate")
    public ResponseEntity<OrderDto> calculateOrderTotal(@RequestBody CreateOrderRequest request) {
        return ResponseEntity.ok(orchestrationService.calculateOrderTotal(request));
    }

    @PostMapping("/{id}/payment")
    public ResponseEntity<OrderDto> processPayment(
            @PathVariable Long id,
            @RequestBody OrderPaymentDto paymentDto) {
        return ResponseEntity.ok(orchestrationService.processPayment(id, paymentDto));
    }
}
