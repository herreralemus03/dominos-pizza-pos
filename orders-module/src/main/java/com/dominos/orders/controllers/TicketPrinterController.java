package com.dominos.orders.controllers;

import com.dominos.orders.models.TicketDTO;
import com.dominos.orders.services.TicketPrinterService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/ticket-printer")
public class TicketPrinterController {

    final TicketPrinterService ticketPrinterService;

    public TicketPrinterController(TicketPrinterService ticketPrinterService) {
        this.ticketPrinterService = ticketPrinterService;
    }

    @PostMapping("/print")
    public void printTicket() {
        try {
            // Create a test ticket item
            List<TicketDTO.TicketItemDTO> items = new ArrayList<>();
            items.add(TicketDTO.TicketItemDTO.builder()
                    .productName("Pizza Pepperoni Grande")
                    .quantity(2)
                    .unitPrice(new BigDecimal("45.00"))
                    .totalPrice(new BigDecimal("90.00"))
                    .options(List.of("Extra queso", "Orilla de queso"))
                    .build());

            TicketDTO ticket = TicketDTO.builder()
                    .sucursal("CAJA 1")
                    .fecha(LocalDateTime.now().toString())
                    .orderNumber("ORD-TEST-001")
                    .customerName("Cliente de Prueba")
                    .customerPhone("555-1234")
                    .items(items)
                    .subtotal(new BigDecimal("90.00"))
                    .discountAmount(new BigDecimal("0.00"))
                    .taxAmount(new BigDecimal("11.70"))
                    .total(new BigDecimal("101.70"))
                    .build();

            ticketPrinterService.imprimirTicket(ticket);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
