package com.dominos.orders.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TicketDTO {
    // Company Info
    private String companyName;
    private String companyAddress;
    private String companyPhone;
    private String companyNit;
    private String companyNrc;
    private String companySlogan;

    // Branch Info
    private String sucursal;
    private String sucursalAddress;

    // Order Info
    private String fecha;
    private LocalDateTime orderDateTime;
    private String orderNumber;
    private String orderType; // DELIVERY, PICKUP, DINE_IN

    // Customer Info
    private String customerName;
    private String customerPhone;
    private String customerEmail;
    private String deliveryAddress;

    // Cashier Info
    private String cashierName;
    private Long cashSessionId;

    // Items
    @Builder.Default
    private List<TicketItemDTO> items = new ArrayList<>();

    // Totals
    private BigDecimal subtotal;
    private BigDecimal discountAmount;
    private String discountDescription;
    private BigDecimal taxAmount;
    private BigDecimal taxRate;
    private BigDecimal shippingCost;
    private BigDecimal total;

    // Payment Info
    @Builder.Default
    private List<TicketPaymentDTO> payments = new ArrayList<>();
    private BigDecimal amountPaid;
    private BigDecimal changeAmount;
    private String paymentStatus;

    // Additional Info
    private String customerNotes;
    private String promoCode;
    private Integer totalItems;

    // Footer
    private String footerMessage;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TicketItemDTO {
        private Integer lineNumber;
        private String productName;
        private String productCode;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal discountAmount;
        private BigDecimal totalPrice;
        @Builder.Default
        private List<TicketItemOptionDTO> options = new ArrayList<>();
        private String notes;

        // Helper method to get options as simple strings (for backward compatibility)
        public List<String> getOptionsAsStrings() {
            if (options == null || options.isEmpty()) {
                return new ArrayList<>();
            }
            return options.stream()
                    .map(opt -> {
                        StringBuilder sb = new StringBuilder();
                        sb.append(opt.getOptionName());
                        if (opt.getQuantity() != null && opt.getQuantity() > 1) {
                            sb.append(" x").append(opt.getQuantity());
                        }
                        if (opt.getSubtotal() != null && opt.getSubtotal().compareTo(BigDecimal.ZERO) > 0) {
                            sb.append(" ($").append(opt.getSubtotal().setScale(2, java.math.RoundingMode.HALF_UP)).append(")");
                        }
                        return sb.toString();
                    })
                    .collect(java.util.stream.Collectors.toList());
        }

        // Helper to get total options amount
        public BigDecimal getOptionsTotalAmount() {
            if (options == null || options.isEmpty()) {
                return BigDecimal.ZERO;
            }
            return options.stream()
                    .map(opt -> opt.getSubtotal() != null ? opt.getSubtotal() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        // Helper to get options as a single formatted string for PDF
        public String getOptionsAsFormattedString() {
            if (options == null || options.isEmpty()) {
                return "";
            }
            return options.stream()
                    .map(opt -> {
                        StringBuilder sb = new StringBuilder();
                        sb.append("+ ").append(opt.getOptionName());
                        if (opt.getQuantity() != null && opt.getQuantity() > 1) {
                            sb.append(" x").append(opt.getQuantity());
                        }
                        if (opt.getSubtotal() != null && opt.getSubtotal().compareTo(BigDecimal.ZERO) > 0) {
                            sb.append(" ($").append(opt.getSubtotal().setScale(2, java.math.RoundingMode.HALF_UP)).append(")");
                        }
                        return sb.toString();
                    })
                    .collect(java.util.stream.Collectors.joining("\n"));
        }

        // Check if item has options
        public Boolean getHasOptions() {
            return options != null && !options.isEmpty();
        }
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TicketItemOptionDTO {
        private String optionGroup;
        private String optionName;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal subtotal;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TicketPaymentDTO {
        private String paymentMethod;
        private BigDecimal amount;
        private String transactionId;
        private String cardLastFour;
        private String cardBrand;
        private String authorizationCode;
    }
}
