package com.dominos.orders.services;

import com.dominos.orders.models.TicketDTO;
import com.github.anastaciocintra.escpos.EscPos;
import com.github.anastaciocintra.escpos.Style;
import com.github.anastaciocintra.output.PrinterOutputStream;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.print.PrintService;

@Service
@Slf4j
public class TicketPrinterService {

    public void imprimirTicket(TicketDTO ticket) throws Exception {

        PrintService printService = PrinterOutputStream.getDefaultPrintService(); //PrinterOutputStream.getPrintServiceByName("EPSON TM-m30");

        if (printService == null) {
            throw new IllegalStateException("Impresora EPSON TM-m30 no encontrada");
        }

        try (
                PrinterOutputStream printerOutputStream = new PrinterOutputStream(printService);
                EscPos escpos = new EscPos(printerOutputStream)) {


            Style bodyStyle = escpos.getStyle()
                    .setBold(false)
                    .setUnderline(Style.Underline.OneDotThick)
                    .setFontSize(Style.FontSize._1, Style.FontSize._1);
            // Header
            escpos.writeLF(
                    bodyStyle,
                    "DOMINO'S PIZZA");

            escpos.writeLF("Sucursal: " + ticket.getSucursal());
            escpos.writeLF("Fecha: " + ticket.getFecha());
            escpos.writeLF("Orden: " + ticket.getOrderNumber());

            if (ticket.getCustomerName() != null && !ticket.getCustomerName().isEmpty()) {
                escpos.writeLF("Cliente: " + ticket.getCustomerName());
            }
            if (ticket.getCustomerPhone() != null && !ticket.getCustomerPhone().isEmpty()) {
                escpos.writeLF("Telefono: " + ticket.getCustomerPhone());
            }

            escpos.writeLF("========================");

            // Items
            if (ticket.getItems() != null && !ticket.getItems().isEmpty()) {
                for (TicketDTO.TicketItemDTO item : ticket.getItems()) {
                    // Product name and quantity
                    escpos.writeLF(
                            bodyStyle,
                            String.format("%dx %s",
                                    item.getQuantity(),
                                    item.getProductName()));

                    // Options/extras if any
                    if (item.getOptions() != null && !item.getOptions().isEmpty()) {
                        for (String option : item.getOptions()) {
                            escpos.writeLF(bodyStyle, "  + " + option);
                        }
                    }

                    // Price
                    escpos.writeLF(
                            String.format("  $%.2f x %d = $%.2f",
                                    item.getUnitPrice(),
                                    item.getQuantity(),
                                    item.getTotalPrice()));
                    escpos.writeLF(""); // Blank line between items
                }
            }

            escpos.writeLF("========================");

            // Totals
            escpos.writeLF(String.format("Subtotal:  $%.2f", ticket.getSubtotal()));

            if (ticket.getDiscountAmount() != null
                    && ticket.getDiscountAmount().compareTo(java.math.BigDecimal.ZERO) > 0) {
                escpos.writeLF(String.format("Descuento: -$%.2f", ticket.getDiscountAmount()));
            }

            if (ticket.getTaxAmount() != null) {
                escpos.writeLF(String.format("Impuesto:  $%.2f", ticket.getTaxAmount()));
            }

            escpos.writeLF("========================");
            escpos.writeLF(
                    escpos.getStyle()
                            .setBold(true)
                            .setFontSize(Style.FontSize._2, Style.FontSize._2),
                    String.format("TOTAL: $%.2f", ticket.getTotal()));

            escpos.feed(3);
            escpos.cut(EscPos.CutMode.FULL);

            log.info("Ticket impreso exitosamente para orden: {}", ticket.getOrderNumber());
        } catch (Exception e) {
            log.error("Error al imprimir ticket para orden: {}", ticket.getOrderNumber(), e);
            throw e;
        }
    }

}
