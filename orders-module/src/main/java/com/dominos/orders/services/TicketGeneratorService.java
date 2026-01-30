package com.dominos.orders.services;

import com.dominos.orders.config.TicketConfig;
import com.dominos.orders.entities.Order;
import com.dominos.orders.entities.OrderItem;
import com.dominos.orders.entities.OrderItemOption;
import com.dominos.orders.entities.OrderPayment;
import com.dominos.orders.models.TicketDTO;
import com.dominos.orders.models.TicketGenerationResult;
import com.dominos.orders.repositories.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.export.SimplePdfExporterConfiguration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileWriter;
import java.io.InputStream;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class TicketGeneratorService {

    private final TicketConfig ticketConfig;
    private final OrderRepository orderRepository;
    private final TicketPrinterService ticketPrinterService;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final DateTimeFormatter FILE_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    private static final int TICKET_WIDTH = 42; // Characters for thermal printer

    /**
     * Generates a complete ticket (PDF + TXT + Thermal Print) for an order
     */
    @Transactional(readOnly = true)
    public TicketGenerationResult generateTicket(Long orderId, boolean printToThermal) {
        Order order = loadOrderWithAllDetails(orderId);
        return generateTicket(order, printToThermal);
    }

    /**
     * Load order with all details (items, options, payments, delivery) using separate queries
     * to avoid MultipleBagFetchException
     */
    private Order loadOrderWithAllDetails(Long orderId) {
        // First query: load order with items and delivery
        Order order = orderRepository.findByIdWithItems(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));

        // Second query: load payments into the same order
        orderRepository.findByIdWithPayments(orderId)
                .ifPresent(o -> order.setPayments(o.getPayments()));

        // Initialize options for each item (within transaction context)
        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                // Force initialization of options collection
                if (item.getOptions() != null) {
                    item.getOptions().size();
                }
            }
        }

        return order;
    }

    /**
     * Generates a complete ticket for an order
     */
    public TicketGenerationResult generateTicket(Order order, boolean printToThermal) {
        TicketDTO ticketDTO = buildTicketDTO(order);

        TicketGenerationResult.TicketGenerationResultBuilder resultBuilder = TicketGenerationResult.builder()
                .orderNumber(order.getOrderNumber());

        // Generate PDF
        try {
            String pdfPath = generatePdf(ticketDTO);
            resultBuilder.pdfPath(pdfPath).pdfGenerated(true);
            log.info("PDF generated successfully: {}", pdfPath);
        } catch (Exception e) {
            log.error("Error generating PDF for order {}: {}", order.getOrderNumber(), e.getMessage(), e);
            resultBuilder.pdfGenerated(false).pdfError(e.getMessage());
        }

        // Generate TXT
        try {
            String txtContent = generateTxtContent(ticketDTO);
            String txtPath = saveTxtFile(ticketDTO.getOrderNumber(), txtContent);
            resultBuilder.txtPath(txtPath).txtContent(txtContent).txtGenerated(true);
            log.info("TXT generated successfully: {}", txtPath);
        } catch (Exception e) {
            log.error("Error generating TXT for order {}: {}", order.getOrderNumber(), e.getMessage(), e);
            resultBuilder.txtGenerated(false).txtError(e.getMessage());
        }

        // Print to thermal printer
        if (printToThermal) {
            try {
                ticketPrinterService.imprimirTicket(ticketDTO);
                resultBuilder.printedToThermal(true);
                log.info("Ticket printed to thermal printer for order: {}", order.getOrderNumber());
            } catch (Exception e) {
                log.error("Error printing to thermal printer for order {}: {}", order.getOrderNumber(), e.getMessage(), e);
                resultBuilder.printedToThermal(false).printError(e.getMessage());
            }
        }

        resultBuilder.message("Ticket generated successfully");
        return resultBuilder.build();
    }

    /**
     * Build TicketDTO from Order entity
     */
    public TicketDTO buildTicketDTO(Order order) {
        TicketConfig.CompanyConfig company = ticketConfig.getCompany();

        // Calculate totals
        int totalItems = order.getItems() != null
                ? order.getItems().stream().mapToInt(OrderItem::getQuantity).sum()
                : 0;

        // Build payment info
        List<TicketDTO.TicketPaymentDTO> payments = new ArrayList<>();
        BigDecimal amountPaid = BigDecimal.ZERO;

        if (order.getPayments() != null) {
            for (OrderPayment payment : order.getPayments()) {
                if ("COMPLETED".equals(payment.getPaymentStatus())) {
                    payments.add(TicketDTO.TicketPaymentDTO.builder()
                            .paymentMethod(payment.getPaymentMethodName())
                            .amount(payment.getAmount())
                            .transactionId(payment.getTransactionId())
                            .cardLastFour(payment.getCardLastFour())
                            .cardBrand(payment.getCardBrand())
                            .authorizationCode(payment.getAuthorizationCode())
                            .build());
                    amountPaid = amountPaid.add(payment.getAmount());
                }
            }
        }

        BigDecimal changeAmount = amountPaid.subtract(order.getTotalAmount()).max(BigDecimal.ZERO);

        // Build items with options
        List<TicketDTO.TicketItemDTO> items = new ArrayList<>();
        if (order.getItems() != null) {
            int lineNumber = 1;
            for (OrderItem item : order.getItems()) {
                // Build options for this item
                List<TicketDTO.TicketItemOptionDTO> itemOptions = new ArrayList<>();
                if (item.getOptions() != null && !item.getOptions().isEmpty()) {
                    for (OrderItemOption option : item.getOptions()) {
                        itemOptions.add(TicketDTO.TicketItemOptionDTO.builder()
                                .optionGroup(option.getOptionGroup())
                                .optionName(option.getOptionName())
                                .quantity(option.getQuantity())
                                .unitPrice(option.getUnitPrice())
                                .subtotal(option.getSubtotal())
                                .build());
                    }
                }

                items.add(TicketDTO.TicketItemDTO.builder()
                        .lineNumber(lineNumber++)
                        .productName(item.getSellingProductName())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .discountAmount(item.getDiscountAmount())
                        .totalPrice(item.getTotalAmount())
                        .options(itemOptions)
                        .build());
            }
        }

        // Build delivery address
        String deliveryAddress = null;
        if (order.getDelivery() != null) {
            deliveryAddress = String.format("%s, %s, %s %s",
                    order.getDelivery().getDeliveryAddress(),
                    order.getDelivery().getDeliveryCity(),
                    order.getDelivery().getDeliveryState(),
                    order.getDelivery().getDeliveryZipCode());
        }

        return TicketDTO.builder()
                // Company Info
                .companyName(company.getName())
                .companyAddress(company.getAddress())
                .companyPhone(company.getPhone())
                .companyNit(company.getNit())
                .companyNrc(company.getNrc())
                .companySlogan(company.getSlogan())
                // Branch Info
                .sucursal("Sucursal Principal")
                .sucursalAddress(company.getAddress())
                // Order Info
                .fecha(order.getCreatedAt().format(DATE_FORMATTER))
                .orderDateTime(order.getCreatedAt())
                .orderNumber(order.getOrderNumber())
                .orderType(order.getOrderType())
                // Customer Info
                .customerName(order.getCustomerName())
                .customerPhone(order.getCustomerPhone())
                .customerEmail(order.getCustomerEmail())
                .deliveryAddress(deliveryAddress)
                // Cashier Info
                .cashierName(order.getCreatedBy())
                .cashSessionId(order.getCashSession() != null ? order.getCashSession().getId() : null)
                // Items
                .items(items)
                // Totals
                .subtotal(order.getSubtotal())
                .discountAmount(order.getDiscountAmount())
                .discountDescription(order.getPromoCode())
                .taxAmount(order.getTaxAmount())
                .taxRate(new BigDecimal("0.13"))
                .shippingCost(order.getShippingCost())
                .total(order.getTotalAmount())
                // Payment Info
                .payments(payments)
                .amountPaid(amountPaid)
                .changeAmount(changeAmount)
                .paymentStatus(order.getPaymentStatus())
                // Additional Info
                .customerNotes(order.getCustomerNotes())
                .promoCode(order.getPromoCode())
                .totalItems(totalItems)
                // Footer
                .footerMessage("Gracias por su preferencia!")
                .build();
    }

    /**
     * Generate PDF using JasperReports
     */
    public String generatePdf(TicketDTO ticketDTO) throws Exception {
        log.info("Starting PDF generation for order: {}", ticketDTO.getOrderNumber());

        // Ensure output directory exists
        Path outputDir = Paths.get(ticketConfig.getPdf().getOutputPath());
        try {
            Files.createDirectories(outputDir);
            log.info("Output directory created/verified: {}", outputDir.toAbsolutePath());
        } catch (Exception e) {
            log.error("Failed to create output directory: {}", e.getMessage());
            throw e;
        }

        // Load and compile the template
        InputStream templateStream;
        try {
            ClassPathResource resource = new ClassPathResource("templates/ticket_template.jrxml");
            if (!resource.exists()) {
                throw new RuntimeException("Template file not found in classpath: templates/ticket_template.jrxml");
            }
            templateStream = resource.getInputStream();
            log.info("Template loaded successfully from classpath");
        } catch (Exception e) {
            log.error("Failed to load template: {}", e.getMessage());
            throw e;
        }

        JasperReport jasperReport;
        try {
            jasperReport = JasperCompileManager.compileReport(templateStream);
            log.info("Template compiled successfully");
        } catch (Exception e) {
            log.error("Failed to compile template: {}", e.getMessage(), e);
            throw e;
        }

        // Prepare parameters
        Map<String, Object> parameters = buildJasperParameters(ticketDTO);
        log.info("Parameters prepared: {} entries", parameters.size());

        // Create datasource for items (main datasource for the report)
        List<?> items = ticketDTO.getItems() != null ? ticketDTO.getItems() : new ArrayList<>();
        JRBeanCollectionDataSource itemsDataSource = new JRBeanCollectionDataSource(items);
        log.info("Datasource created with {} items", items.size());

        // Fill the report with items as main datasource
        JasperPrint jasperPrint;
        try {
            jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, itemsDataSource);
            log.info("Report filled successfully, pages: {}", jasperPrint.getPages().size());
        } catch (Exception e) {
            log.error("Failed to fill report: {}", e.getMessage(), e);
            throw e;
        }

        // Export to PDF
        String fileName = String.format("ticket_%s_%s.pdf",
                ticketDTO.getOrderNumber() != null ? ticketDTO.getOrderNumber().replace("-", "_") : "unknown",
                LocalDateTime.now().format(FILE_DATE_FORMATTER));
        String outputPath = outputDir.resolve(fileName).toString();

        try {
            JRPdfExporter exporter = new JRPdfExporter();
            exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
            exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(new File(outputPath)));

            SimplePdfExporterConfiguration configuration = new SimplePdfExporterConfiguration();
            configuration.setMetadataAuthor("Domino's Pizza POS");
            configuration.setMetadataTitle("Ticket " + ticketDTO.getOrderNumber());
            exporter.setConfiguration(configuration);

            exporter.exportReport();
            log.info("PDF exported successfully to: {}", outputPath);
        } catch (Exception e) {
            log.error("Failed to export PDF: {}", e.getMessage(), e);
            throw e;
        }

        return outputPath;
    }

    /**
     * Build parameters map for JasperReports
     */
    private Map<String, Object> buildJasperParameters(TicketDTO ticketDTO) {
        Map<String, Object> params = new HashMap<>();

        // Company Info
        params.put("COMPANY_NAME", ticketDTO.getCompanyName());
        params.put("COMPANY_ADDRESS", ticketDTO.getCompanyAddress());
        params.put("COMPANY_PHONE", ticketDTO.getCompanyPhone());
        params.put("COMPANY_NIT", ticketDTO.getCompanyNit());
        params.put("COMPANY_NRC", ticketDTO.getCompanyNrc());
        params.put("COMPANY_SLOGAN", ticketDTO.getCompanySlogan());

        // Order Info
        params.put("ORDER_NUMBER", ticketDTO.getOrderNumber());
        params.put("ORDER_DATE", ticketDTO.getFecha());
        params.put("ORDER_TYPE", ticketDTO.getOrderType());
        params.put("SUCURSAL", ticketDTO.getSucursal());

        // Customer Info
        params.put("CUSTOMER_NAME", ticketDTO.getCustomerName());
        params.put("CUSTOMER_PHONE", ticketDTO.getCustomerPhone());
        params.put("CUSTOMER_EMAIL", ticketDTO.getCustomerEmail());
        params.put("DELIVERY_ADDRESS", ticketDTO.getDeliveryAddress());

        // Cashier Info
        params.put("CASHIER_NAME", ticketDTO.getCashierName());

        // Totals
        params.put("SUBTOTAL", ticketDTO.getSubtotal());
        params.put("DISCOUNT_AMOUNT", ticketDTO.getDiscountAmount());
        params.put("DISCOUNT_DESCRIPTION", ticketDTO.getDiscountDescription());
        params.put("TAX_AMOUNT", ticketDTO.getTaxAmount());
        params.put("SHIPPING_COST", ticketDTO.getShippingCost());
        params.put("TOTAL", ticketDTO.getTotal());

        // Payment Info
        params.put("AMOUNT_PAID", ticketDTO.getAmountPaid());
        params.put("CHANGE_AMOUNT", ticketDTO.getChangeAmount());
        params.put("PAYMENT_STATUS", ticketDTO.getPaymentStatus());

        // Build payment methods string (null-safe)
        String paymentMethods = "";
        if (ticketDTO.getPayments() != null && !ticketDTO.getPayments().isEmpty()) {
            paymentMethods = ticketDTO.getPayments().stream()
                    .filter(p -> p.getAmount() != null)
                    .map(p -> String.format("%s: $%.2f",
                            p.getPaymentMethod() != null ? p.getPaymentMethod() : "N/A",
                            p.getAmount()))
                    .collect(Collectors.joining(" | "));
        }
        params.put("PAYMENT_METHODS", paymentMethods);

        // Additional Info
        params.put("CUSTOMER_NOTES", ticketDTO.getCustomerNotes());
        params.put("PROMO_CODE", ticketDTO.getPromoCode());
        params.put("TOTAL_ITEMS", ticketDTO.getTotalItems());
        params.put("FOOTER_MESSAGE", ticketDTO.getFooterMessage());

        return params;
    }

    /**
     * Generate beautiful TXT content for thermal printing
     */
    public String generateTxtContent(TicketDTO ticketDTO) {
        StringBuilder sb = new StringBuilder();

        // Header with decorative border
        sb.append(generateLine('='));
        sb.append(centerText(ticketDTO.getCompanyName())).append("\n");
        sb.append(centerText(ticketDTO.getCompanySlogan())).append("\n");
        sb.append(generateLine('-'));

        // Company Info
        sb.append(centerText(ticketDTO.getCompanyAddress())).append("\n");
        sb.append(centerText("Tel: " + ticketDTO.getCompanyPhone())).append("\n");
        sb.append(centerText("NIT: " + ticketDTO.getCompanyNit())).append("\n");
        sb.append(centerText("NRC: " + ticketDTO.getCompanyNrc())).append("\n");
        sb.append(generateLine('='));

        // Order Info Box
        sb.append("\n");
        sb.append(generateDoubleLine());
        sb.append(centerText("** TICKET DE VENTA **")).append("\n");
        sb.append(generateDoubleLine());

        sb.append(formatKeyValue("Orden", ticketDTO.getOrderNumber())).append("\n");
        sb.append(formatKeyValue("Fecha", ticketDTO.getFecha())).append("\n");
        sb.append(formatKeyValue("Tipo", formatOrderType(ticketDTO.getOrderType()))).append("\n");
        sb.append(formatKeyValue("Sucursal", ticketDTO.getSucursal())).append("\n");

        if (ticketDTO.getCashierName() != null) {
            sb.append(formatKeyValue("Cajero", ticketDTO.getCashierName())).append("\n");
        }

        sb.append(generateLine('-'));

        // Customer Info
        if (ticketDTO.getCustomerName() != null || ticketDTO.getCustomerPhone() != null) {
            sb.append(centerText("- DATOS DEL CLIENTE -")).append("\n");
            if (ticketDTO.getCustomerName() != null) {
                sb.append(formatKeyValue("Cliente", ticketDTO.getCustomerName())).append("\n");
            }
            if (ticketDTO.getCustomerPhone() != null) {
                sb.append(formatKeyValue("Telefono", ticketDTO.getCustomerPhone())).append("\n");
            }
            if (ticketDTO.getCustomerEmail() != null) {
                sb.append(formatKeyValue("Email", ticketDTO.getCustomerEmail())).append("\n");
            }
            if (ticketDTO.getDeliveryAddress() != null) {
                sb.append("Direccion:\n");
                sb.append(wrapText("  " + ticketDTO.getDeliveryAddress())).append("\n");
            }
            sb.append(generateLine('-'));
        }

        // Items Header
        sb.append("\n");
        sb.append(centerText("- DETALLE DE PRODUCTOS -")).append("\n");
        sb.append(generateLine('-'));
        sb.append(String.format("%-4s %-18s %8s %9s%n", "CANT", "PRODUCTO", "P.UNIT", "TOTAL"));
        sb.append(generateLine('-'));

        // Items
        if (ticketDTO.getItems() != null && !ticketDTO.getItems().isEmpty()) {
            for (TicketDTO.TicketItemDTO item : ticketDTO.getItems()) {
                String productName = truncateText(item.getProductName(), 18);
                sb.append(String.format("%-4d %-18s %8s %9s%n",
                        item.getQuantity(),
                        productName,
                        formatCurrency(item.getUnitPrice()),
                        formatCurrency(item.getTotalPrice())));

                // Options/extras with quantity and subtotal
                if (item.getOptions() != null && !item.getOptions().isEmpty()) {
                    for (TicketDTO.TicketItemOptionDTO option : item.getOptions()) {
                        StringBuilder optLine = new StringBuilder("  + ");
                        optLine.append(option.getOptionName());

                        // Show quantity if more than 1
                        if (option.getQuantity() != null && option.getQuantity() > 1) {
                            optLine.append(" x").append(option.getQuantity());
                        }

                        // Show subtotal if has price
                        if (option.getSubtotal() != null && option.getSubtotal().compareTo(BigDecimal.ZERO) > 0) {
                            String optSubtotal = formatCurrency(option.getSubtotal());
                            int padding = TICKET_WIDTH - optLine.length() - optSubtotal.length() - 2;
                            if (padding > 0) {
                                optLine.append(" ".repeat(padding));
                            }
                            optLine.append(" ").append(optSubtotal);
                        }

                        sb.append(truncateText(optLine.toString(), TICKET_WIDTH)).append("\n");
                    }

                    // Show options total
                    BigDecimal optionsTotal = item.getOptionsTotalAmount();
                    if (optionsTotal.compareTo(BigDecimal.ZERO) > 0) {
                        // Multiply by item quantity for the total
                        BigDecimal totalOptionsForItem = optionsTotal.multiply(new BigDecimal(item.getQuantity()));
                        sb.append(formatAmountLine("     Subtotal extras", totalOptionsForItem)).append("\n");
                    }
                }

                // Item discount
                if (item.getDiscountAmount() != null &&
                        item.getDiscountAmount().compareTo(BigDecimal.ZERO) > 0) {
                    sb.append(String.format("     Descuento: -%s%n", formatCurrency(item.getDiscountAmount())));
                }
            }
        }

        sb.append(generateLine('-'));

        // Totals Section
        sb.append("\n");
        sb.append(formatAmountLine("Subtotal", ticketDTO.getSubtotal())).append("\n");

        if (ticketDTO.getDiscountAmount() != null &&
                ticketDTO.getDiscountAmount().compareTo(BigDecimal.ZERO) > 0) {
            String discountLabel = "Descuento";
            if (ticketDTO.getDiscountDescription() != null) {
                discountLabel += " (" + ticketDTO.getDiscountDescription() + ")";
            }
            sb.append(formatAmountLine(discountLabel, ticketDTO.getDiscountAmount().negate())).append("\n");
        }

        if (ticketDTO.getShippingCost() != null &&
                ticketDTO.getShippingCost().compareTo(BigDecimal.ZERO) > 0) {
            sb.append(formatAmountLine("Envio", ticketDTO.getShippingCost())).append("\n");
        }

        sb.append(formatAmountLine("IVA (13%)", ticketDTO.getTaxAmount())).append("\n");

        sb.append(generateLine('='));

        // Total with emphasis
        sb.append(centerText(String.format("*** TOTAL: %s ***", formatCurrency(ticketDTO.getTotal())))).append("\n");

        sb.append(generateLine('='));

        // Payment Info
        sb.append("\n");
        sb.append(centerText("- FORMA DE PAGO -")).append("\n");
        sb.append(generateLine('-'));

        if (ticketDTO.getPayments() != null && !ticketDTO.getPayments().isEmpty()) {
            for (TicketDTO.TicketPaymentDTO payment : ticketDTO.getPayments()) {
                sb.append(formatAmountLine(payment.getPaymentMethod(), payment.getAmount())).append("\n");

                if (payment.getCardLastFour() != null) {
                    sb.append(String.format("  Tarjeta: **** **** **** %s%n", payment.getCardLastFour()));
                }
                if (payment.getAuthorizationCode() != null) {
                    sb.append(String.format("  Autorizacion: %s%n", payment.getAuthorizationCode()));
                }
            }
        }

        if (ticketDTO.getAmountPaid() != null) {
            sb.append(generateLine('-'));
            sb.append(formatAmountLine("Total Pagado", ticketDTO.getAmountPaid())).append("\n");

            if (ticketDTO.getChangeAmount() != null &&
                    ticketDTO.getChangeAmount().compareTo(BigDecimal.ZERO) > 0) {
                sb.append(formatAmountLine("Cambio", ticketDTO.getChangeAmount())).append("\n");
            }
        }

        sb.append(generateLine('='));

        // Customer Notes
        if (ticketDTO.getCustomerNotes() != null && !ticketDTO.getCustomerNotes().isEmpty()) {
            sb.append("\n");
            sb.append(centerText("- NOTAS -")).append("\n");
            sb.append(wrapText(ticketDTO.getCustomerNotes())).append("\n");
            sb.append(generateLine('-'));
        }

        // Footer
        sb.append("\n");
        sb.append(generateStarLine());
        sb.append(centerText("GRACIAS POR SU PREFERENCIA!")).append("\n");
        sb.append(centerText(ticketDTO.getCompanySlogan())).append("\n");
        sb.append(generateStarLine());

        // Legal info
        sb.append("\n");
        sb.append(centerText("Este documento es su comprobante")).append("\n");
        sb.append(centerText("de compra. Conservelo.")).append("\n");

        // Timestamp
        sb.append("\n");
        sb.append(centerText("Impreso: " + LocalDateTime.now().format(DATE_FORMATTER))).append("\n");

        return sb.toString();
    }

    /**
     * Save TXT content to file
     */
    private String saveTxtFile(String orderNumber, String content) throws Exception {
        Path outputDir = Paths.get(ticketConfig.getTxt().getOutputPath());
        Files.createDirectories(outputDir);

        String fileName = String.format("ticket_%s_%s.txt",
                orderNumber.replace("-", "_"),
                LocalDateTime.now().format(FILE_DATE_FORMATTER));
        Path filePath = outputDir.resolve(fileName);

        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath.toFile()))) {
            writer.print(content);
        }

        return filePath.toString();
    }

    // ==================== Helper Methods ====================

    private String generateLine(char c) {
        return String.valueOf(c).repeat(TICKET_WIDTH) + "\n";
    }

    private String generateDoubleLine() {
        return "=" + "=".repeat(TICKET_WIDTH - 2) + "=\n";
    }

    private String generateStarLine() {
        return "*".repeat(TICKET_WIDTH) + "\n";
    }

    private String centerText(String text) {
        if (text == null) return "";
        if (text.length() >= TICKET_WIDTH) return text;
        int padding = (TICKET_WIDTH - text.length()) / 2;
        return " ".repeat(padding) + text;
    }

    private String formatKeyValue(String key, String value) {
        if (value == null) value = "";
        int maxValueLength = TICKET_WIDTH - key.length() - 3;
        String truncatedValue = truncateText(value, maxValueLength);
        return String.format("%s: %s", key, truncatedValue);
    }

    private String formatAmountLine(String label, BigDecimal amount) {
        String amountStr = formatCurrency(amount);
        int spaces = TICKET_WIDTH - label.length() - amountStr.length();
        return label + " ".repeat(Math.max(1, spaces)) + amountStr;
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
            int end = Math.min(index + TICKET_WIDTH, text.length());
            result.append(text, index, end);
            if (end < text.length()) {
                result.append("\n");
            }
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

    /**
     * Get just the TXT content without saving
     */
    @Transactional(readOnly = true)
    public String getTicketTxtContent(Long orderId) {
        Order order = loadOrderWithAllDetails(orderId);
        TicketDTO ticketDTO = buildTicketDTO(order);
        return generateTxtContent(ticketDTO);
    }

    /**
     * Build TicketDTO by order ID
     */
    @Transactional(readOnly = true)
    public TicketDTO buildTicketDTOById(Long orderId) {
        Order order = loadOrderWithAllDetails(orderId);
        return buildTicketDTO(order);
    }

    /**
     * Generate only PDF
     */
    @Transactional(readOnly = true)
    public String generatePdfOnly(Long orderId) throws Exception {
        Order order = loadOrderWithAllDetails(orderId);
        TicketDTO ticketDTO = buildTicketDTO(order);
        return generatePdf(ticketDTO);
    }

    /**
     * Generate only TXT
     */
    @Transactional(readOnly = true)
    public String generateTxtOnly(Long orderId) throws Exception {
        Order order = loadOrderWithAllDetails(orderId);
        TicketDTO ticketDTO = buildTicketDTO(order);
        String content = generateTxtContent(ticketDTO);
        return saveTxtFile(order.getOrderNumber(), content);
    }
}
