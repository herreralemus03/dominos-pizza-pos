package com.dominos.orders.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TicketGenerationResult {
    private String orderNumber;
    private String pdfPath;
    private String txtPath;
    private String txtContent;
    private boolean pdfGenerated;
    private boolean txtGenerated;
    private boolean printedToThermal;
    private String message;

    // Error details for debugging
    private String pdfError;
    private String txtError;
    private String printError;
}
