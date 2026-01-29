package com.dominos.orders.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TicketDTO {
    private String sucursal;
    private String fecha;
    private String orderNumber;
    private String customerName;
    private String customerPhone;
    private List<TicketItemDTO> items;
    private BigDecimal subtotal;
    private BigDecimal discountAmount;
    private BigDecimal taxAmount;
    private BigDecimal total;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TicketItemDTO {
        private String productName;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal totalPrice;
        private List<String> options; // Para los opcionales del producto
    }
}
