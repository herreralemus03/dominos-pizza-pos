package com.dominos.orders.services;

import com.dominos.orders.models.TicketDTO;
import com.github.anastaciocintra.escpos.EscPos;
import com.github.anastaciocintra.escpos.EscPosConst;
import com.github.anastaciocintra.escpos.Style;
import com.github.anastaciocintra.output.PrinterOutputStream;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.print.PrintService;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@Slf4j
public class TicketPrinterService {

    private static final int LINE_WIDTH = 42;

    public void imprimirTicket(TicketDTO ticket) throws Exception {
        PrintService printService = PrinterOutputStream.getDefaultPrintService();

        if (printService == null) {
            throw new IllegalStateException("No se encontro impresora disponible");
        }

        log.info("Imprimiendo ticket en: {}", printService.getName());

        try (PrinterOutputStream printerOutputStream = new PrinterOutputStream(printService);
             EscPos escpos = new EscPos(printerOutputStream)) {

            // Styles
            Style titleStyle = new Style()
                    .setBold(true)
                    .setFontSize(Style.FontSize._2, Style.FontSize._2)
                    .setJustification(EscPosConst.Justification.Center);

            Style headerStyle = new Style()
                    .setBold(true)
                    .setFontSize(Style.FontSize._1, Style.FontSize._1)
                    .setJustification(EscPosConst.Justification.Center);

            Style normalStyle = new Style()
                    .setBold(false)
                    .setFontSize(Style.FontSize._1, Style.FontSize._1);

            Style boldStyle = new Style()
                    .setBold(true)
                    .setFontSize(Style.FontSize._1, Style.FontSize._1);

            Style centerStyle = new Style()
                    .setBold(false)
                    .setFontSize(Style.FontSize._1, Style.FontSize._1)
                    .setJustification(EscPosConst.Justification.Center);

            Style totalStyle = new Style()
                    .setBold(true)
                    .setFontSize(Style.FontSize._2, Style.FontSize._2)
                    .setJustification(EscPosConst.Justification.Center);

            // ==================== HEADER ====================
            escpos.writeLF(titleStyle, ticket.getCompanyName() != null ? ticket.getCompanyName() : "DOMINO'S PIZZA");
            escpos.writeLF(centerStyle, ticket.getCompanySlogan() != null ? ticket.getCompanySlogan() : "");
            escpos.writeLF(printLine('='));

            // Company Info
            escpos.writeLF(centerStyle, ticket.getCompanyAddress() != null ? ticket.getCompanyAddress() : "");
            escpos.writeLF(centerStyle, "Tel: " + (ticket.getCompanyPhone() != null ? ticket.getCompanyPhone() : ""));
            escpos.writeLF(centerStyle, "NIT: " + (ticket.getCompanyNit() != null ? ticket.getCompanyNit() : ""));
            escpos.writeLF(centerStyle, "NRC: " + (ticket.getCompanyNrc() != null ? ticket.getCompanyNrc() : ""));
            escpos.writeLF(printLine('='));

            // ==================== ORDER INFO ====================
            escpos.writeLF(headerStyle, "** TICKET DE VENTA **");
            escpos.writeLF(printLine('-'));

            escpos.writeLF(normalStyle, formatKeyValue("Orden", ticket.getOrderNumber()));
            escpos.writeLF(normalStyle, formatKeyValue("Fecha", ticket.getFecha()));
            escpos.writeLF(normalStyle, formatKeyValue("Tipo", formatOrderType(ticket.getOrderType())));
            escpos.writeLF(normalStyle, formatKeyValue("Sucursal", ticket.getSucursal()));

            if (ticket.getCashierName() != null && !ticket.getCashierName().isEmpty()) {
                escpos.writeLF(normalStyle, formatKeyValue("Cajero", ticket.getCashierName()));
            }
            escpos.writeLF(printLine('-'));

            // ==================== CUSTOMER INFO ====================
            if (hasCustomerInfo(ticket)) {
                escpos.writeLF(centerStyle, "- DATOS DEL CLIENTE -");
                if (ticket.getCustomerName() != null && !ticket.getCustomerName().isEmpty()) {
                    escpos.writeLF(normalStyle, formatKeyValue("Cliente", ticket.getCustomerName()));
                }
                if (ticket.getCustomerPhone() != null && !ticket.getCustomerPhone().isEmpty()) {
                    escpos.writeLF(normalStyle, formatKeyValue("Telefono", ticket.getCustomerPhone()));
                }
                if (ticket.getCustomerEmail() != null && !ticket.getCustomerEmail().isEmpty()) {
                    escpos.writeLF(normalStyle, formatKeyValue("Email", ticket.getCustomerEmail()));
                }
                if (ticket.getDeliveryAddress() != null && !ticket.getDeliveryAddress().isEmpty()) {
                    escpos.writeLF(normalStyle, "Direccion:");
                    escpos.writeLF(normalStyle, wrapText(ticket.getDeliveryAddress()));
                }
                escpos.writeLF(printLine('-'));
            }

            // ==================== ITEMS ====================
            escpos.writeLF(centerStyle, "- DETALLE DE PRODUCTOS -");
            escpos.writeLF(printLine('-'));
            escpos.writeLF(boldStyle, formatItemHeader());
            escpos.writeLF(printLine('-'));

            if (ticket.getItems() != null && !ticket.getItems().isEmpty()) {
                for (TicketDTO.TicketItemDTO item : ticket.getItems()) {
                    String productName = truncateText(item.getProductName(), 18);
                    escpos.writeLF(normalStyle, formatItemLine(
                            item.getQuantity(),
                            productName,
                            item.getUnitPrice(),
                            item.getTotalPrice()));

                    // Options/extras
                    if (item.getOptions() != null && !item.getOptions().isEmpty()) {
                        for (TicketDTO.TicketItemOptionDTO option : item.getOptions()) {
                            escpos.writeLF(normalStyle, "  + " + truncateText(option.getOptionName(), 36));
                        }
                    }

                    // Item discount
                    if (item.getDiscountAmount() != null &&
                            item.getDiscountAmount().compareTo(BigDecimal.ZERO) > 0) {
                        escpos.writeLF(normalStyle, "  Desc: -" + formatCurrency(item.getDiscountAmount()));
                    }
                }
            }
            escpos.writeLF(printLine('-'));

            // ==================== TOTALS ====================
            escpos.writeLF(normalStyle, formatAmountLine("Subtotal", ticket.getSubtotal()));

            if (ticket.getDiscountAmount() != null &&
                    ticket.getDiscountAmount().compareTo(BigDecimal.ZERO) > 0) {
                String discountLabel = "Descuento";
                if (ticket.getDiscountDescription() != null && !ticket.getDiscountDescription().isEmpty()) {
                    discountLabel += " (" + ticket.getDiscountDescription() + ")";
                }
                escpos.writeLF(normalStyle, formatAmountLine(discountLabel, ticket.getDiscountAmount().negate()));
            }

            if (ticket.getShippingCost() != null &&
                    ticket.getShippingCost().compareTo(BigDecimal.ZERO) > 0) {
                escpos.writeLF(normalStyle, formatAmountLine("Envio", ticket.getShippingCost()));
            }

            escpos.writeLF(normalStyle, formatAmountLine("IVA (13%)", ticket.getTaxAmount()));
            escpos.writeLF(printLine('='));

            // Total with emphasis
            escpos.writeLF(totalStyle, "TOTAL: " + formatCurrency(ticket.getTotal()));
            escpos.writeLF(printLine('='));

            // ==================== PAYMENT INFO ====================
            escpos.writeLF(centerStyle, "- FORMA DE PAGO -");
            escpos.writeLF(printLine('-'));

            if (ticket.getPayments() != null && !ticket.getPayments().isEmpty()) {
                for (TicketDTO.TicketPaymentDTO payment : ticket.getPayments()) {
                    escpos.writeLF(normalStyle, formatAmountLine(
                            payment.getPaymentMethod(),
                            payment.getAmount()));

                    if (payment.getCardLastFour() != null && !payment.getCardLastFour().isEmpty()) {
                        escpos.writeLF(normalStyle, "  Tarjeta: **** **** **** " + payment.getCardLastFour());
                    }
                    if (payment.getAuthorizationCode() != null && !payment.getAuthorizationCode().isEmpty()) {
                        escpos.writeLF(normalStyle, "  Auth: " + payment.getAuthorizationCode());
                    }
                }
            }

            if (ticket.getAmountPaid() != null) {
                escpos.writeLF(printLine('-'));
                escpos.writeLF(boldStyle, formatAmountLine("Total Pagado", ticket.getAmountPaid()));

                if (ticket.getChangeAmount() != null &&
                        ticket.getChangeAmount().compareTo(BigDecimal.ZERO) > 0) {
                    escpos.writeLF(boldStyle, formatAmountLine("Cambio", ticket.getChangeAmount()));
                }
            }
            escpos.writeLF(printLine('='));

            // ==================== NOTES ====================
            if (ticket.getCustomerNotes() != null && !ticket.getCustomerNotes().isEmpty()) {
                escpos.writeLF(centerStyle, "- NOTAS -");
                escpos.writeLF(normalStyle, wrapText(ticket.getCustomerNotes()));
                escpos.writeLF(printLine('-'));
            }

            // ==================== FOOTER ====================
            escpos.feed(1);
            escpos.writeLF(printLine('*'));
            escpos.writeLF(headerStyle, "GRACIAS POR SU PREFERENCIA!");
            escpos.writeLF(centerStyle, ticket.getCompanySlogan() != null ? ticket.getCompanySlogan() : "");
            escpos.writeLF(printLine('*'));

            escpos.feed(1);
            escpos.writeLF(centerStyle, "Este documento es su comprobante");
            escpos.writeLF(centerStyle, "de compra. Conservelo.");

            escpos.feed(3);
            escpos.cut(EscPos.CutMode.FULL);

            log.info("Ticket impreso exitosamente para orden: {}", ticket.getOrderNumber());
        } catch (Exception e) {
            log.error("Error al imprimir ticket para orden: {}", ticket.getOrderNumber(), e);
            throw e;
        }
    }

