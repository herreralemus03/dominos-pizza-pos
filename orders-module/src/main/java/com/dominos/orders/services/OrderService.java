package com.dominos.orders.services;

import com.dominos.orders.entities.*;
import com.dominos.orders.models.*;
import com.dominos.orders.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderDeliveryRepository orderDeliveryRepository;
    private final OrderPaymentRepository orderPaymentRepository;
    private final OrderRefundRepository orderRefundRepository;
    private final OrderStatusHistoryRepository orderStatusHistoryRepository;

    // Order Operations
    @Transactional
    public OrderDto createOrder(CreateOrderRequest request) {
        Order order = Order.builder()
                .cashSession(new CashSession(request.getCashSessionId()))
                .orderNumber(generateOrderNumber())
                .userId(request.getUserId())
                .orderType(request.getOrderType())
                .customerName(request.getCustomerName())
                .customerEmail(request.getCustomerEmail())
                .customerPhone(request.getCustomerPhone())
                .customerNotes(request.getCustomerNotes())
                .promoCode(request.getPromoCode())
                .status("PENDING")
                .paymentStatus("PENDING")
                .subtotal(BigDecimal.ZERO)
                .taxAmount(BigDecimal.ZERO)
                .shippingCost(BigDecimal.ZERO)
                .discountAmount(BigDecimal.ZERO)
                .totalAmount(BigDecimal.ZERO)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        order = orderRepository.save(order);

        // Add order items
        BigDecimal subtotal = BigDecimal.ZERO;
        if (request.getItems() != null) {
            for (CreateOrderItemRequest itemRequest : request.getItems()) {
                OrderItem item = createOrderItem(order, itemRequest);
                subtotal = subtotal.add(item.getSubtotal());
            }
        }

        // Calculate totals
        order.setSubtotal(subtotal);
        order.setTotalAmount(subtotal.add(order.getTaxAmount()).add(order.getShippingCost()).subtract(order.getDiscountAmount()));
        order = orderRepository.save(order);

        // Add delivery info if provided
        if (request.getDelivery() != null) {
            createOrderDelivery(order, request.getDelivery());
        }

        // Record initial status
        recordStatusChange(order, null, "PENDING", null, "Order created");

        return toOrderDto(order);
    }

    public OrderDto getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
        return toOrderDto(order);
    }

    public OrderDto getOrderByNumber(String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new RuntimeException("Order not found with number: " + orderNumber));
        return toOrderDto(order);
    }

    public List<OrderDto> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserId(userId).stream()
                .map(this::toOrderDto)
                .collect(Collectors.toList());
    }

    public Page<OrderDto> getOrdersByUserId(Long userId, Pageable pageable) {
        return orderRepository.findByUserId(userId, pageable).map(this::toOrderDto);
    }

    public Page<OrderDto> getOrdersByCashSessionId(Long cashSessionId, Pageable pageable) {
        return orderRepository.findByCashSessionId(cashSessionId, pageable).map(this::toOrderDto);
    }

    public List<OrderDto> getOrdersByStatus(String status) {
        return orderRepository.findByStatus(status).stream()
                .map(this::toOrderDto)
                .collect(Collectors.toList());
    }

    public Page<OrderDto> getOrdersByStatus(String status, Pageable pageable) {
        return orderRepository.findByStatus(status, pageable).map(this::toOrderDto);
    }

    public List<OrderDto> getRecentOrders(int days) {
        LocalDateTime date = LocalDateTime.now().minusDays(days);
        return orderRepository.findRecentOrders(date).stream()
                .map(this::toOrderDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public OrderDto updateOrderStatus(Long orderId, String newStatus, Long changedBy, String reason) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));

        String previousStatus = order.getStatus();
        order.setStatus(newStatus);
        order.setUpdatedAt(LocalDateTime.now());

        if ("completed".equals(newStatus)) {
            order.setCompletedAt(LocalDateTime.now());
        } else if ("cancelled".equals(newStatus)) {
            order.setCancelledAt(LocalDateTime.now());
        }

        order = orderRepository.save(order);
        recordStatusChange(order, previousStatus, newStatus, changedBy, reason);

        return toOrderDto(order);
    }

    @Transactional
    public void cancelOrder(Long orderId, Long cancelledBy, String reason) {
        updateOrderStatus(orderId, "cancelled", cancelledBy, reason);
    }

    // Order Item Operations
    private OrderItem createOrderItem(Order order, CreateOrderItemRequest request) {
        BigDecimal subtotal = request.getUnitPrice().multiply(BigDecimal.valueOf(request.getQuantity()));

        OrderItem item = OrderItem.builder()
                .order(order)
                .sellingProductId(request.getSellingProductId())
                .sellingProductName(request.getSellingProductName())
                .quantity(request.getQuantity())
                .unitPrice(request.getUnitPrice())
                .subtotal(subtotal)
                .discountAmount(BigDecimal.ZERO)
                .taxAmount(BigDecimal.ZERO)
                .totalAmount(subtotal)
                .status("PENDING")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return orderItemRepository.save(item);
    }

    public List<OrderItemDto> getOrderItems(Long orderId) {
        return orderItemRepository.findByOrderId(orderId).stream()
                .map(this::toOrderItemDto)
                .collect(Collectors.toList());
    }

    // Delivery Operations
    private OrderDelivery createOrderDelivery(Order order, CreateOrderDeliveryRequest request) {
        OrderDelivery delivery = OrderDelivery.builder()
                .order(order)
                .deliveryAddress(request.getDeliveryAddress())
                .deliveryCity(request.getDeliveryCity())
                .deliveryState(request.getDeliveryState())
                .deliveryZipCode(request.getDeliveryZipCode())
                .deliveryCountry(request.getDeliveryCountry())
                .deliveryLatitude(request.getDeliveryLatitude())
                .deliveryLongitude(request.getDeliveryLongitude())
                .deliveryInstructions(request.getDeliveryInstructions())
                .deliveryStatus("PENDING")
                .deliveryFee(BigDecimal.ZERO)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return orderDeliveryRepository.save(delivery);
    }

    public OrderDeliveryDto getOrderDelivery(Long orderId) {
        return orderDeliveryRepository.findByOrderId(orderId)
                .map(this::toOrderDeliveryDto)
                .orElse(null);
    }

    @Transactional
    public OrderDeliveryDto assignDriver(Long orderId, Long driverId, String driverName, String driverPhone) {
        OrderDelivery delivery = orderDeliveryRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Delivery not found for order: " + orderId));

        delivery.setDriverId(driverId);
        delivery.setDriverName(driverName);
        delivery.setDriverPhone(driverPhone);
        delivery.setDeliveryStatus("assigned");
        delivery.setUpdatedAt(LocalDateTime.now());

        return toOrderDeliveryDto(orderDeliveryRepository.save(delivery));
    }

    @Transactional
    public OrderDeliveryDto updateDeliveryStatus(Long orderId, String status) {
        OrderDelivery delivery = orderDeliveryRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Delivery not found for order: " + orderId));

        delivery.setDeliveryStatus(status);
        delivery.setUpdatedAt(LocalDateTime.now());

        if ("delivered".equals(status)) {
            delivery.setActualDeliveryTime(LocalDateTime.now());
        }

        return toOrderDeliveryDto(orderDeliveryRepository.save(delivery));
    }

    public List<OrderDeliveryDto> getPendingDeliveries() {
        return orderDeliveryRepository.findPendingDeliveries().stream()
                .map(this::toOrderDeliveryDto)
                .collect(Collectors.toList());
    }

    // Payment Operations
    @Transactional
    public OrderPaymentDto addPayment(Long orderId, OrderPaymentDto paymentDto) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));

        OrderPayment payment = OrderPayment.builder()
                .order(order)
                .paymentMethodId(paymentDto.getPaymentMethodId())
                .paymentMethodName(paymentDto.getPaymentMethodName())
                .amount(paymentDto.getAmount())
                .currency(paymentDto.getCurrency() != null ? paymentDto.getCurrency() : "USD")
                .transactionId(paymentDto.getTransactionId())
                .authorizationCode(paymentDto.getAuthorizationCode())
                .paymentStatus("PENDING")
                .cardLastFour(paymentDto.getCardLastFour())
                .cardBrand(paymentDto.getCardBrand())
                .notes(paymentDto.getNotes())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return toOrderPaymentDto(orderPaymentRepository.save(payment));
    }

    @Transactional
    public OrderPaymentDto completePayment(Long paymentId, String transactionId, String authorizationCode) {
        OrderPayment payment = orderPaymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found with id: " + paymentId));

        payment.setPaymentStatus("completed");
        payment.setTransactionId(transactionId);
        payment.setAuthorizationCode(authorizationCode);
        payment.setPaymentDate(LocalDateTime.now());
        payment.setUpdatedAt(LocalDateTime.now());

        payment = orderPaymentRepository.save(payment);

        // Update order payment status if fully paid
        updateOrderPaymentStatus(payment.getOrder().getId());

        return toOrderPaymentDto(payment);
    }

    private void updateOrderPaymentStatus(Long orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order != null) {
            BigDecimal totalPaid = orderPaymentRepository.getTotalPaidAmount(orderId);
            if (totalPaid != null && totalPaid.compareTo(order.getTotalAmount()) >= 0) {
                order.setPaymentStatus("paid");
                order.setUpdatedAt(LocalDateTime.now());
                orderRepository.save(order);
            }
        }
    }

    public List<OrderPaymentDto> getOrderPayments(Long orderId) {
        return orderPaymentRepository.findByOrderId(orderId).stream()
                .map(this::toOrderPaymentDto)
                .collect(Collectors.toList());
    }

    // Refund Operations
    @Transactional
    public OrderRefundDto createRefund(Long orderId, OrderRefundDto refundDto) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));

        OrderRefund refund = OrderRefund.builder()
                .order(order)
                .amount(refundDto.getRefundAmount())
                .reason(refundDto.getRefundReason())
                .refundType(refundDto.getRefundType())
                .status("PENDING")
                .notes(refundDto.getNotes())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        if (refundDto.getPaymentId() != null) {
            OrderPayment payment = orderPaymentRepository.findById(refundDto.getPaymentId()).orElse(null);
            refund.setPayment(payment);
        }

        return toOrderRefundDto(orderRefundRepository.save(refund));
    }

    @Transactional
    public OrderRefundDto processRefund(Long refundId, Long processedBy, String transactionId) {
        OrderRefund refund = orderRefundRepository.findById(refundId)
                .orElseThrow(() -> new RuntimeException("Refund not found with id: " + refundId));

        refund.setStatus("completed");
        refund.setProcessedBy(processedBy);
        refund.setProcessedAt(LocalDateTime.now());
        refund.setTransactionId(transactionId);
        refund.setUpdatedAt(LocalDateTime.now());

        return toOrderRefundDto(orderRefundRepository.save(refund));
    }

    public List<OrderRefundDto> getOrderRefunds(Long orderId) {
        return orderRefundRepository.findByOrderId(orderId).stream()
                .map(this::toOrderRefundDto)
                .collect(Collectors.toList());
    }

    public List<OrderRefundDto> getPendingRefunds() {
        return orderRefundRepository.findPendingRefunds().stream()
                .map(this::toOrderRefundDto)
                .collect(Collectors.toList());
    }

    // Status History
    private void recordStatusChange(Order order, String previousStatus, String newStatus, Long changedBy, String reason) {
        OrderStatusHistory history = OrderStatusHistory.builder()
                .order(order)
                .previousStatus(previousStatus)
                .newStatus(newStatus)
                .changedBy(changedBy)
                .changeReason(reason)
                .createdAt(LocalDateTime.now())
                .build();

        orderStatusHistoryRepository.save(history);
    }

    public List<OrderStatusHistoryDto> getOrderStatusHistory(Long orderId) {
        return orderStatusHistoryRepository.findByOrderIdOrderByCreatedAtDesc(orderId).stream()
                .map(this::toOrderStatusHistoryDto)
                .collect(Collectors.toList());
    }

    // Helper methods
    private String generateOrderNumber() {
        return "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    // DTO Mappers
    private OrderDto toOrderDto(Order order) {
        List<OrderItemDto> itemDtos = null;
        if (order.getItems() != null && !order.getItems().isEmpty()) {
            itemDtos = order.getItems().stream()
                    .map(this::toOrderItemDto)
                    .collect(Collectors.toList());
        }

        return OrderDto.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .userId(order.getUserId())
                .subtotal(order.getSubtotal())
                .taxAmount(order.getTaxAmount())
                .shippingCost(order.getShippingCost())
                .discountAmount(order.getDiscountAmount())
                .totalAmount(order.getTotalAmount())
                .promotionId(order.getPromotionId())
                .promoCode(order.getPromoCode())
                .status(order.getStatus())
                .orderType(order.getOrderType())
                .paymentStatus(order.getPaymentStatus())
                .customerName(order.getCustomerName())
                .customerEmail(order.getCustomerEmail())
                .customerPhone(order.getCustomerPhone())
                .customerNotes(order.getCustomerNotes())
                .internalNotes(order.getInternalNotes())
                .cashSessionId(order.getCashSession() != null ? order.getCashSession().getId() : null)
                .orderDate(order.getCreatedAt())
                .completedAt(order.getCompletedAt())
                .cancelledAt(order.getCancelledAt())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .items(itemDtos)
                .build();
    }

    private OrderItemDto toOrderItemDto(OrderItem item) {
        return OrderItemDto.builder()
                .id(item.getId())
                .orderId(item.getOrder().getId())
                .sellingProductId(item.getSellingProductId())
                .sellingProductName(item.getSellingProductName())
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .subtotal(item.getSubtotal())
                .discountAmount(item.getDiscountAmount())
                .taxAmount(item.getTaxAmount())
                .totalAmount(item.getTotalAmount())
                .promotionId(item.getPromotionId())
                .promotionApplied(item.getPromotionApplied())
                .status(item.getStatus())
                .build();
    }

    private OrderDeliveryDto toOrderDeliveryDto(OrderDelivery delivery) {
        return OrderDeliveryDto.builder()
                .id(delivery.getId())
                .orderId(delivery.getOrder().getId())
                .deliveryAddress(delivery.getDeliveryAddress())
                .deliveryCity(delivery.getDeliveryCity())
                .deliveryState(delivery.getDeliveryState())
                .deliveryZipCode(delivery.getDeliveryZipCode())
                .deliveryCountry(delivery.getDeliveryCountry())
                .deliveryLatitude(delivery.getDeliveryLatitude())
                .deliveryLongitude(delivery.getDeliveryLongitude())
                .deliveryInstructions(delivery.getDeliveryInstructions())
                .driverId(delivery.getDriverId())
                .driverName(delivery.getDriverName())
                .driverPhone(delivery.getDriverPhone())
                .estimatedDeliveryTime(delivery.getEstimatedDeliveryTime())
                .actualDeliveryTime(delivery.getActualDeliveryTime())
                .deliveryStatus(delivery.getDeliveryStatus())
                .deliveryFee(delivery.getDeliveryFee())
                .build();
    }

    private OrderPaymentDto toOrderPaymentDto(OrderPayment payment) {
        return OrderPaymentDto.builder()
                .id(payment.getId())
                .cashSessionId(payment.getOrder().getCashSession().getId())
                .orderId(payment.getOrder().getId())
                .paymentMethodId(payment.getPaymentMethodId())
                .paymentMethodName(payment.getPaymentMethodName())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .transactionId(payment.getTransactionId())
                .authorizationCode(payment.getAuthorizationCode())
                .paymentStatus(payment.getPaymentStatus())
                .paymentDate(payment.getPaymentDate())
                .cardLastFour(payment.getCardLastFour())
                .cardBrand(payment.getCardBrand())
                .receiptUrl(payment.getReceiptUrl())
                .notes(payment.getNotes())
                .build();
    }

    private OrderRefundDto toOrderRefundDto(OrderRefund refund) {
        return OrderRefundDto.builder()
                .id(refund.getId())
                .orderId(refund.getOrder().getId())
                .paymentId(refund.getPayment() != null ? refund.getPayment().getId() : null)
                .refundAmount(refund.getAmount())
                .refundReason(refund.getReason())
                .refundType(refund.getRefundType())
                .refundStatus(refund.getStatus())
                .transactionId(refund.getTransactionId())
                .processedBy(refund.getProcessedBy())
                .processedAt(refund.getProcessedAt())
                .notes(refund.getNotes())
                .build();
    }

    private OrderStatusHistoryDto toOrderStatusHistoryDto(OrderStatusHistory history) {
        return OrderStatusHistoryDto.builder()
                .id(history.getId())
                .orderId(history.getOrder().getId())
                .previousStatus(history.getPreviousStatus())
                .newStatus(history.getNewStatus())
                .changedBy(history.getChangedBy())
                .changedByName(history.getChangedByName())
                .changeReason(history.getChangeReason())
                .notes(history.getNotes())
                .createdAt(history.getCreatedAt())
                .build();
    }
}
