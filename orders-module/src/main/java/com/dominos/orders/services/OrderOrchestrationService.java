package com.dominos.orders.services;

import com.dominos.catalogs.entities.PaymentMethod;
import com.dominos.catalogs.repositories.PaymentMethodRepository;
import com.dominos.orders.entities.*;
import com.dominos.orders.models.*;
import com.dominos.orders.repositories.*;
import com.dominos.products.entities.Promotion;
import com.dominos.products.entities.SellingProduct;
import com.dominos.products.entities.SellingProductOption;
import com.dominos.products.repositories.PromotionRepository;
import com.dominos.products.repositories.SellingProductOptionRepository;
import com.dominos.products.repositories.SellingProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderOrchestrationService {

    private final OrderRepository orderRepository;
    private final CashSessionRepository cashSessionRepository;
    private final SellingProductRepository productRepository;
    private final SellingProductOptionRepository productOptionRepository;
    private final PromotionRepository promotionRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final TicketPrinterService ticketPrinterService;
    private final TicketGeneratorService ticketGeneratorService;
    private static final BigDecimal TAX_RATE = new BigDecimal("0.13"); // 13% impuesto

    @Transactional
    public OrderDto createCompleteOrder(CreateOrderRequest request) {
        // 1. Validar que haya sesión de caja abierta (si es necesario)
        CashSession cashSession = null;
        if (request.getCashSessionId() != null) {
            // Si viene cashSessionId en el request, buscar esa sesión específica
            cashSession = cashSessionRepository.findById(request.getCashSessionId())
                    .orElseThrow(() -> new RuntimeException("Cash session not found: " + request.getCashSessionId()));
            if (!"OPEN".equals(cashSession.getStatus())) {
                throw new RuntimeException("Cash session is not open");
            }
        } else if (request.getRequiresCashSession() != null && request.getRequiresCashSession()) {
            // Si requiere sesión pero no viene el ID, buscar la última sesión abierta
            cashSession = cashSessionRepository.findLatestOpenSession()
                    .orElseThrow(() -> new RuntimeException("No open cash session. Please open a cash session first."));
        }

        // 2. Validar productos y calcular subtotal
        BigDecimal subtotal = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        // Validar que hay items en la orden
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new RuntimeException("Order must have at least one item");
        }

        for (CreateOrderItemRequest itemReq : request.getItems()) {
            SellingProduct product = productRepository.findById(itemReq.getSellingProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found: " + itemReq.getSellingProductId()));

            // Validar que el producto tiene nombre
            String productName = product.getName();
            if (productName == null || productName.trim().isEmpty()) {
                throw new RuntimeException("Product name is null or empty for product ID: " + product.getId() +
                        ". Please update the product in the database.");
            }

            // Validar stock (solo si el producto tiene control de stock)
            Integer stockQty = product.getStockQuantity() != null ? product.getStockQuantity() : Integer.MAX_VALUE;
            if (stockQty < itemReq.getQuantity()) {
                throw new RuntimeException("Insufficient stock for product: " + product.getName());
            }

            // Usar el precio del request si viene (puede incluir opciones), sino usar el
            // precio del producto
            BigDecimal baseUnitPrice = itemReq.getUnitPrice() != null ? itemReq.getUnitPrice() : product.getSellingPrice();

            // Calcular el precio de las opciones/extras consultando el catálogo
            BigDecimal optionsTotal = BigDecimal.ZERO;
            List<OrderItemOption> itemOptions = new ArrayList<>();

            if (itemReq.getOptions() != null && !itemReq.getOptions().isEmpty()) {
                for (CreateOrderItemOptionRequest optionReq : itemReq.getOptions()) {
                    // Buscar la opción en el catálogo
                    SellingProductOption catalogOption = productOptionRepository.findById(optionReq.getSellingProductOptionId())
                            .orElseThrow(() -> new RuntimeException("Option not found: " + optionReq.getSellingProductOptionId()));

                    // Validar que la opción esté activa
                    if (!Boolean.TRUE.equals(catalogOption.getActive())) {
                        throw new RuntimeException("Option is not active: " + catalogOption.getOptionName());
                    }

                    int optQty = optionReq.getQuantity() != null ? optionReq.getQuantity() : 1;
                    BigDecimal optUnitPrice = catalogOption.getAdditionalPrice() != null
                            ? catalogOption.getAdditionalPrice()
                            : BigDecimal.ZERO;
                    BigDecimal optSubtotal = optUnitPrice.multiply(new BigDecimal(optQty));

                    OrderItemOption option = OrderItemOption.builder()
                            .sellingProductOptionId(catalogOption.getId())
                            .optionGroup(catalogOption.getOptionGroup())
                            .optionName(catalogOption.getOptionName())
                            .quantity(optQty)
                            .unitPrice(optUnitPrice)
                            .subtotal(optSubtotal)
                            .build();

                    itemOptions.add(option);
                    // Multiplicar por la cantidad del item principal
                    optionsTotal = optionsTotal.add(optSubtotal.multiply(new BigDecimal(itemReq.getQuantity())));
                }
            }

            // El precio unitario incluye solo el producto base
            BigDecimal itemSubtotal = baseUnitPrice.multiply(new BigDecimal(itemReq.getQuantity()));
            // El total del item incluye producto + opciones
            BigDecimal itemTotal = itemSubtotal.add(optionsTotal);

            OrderItem orderItem = OrderItem.builder()
                    .sellingProductId(product.getId())
                    .sellingProductName(productName)
                    .quantity(itemReq.getQuantity())
                    .unitPrice(baseUnitPrice)
                    .subtotal(itemSubtotal)
                    .status("PENDING")
                    .discountAmount(BigDecimal.ZERO)
                    .taxAmount(product.getTaxRate())
                    .totalAmount(itemTotal)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            // Asignar las opciones al item
            for (OrderItemOption option : itemOptions) {
                option.setOrderItem(orderItem);
            }
            orderItem.setOptions(itemOptions);

            orderItems.add(orderItem);
            subtotal = subtotal.add(itemTotal);
        }

        // 3. Aplicar promoción si existe código
        BigDecimal discountAmount = BigDecimal.ZERO;
        Long promotionId = null;
        String promoCode = request.getPromoCode();

        if (promoCode != null && !promoCode.trim().isEmpty()) {
            Promotion promotion = promotionRepository.findValidPromoCode(promoCode, LocalDateTime.now())
                    .orElseThrow(() -> new RuntimeException("Invalid or expired promo code: " + promoCode));

            // Verificar monto mínimo
            if (promotion.getMinPurchaseAmount() != null &&
                    subtotal.compareTo(promotion.getMinPurchaseAmount()) < 0) {
                throw new RuntimeException("Minimum purchase amount not met for this promotion");
            }

            // Calcular descuento
            if ("PERCENTAGE".equals(promotion.getDiscountType())) {
                discountAmount = subtotal.multiply(promotion.getDiscountValue())
                        .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

                // Aplicar descuento máximo si existe
                if (promotion.getMaxDiscountAmount() != null &&
                        discountAmount.compareTo(promotion.getMaxDiscountAmount()) > 0) {
                    discountAmount = promotion.getMaxDiscountAmount();
                }
            } else if ("FIXED_AMOUNT".equals(promotion.getDiscountType())) {
                discountAmount = promotion.getDiscountValue();
            }

            promotionId = promotion.getId();

            // Incrementar contador de uso
            promotion.setUsageCount((promotion.getUsageCount() != null ? promotion.getUsageCount() : 0) + 1);
            promotionRepository.save(promotion);
        }

        // 4. Calcular impuestos sobre (subtotal - descuento)
        BigDecimal taxableAmount = subtotal.subtract(discountAmount);
        BigDecimal taxAmount = taxableAmount.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);

        // 5. Calcular total
        BigDecimal shippingCost = request.getShippingCost() != null ? request.getShippingCost() : BigDecimal.ZERO;
        BigDecimal totalAmount = subtotal.subtract(discountAmount).add(taxAmount).add(shippingCost);

        // 6. Crear orden
        Order order = Order.builder()
                .orderNumber(generateOrderNumber())
                .userId(request.getUserId())
                .subtotal(subtotal)
                .taxAmount(taxAmount)
                .shippingCost(shippingCost)
                .discountAmount(discountAmount)
                .totalAmount(totalAmount)
                .promotionId(promotionId)
                .promoCode(promoCode)
                .status("PENDING")
                .orderType(request.getOrderType() != null ? request.getOrderType() : "DELIVERY")
                .paymentStatus("PENDING")
                .customerName(request.getCustomerName())
                .customerEmail(request.getCustomerEmail())
                .customerPhone(request.getCustomerPhone())
                .customerNotes(request.getCustomerNotes())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .cashSession(cashSession)
                .build();

        // Asignar orden a items
        for (OrderItem item : orderItems) {
            item.setOrder(order);
        }
        order.setItems(orderItems);

        // 7. Crear delivery si es necesario
        if ("DELIVERY".equals(order.getOrderType()) && request.getDelivery() != null) {
            OrderDelivery delivery = OrderDelivery.builder()
                    .order(order)
                    .deliveryAddress(request.getDelivery().getDeliveryAddress())
                    .deliveryCity(request.getDelivery().getDeliveryCity())
                    .deliveryState(request.getDelivery().getDeliveryState())
                    .deliveryZipCode(request.getDelivery().getDeliveryZipCode())
                    .deliveryCountry(request.getDelivery().getDeliveryCountry())
                    .deliveryLatitude(request.getDelivery().getDeliveryLatitude())
                    .deliveryLongitude(request.getDelivery().getDeliveryLongitude())
                    .deliveryInstructions(request.getDelivery().getDeliveryInstructions())
                    .deliveryStatus("PENDING")
                    .build();
            order.setDelivery(delivery);
        }

        // 8. Guardar orden
        order = orderRepository.save(order);

        // 9. Actualizar stock
        for (CreateOrderItemRequest itemReq : request.getItems()) {
            SellingProduct product = productRepository.findById(itemReq.getSellingProductId()).get();
            product.setStockQuantity(product.getStockQuantity() - itemReq.getQuantity());
            productRepository.save(product);
        }

        return mapToDto(order);
    }

    @Transactional
    public OrderDto processPayment(Long orderId, OrderPaymentDto paymentDto) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!"PENDING".equals(order.getPaymentStatus().toUpperCase())) {
            throw new RuntimeException("Order payment already processed");
        }

        if (paymentDto.getPaymentMethodId() == null) {
            throw new RuntimeException("Payment method ID is required");
        }

        PaymentMethod paymentMethod = paymentMethodRepository.findById(paymentDto.getPaymentMethodId())
                .orElseThrow(() -> new RuntimeException("Payment method not found"));

        OrderPayment payment = OrderPayment.builder()
                .order(order)
                .paymentMethodName(paymentDto.getPaymentMethodName())
                .paymentMethodId(paymentDto.getPaymentMethodId())
                .amount(order.getTotalAmount())
                .paymentStatus("COMPLETED")
                .transactionId(UUID.randomUUID().toString())
                .paymentDate(LocalDateTime.now())
                .build();

        if (order.getPayments() == null) {
            order.setPayments(new ArrayList<>());
        }
        order.getPayments().add(payment);
        order.setPaymentStatus("PAID");
        order.setStatus("CONFIRMED");
        order.setUpdatedAt(LocalDateTime.now());

        order = orderRepository.save(order);

        // Generar ticket completo (PDF + TXT + impresión térmica) después de pago exitoso
        try {
            log.info("Generating ticket for order: {}", order.getOrderNumber());

            // Usar TicketGeneratorService para generar PDF, TXT e imprimir
            var ticketResult = ticketGeneratorService.generateTicket(order, true);

            // Log del resultado
            if (ticketResult.isPdfGenerated()) {
                log.info("PDF generated successfully for order {}: {}", order.getOrderNumber(), ticketResult.getPdfPath());
            } else {
                log.warn("PDF generation failed for order {}: {}", order.getOrderNumber(), ticketResult.getPdfError());
            }

            if (ticketResult.isTxtGenerated()) {
                log.info("TXT generated successfully for order {}: {}", order.getOrderNumber(), ticketResult.getTxtPath());
            } else {
                log.warn("TXT generation failed for order {}: {}", order.getOrderNumber(), ticketResult.getTxtError());
            }

            if (ticketResult.isPrintedToThermal()) {
                log.info("Ticket printed to thermal printer for order: {}", order.getOrderNumber());
            } else {
                log.warn("Thermal printing failed for order {}: {}", order.getOrderNumber(), ticketResult.getPrintError());
            }
        } catch (Exception e) {
            // Log error but don't fail the payment - the payment was successful
            log.error("Ticket generation failed for order {}: {}", order.getOrderNumber(), e.getMessage(), e);
        }

        return mapToDto(order);
    }

    @Transactional
    public OrderDto updateOrderStatus(Long orderId, String newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        String oldStatus = order.getStatus();
        order.setStatus(newStatus);
        order.setUpdatedAt(LocalDateTime.now());

        if ("COMPLETED".equals(newStatus)) {
            order.setCompletedAt(LocalDateTime.now());
        } else if ("CANCELLED".equals(newStatus)) {
            order.setCancelledAt(LocalDateTime.now());
            // Restaurar stock
            restoreStock(order);
        }

        // Crear historial de estado
        OrderStatusHistory history = OrderStatusHistory.builder()
                .order(order)
                .previousStatus(oldStatus)
                .newStatus(newStatus)
                .changedByName("System")
                .createdAt(LocalDateTime.now())
                .build();

        if (order.getStatusHistory() == null) {
            order.setStatusHistory(new ArrayList<>());
        }
        order.getStatusHistory().add(history);

        order = orderRepository.save(order);
        return mapToDto(order);
    }

    @Transactional(readOnly = true)
    public OrderDto calculateOrderTotal(CreateOrderRequest request) {
        // Calcula el total sin guardar la orden (preview)
        BigDecimal subtotal = BigDecimal.ZERO;

        for (CreateOrderItemRequest itemReq : request.getItems()) {
            SellingProduct product = productRepository.findById(itemReq.getSellingProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found: " + itemReq.getSellingProductId()));

            BigDecimal itemTotal = product.getSellingPrice()
                    .multiply(new BigDecimal(itemReq.getQuantity()));
            subtotal = subtotal.add(itemTotal);
        }

        BigDecimal discountAmount = BigDecimal.ZERO;
        Long promotionId = null;
        String promoCode = request.getPromoCode();

        if (promoCode != null && !promoCode.trim().isEmpty()) {
            Promotion promotion = promotionRepository.findValidPromoCode(promoCode, LocalDateTime.now())
                    .orElseThrow(() -> new RuntimeException("Invalid or expired promo code"));

            if ("PERCENTAGE".equals(promotion.getDiscountType())) {
                discountAmount = subtotal.multiply(promotion.getDiscountValue())
                        .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

                if (promotion.getMaxDiscountAmount() != null &&
                        discountAmount.compareTo(promotion.getMaxDiscountAmount()) > 0) {
                    discountAmount = promotion.getMaxDiscountAmount();
                }
            } else if ("FIXED_AMOUNT".equals(promotion.getDiscountType())) {
                discountAmount = promotion.getDiscountValue();
            }

            promotionId = promotion.getId();
        }

        BigDecimal taxableAmount = subtotal.subtract(discountAmount);
        BigDecimal taxAmount = taxableAmount.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal shippingCost = request.getShippingCost() != null ? request.getShippingCost() : BigDecimal.ZERO;
        BigDecimal totalAmount = subtotal.subtract(discountAmount).add(taxAmount).add(shippingCost);

        return OrderDto.builder()
                .subtotal(subtotal)
                .taxAmount(taxAmount)
                .shippingCost(shippingCost)
                .discountAmount(discountAmount)
                .totalAmount(totalAmount)
                .promotionId(promotionId)
                .promoCode(promoCode)
                .build();
    }

    private void restoreStock(Order order) {
        for (OrderItem item : order.getItems()) {
            productRepository.findById(item.getSellingProductId()).ifPresent(product -> {
                product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
                productRepository.save(product);
            });
        }
    }

    private String generateOrderNumber() {
        return "ORD-" + System.currentTimeMillis();
    }

    private OrderDto mapToDto(Order order) {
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
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .completedAt(order.getCompletedAt())
                .cancelledAt(order.getCancelledAt())
                .items(order.getItems() != null ? order.getItems().stream()
                        .map(this::mapItemToDto)
                        .collect(Collectors.toList()) : null)
                .delivery(order.getDelivery() != null ? mapDeliveryToDto(order.getDelivery()) : null)
                .payments(order.getPayments() != null ? order.getPayments().stream()
                        .map(this::mapPaymentToDto)
                        .collect(Collectors.toList()) : null)
                .build();
    }

    private OrderItemDto mapItemToDto(OrderItem item) {
        List<OrderItemOptionDto> optionDtos = new ArrayList<>();
        if (item.getOptions() != null) {
            for (OrderItemOption option : item.getOptions()) {
                optionDtos.add(OrderItemOptionDto.builder()
                        .id(option.getId())
                        .sellingProductOptionId(option.getSellingProductOptionId())
                        .optionGroup(option.getOptionGroup())
                        .optionName(option.getOptionName())
                        .quantity(option.getQuantity())
                        .unitPrice(option.getUnitPrice())
                        .subtotal(option.getSubtotal())
                        .build());
            }
        }

        return OrderItemDto.builder()
                .id(item.getId())
                .sellingProductId(item.getSellingProductId())
                .sellingProductName(item.getSellingProductName())
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .subtotal(item.getSubtotal())
                .discountAmount(item.getDiscountAmount())
                .taxAmount(item.getTaxAmount())
                .totalAmount(item.getTotalAmount())
                .options(optionDtos)
                .build();
    }

    private OrderDeliveryDto mapDeliveryToDto(OrderDelivery delivery) {
        return OrderDeliveryDto.builder()
                .id(delivery.getId())
                .deliveryAddress(delivery.getDeliveryAddress())
                .deliveryCity(delivery.getDeliveryCity())
                .deliveryState(delivery.getDeliveryState())
                .deliveryZipCode(delivery.getDeliveryZipCode())
                .deliveryCountry(delivery.getDeliveryCountry())
                .deliveryLatitude(delivery.getDeliveryLatitude())
                .deliveryLongitude(delivery.getDeliveryLongitude())
                .deliveryInstructions(delivery.getDeliveryInstructions())
                .deliveryStatus(delivery.getDeliveryStatus())
                .build();
    }

    private OrderPaymentDto mapPaymentToDto(OrderPayment payment) {
        return OrderPaymentDto.builder()
                .id(payment.getId())
                .paymentMethodName(payment.getPaymentMethodName())
                .paymentMethodId(payment.getPaymentMethodId())
                .amount(payment.getAmount())
                .paymentStatus(payment.getPaymentStatus())
                .transactionId(payment.getTransactionId())
                .paymentDate(payment.getPaymentDate())
                .build();
    }

    private TicketDTO buildTicketFromOrder(Order order) {
        // Convert order items to ticket items
        List<TicketDTO.TicketItemDTO> ticketItems = new ArrayList<>();

        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                TicketDTO.TicketItemDTO ticketItem = TicketDTO.TicketItemDTO.builder()
                        .productName(item.getSellingProductName())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .totalPrice(item.getTotalAmount())
                        .options(new ArrayList<>()) // TODO: Add options/extras when available
                        .build();
                ticketItems.add(ticketItem);
            }
        }

        // Build the ticket
        return TicketDTO.builder()
                .sucursal("Sucursal Principal") // TODO: Get from configuration or order
                .fecha(LocalDateTime.now().toString())
                .orderNumber(order.getOrderNumber())
                .customerName(order.getCustomerName())
                .customerPhone(order.getCustomerPhone())
                .items(ticketItems)
                .subtotal(order.getSubtotal())
                .discountAmount(order.getDiscountAmount())
                .taxAmount(order.getTaxAmount())
                .total(order.getTotalAmount())
                .build();
    }
}
