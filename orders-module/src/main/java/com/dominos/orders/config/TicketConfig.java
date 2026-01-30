package com.dominos.orders.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "ticket")
public class TicketConfig {

    private PdfConfig pdf = new PdfConfig();
    private TxtConfig txt = new TxtConfig();
    private CompanyConfig company = new CompanyConfig();

    @Data
    public static class PdfConfig {
        private String outputPath = "./data/tickets/pdf";
        private String templatePath = "classpath:templates/ticket_template.jrxml";
    }

    @Data
    public static class TxtConfig {
        private String outputPath = "./data/tickets/txt";
    }

    @Data
    public static class CompanyConfig {
        private String name = "DOMINO'S PIZZA";
        private String address = "Col. Escalon, San Salvador";
        private String phone = "(503) 2555-1234";
        private String nit = "0614-123456-001-9";
        private String nrc = "123456-7";
        private String slogan = "Mejor Ingredientes. Mejor Pizza.";
    }
}