    // ==================== Helper Methods ====================

    private boolean hasCustomerInfo(TicketDTO ticket) {
        return (ticket.getCustomerName() != null && !ticket.getCustomerName().isEmpty()) ||
                (ticket.getCustomerPhone() != null && !ticket.getCustomerPhone().isEmpty()) ||
                (ticket.getCustomerEmail() != null && !ticket.getCustomerEmail().isEmpty()) ||
                (ticket.getDeliveryAddress() != null && !ticket.getDeliveryAddress().isEmpty());
    }

    private String printLine(char c) {
        return String.valueOf(c).repeat(LINE_WIDTH);
    }

    private String formatKeyValue(String key, String value) {
        if (value == null) value = "";
        return String.format("%s: %s", key, value);
    }

    private String formatItemHeader() {
        return String.format("%-4s %-18s %8s %9s", "CANT", "PRODUCTO", "P.UNIT", "TOTAL");
    }

    private String formatItemLine(Integer qty, String name, BigDecimal unitPrice, BigDecimal total) {
        return String.format("%-4d %-18s %8s %9s",
                qty != null ? qty : 0,
                name != null ? name : "",
                formatCurrency(unitPrice),
                formatCurrency(total));
    }

    private String formatAmountLine(String label, BigDecimal amount) {
        String amountStr = formatCurrency(amount);
        int maxLabelLength = LINE_WIDTH - amountStr.length() - 1;
        String truncatedLabel = truncateText(label, maxLabelLength);
        int spaces = LINE_WIDTH - truncatedLabel.length() - amountStr.length();
        return truncatedLabel + " ".repeat(Math.max(1, spaces)) + amountStr;
    }

    private String formatCurrency(BigDecimal amount) {
        if (amount == null) return "$0.00";
        return String.format("$%.2f", amount.setScale(2, RoundingMode.HALF_UP));
    }

    private String truncateText(String text, int maxLength) {
        if (text == null) return "";
        if (text.length() <= maxLength) return text;
        return text.substring(0, maxLength - 3) + "...";
    }

    private String wrapText(String text) {
        if (text == null) return "";
        StringBuilder result = new StringBuilder();
        int index = 0;
        while (index < text.length()) {
            int end = Math.min(index + LINE_WIDTH, text.length());
            if (index > 0) result.append("\n");
            result.append(text, index, end);
            index = end;
        }
        return result.toString();
    }

    private String formatOrderType(String orderType) {
        if (orderType == null) return "N/A";
        return switch (orderType.toUpperCase()) {
            case "DELIVERY" -> "Domicilio";
            case "PICKUP" -> "Para Llevar";
            case "DINE_IN" -> "Comer Aqui";
            default -> orderType;
        };
    }
}
