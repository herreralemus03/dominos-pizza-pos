package com.dominos.orders.controllers;

import com.dominos.orders.config.TicketConfig;
import com.dominos.orders.models.TicketDTO;
import com.dominos.orders.models.TicketGenerationResult;
import com.dominos.orders.services.TicketGeneratorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
@Slf4j
public class TicketController {

    private final TicketGeneratorService ticketGeneratorService;
    private final TicketConfig ticketConfig;

    /**
     * Generate a complete ticket (PDF + TXT + optional thermal print) for an order
     */
    @PostMapping("/generate/{orderId}")
    public ResponseEntity<?> generateTicket(
            @PathVariable Long orderId,
            @RequestParam(defaultValue = "false") boolean printToThermal) {

        try {
            log.info("Generating ticket for order ID: {}, print to thermal: {}", orderId, printToThermal);
            TicketGenerationResult result = ticketGeneratorService.generateTicket(orderId, printToThermal);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error generating ticket for order {}: {}", orderId, e.getMessage(), e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            errorResponse.put("orderId", orderId);
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

    /**
     * Generate only PDF for an order
     */
    @PostMapping("/pdf/{orderId}")
    public ResponseEntity<Map<String, Object>> generatePdf(@PathVariable Long orderId) {
        try {
            log.info("Generating PDF for order ID: {}", orderId);
            String pdfPath = ticketGeneratorService.generatePdfOnly(orderId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("pdfPath", pdfPath);
            response.put("message", "PDF generated successfully");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error generating PDF for order {}: {}", orderId, e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * Generate only TXT for an order
     */
    @PostMapping("/txt/{orderId}")
    public ResponseEntity<Map<String, Object>> generateTxt(@PathVariable Long orderId) {
        try {
            log.info("Generating TXT for order ID: {}", orderId);
            String txtPath = ticketGeneratorService.generateTxtOnly(orderId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("txtPath", txtPath);
            response.put("message", "TXT generated successfully");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error generating TXT for order {}: {}", orderId, e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * Get TXT content as plain text response
     */
    @GetMapping(value = "/txt/content/{orderId}", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> getTxtContent(@PathVariable Long orderId) {
        try {
            String content = ticketGeneratorService.getTicketTxtContent(orderId);
            return ResponseEntity.ok(content);
        } catch (Exception e) {
            log.error("Error getting TXT content for order {}: {}", orderId, e.getMessage());
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }

    /**
     * Download PDF file
     */
    @GetMapping("/download/pdf/{orderId}")
    public ResponseEntity<Resource> downloadPdf(@PathVariable Long orderId) {
        try {
            String pdfPath = ticketGeneratorService.generatePdfOnly(orderId);
            File file = new File(pdfPath);
            Resource resource = new FileSystemResource(file);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getName() + "\"")
                    .contentType(MediaType.APPLICATION_PDF)
                    .contentLength(file.length())
                    .body(resource);
        } catch (Exception e) {
            log.error("Error downloading PDF for order {}: {}", orderId, e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Download TXT file
     */
    @GetMapping("/download/txt/{orderId}")
    public ResponseEntity<Resource> downloadTxt(@PathVariable Long orderId) {
        try {
            String txtPath = ticketGeneratorService.generateTxtOnly(orderId);
            File file = new File(txtPath);
            Resource resource = new FileSystemResource(file);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getName() + "\"")
                    .contentType(MediaType.TEXT_PLAIN)
                    .contentLength(file.length())
                    .body(resource);
        } catch (Exception e) {
            log.error("Error downloading TXT for order {}: {}", orderId, e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Print ticket to thermal printer only (no file generation)
     */
    @PostMapping("/print/{orderId}")
    public ResponseEntity<Map<String, Object>> printToThermal(@PathVariable Long orderId) {
        try {
            log.info("Printing to thermal printer for order ID: {}", orderId);
            TicketGenerationResult result = ticketGeneratorService.generateTicket(orderId, true);

            Map<String, Object> response = new HashMap<>();
            response.put("success", result.isPrintedToThermal());
            response.put("orderNumber", result.getOrderNumber());
            response.put("message", result.isPrintedToThermal()
                    ? "Ticket printed successfully"
                    : "Failed to print ticket");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error printing ticket for order {}: {}", orderId, e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * Get configuration info
     */
    @GetMapping("/config")
    public ResponseEntity<Map<String, Object>> getConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("pdfOutputPath", ticketConfig.getPdf().getOutputPath());
        config.put("txtOutputPath", ticketConfig.getTxt().getOutputPath());
        config.put("companyName", ticketConfig.getCompany().getName());
        config.put("companyAddress", ticketConfig.getCompany().getAddress());
        config.put("companyPhone", ticketConfig.getCompany().getPhone());
        config.put("companyNit", ticketConfig.getCompany().getNit());
        config.put("companyNrc", ticketConfig.getCompany().getNrc());
        config.put("companySlogan", ticketConfig.getCompany().getSlogan());
        return ResponseEntity.ok(config);
    }

    /**
     * Preview ticket data (returns the TicketDTO that would be used)
     */
    @GetMapping("/preview/{orderId}")
    public ResponseEntity<TicketDTO> previewTicket(@PathVariable Long orderId) {
        try {
            TicketDTO ticketDTO = ticketGeneratorService.buildTicketDTOById(orderId);
            return ResponseEntity.ok(ticketDTO);
        } catch (Exception e) {
            log.error("Error previewing ticket for order {}: {}", orderId, e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Test endpoint - generates a sample ticket
     */
    @PostMapping("/test")
    public ResponseEntity<Map<String, Object>> generateTestTicket() {
        try {
            // Create a sample ticket for testing
            TicketDTO testTicket = TicketDTO.builder()
                    .companyName(ticketConfig.getCompany().getName())
                    .companyAddress(ticketConfig.getCompany().getAddress())
                    .companyPhone(ticketConfig.getCompany().getPhone())
                    .companyNit(ticketConfig.getCompany().getNit())
                    .companyNrc(ticketConfig.getCompany().getNrc())
                    .companySlogan(ticketConfig.getCompany().getSlogan())
                    .sucursal("Sucursal Principal")
                    .fecha(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")))
                    .orderDateTime(LocalDateTime.now())
                    .orderNumber("ORD-TEST-" + System.currentTimeMillis())
                    .orderType("PICKUP")
                    .customerName("Cliente de Prueba")
                    .customerPhone("7777-8888")
                    .customerEmail("test@example.com")
                    .cashierName("Cajero Test")
                    .items(List.of(
                            TicketDTO.TicketItemDTO.builder()
                                    .lineNumber(1)
                                    .productName("Pizza Pepperoni Grande")
                                    .quantity(2)
                                    .unitPrice(new BigDecimal("12.99"))
                                    .totalPrice(new BigDecimal("25.98"))
                                    .options(List.of(
                                            TicketDTO.TicketItemOptionDTO.builder()
                                                    .optionGroup("ESPECIALIDAD")
                                                    .optionName("Extra Queso")
                                                    .build(),
                                            TicketDTO.TicketItemOptionDTO.builder()
                                                    .optionGroup("EXTRAS")
                                                    .optionName("Orilla Rellena")
                                                    .build()
                                            ))
                                    .build(),
                            TicketDTO.TicketItemDTO.builder()
                                    .lineNumber(2)
                                    .productName("Pizza Hawaiana Mediana")
                                    .quantity(1)
                                    .unitPrice(new BigDecimal("9.99"))
                                    .totalPrice(new BigDecimal("9.99"))
                                    .build(),
                            TicketDTO.TicketItemDTO.builder()
                                    .lineNumber(3)
                                    .productName("Coca Cola 2L")
                                    .quantity(2)
                                    .unitPrice(new BigDecimal("2.50"))
                                    .totalPrice(new BigDecimal("5.00"))
                                    .build()
                    ))
                    .subtotal(new BigDecimal("40.97"))
                    .discountAmount(new BigDecimal("5.00"))
                    .discountDescription("PROMO10")
                    .taxAmount(new BigDecimal("4.68"))
                    .total(new BigDecimal("40.65"))
                    .payments(List.of(
                            TicketDTO.TicketPaymentDTO.builder()
                                    .paymentMethod("Efectivo")
                                    .amount(new BigDecimal("50.00"))
                                    .build()
                    ))
                    .amountPaid(new BigDecimal("50.00"))
                    .changeAmount(new BigDecimal("9.35"))
                    .paymentStatus("PAID")
                    .totalItems(5)
                    .footerMessage("Gracias por su preferencia!")
                    .build();

            // Generate TXT content
            String txtContent = ticketGeneratorService.generateTxtContent(testTicket);

            // Generate PDF
            String pdfPath = null;
            boolean pdfGenerated = false;
            String pdfError = null;
            try {
                pdfPath = ticketGeneratorService.generatePdf(testTicket);
                pdfGenerated = true;
            } catch (Exception e) {
                log.error("Error generating test PDF: {}", e.getMessage(), e);
                pdfError = e.getMessage();
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("orderNumber", testTicket.getOrderNumber());
            response.put("txtContent", txtContent);
            response.put("pdfGenerated", pdfGenerated);
            response.put("pdfPath", pdfPath);
            if (pdfError != null) {
                response.put("pdfError", pdfError);
            }
            response.put("message", "Test ticket generated successfully");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error generating test ticket: {}", e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
}
