package com.increff.invoice.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.increff.invoice.model.InvoiceData;
import com.increff.invoice.model.InvoiceItemData;
import com.increff.invoice.model.DailyReportData;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;

@Component
public class InvoiceService {
    private static final Logger logger = LoggerFactory.getLogger(InvoiceService.class);
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final String backendUrl;
    private final String dailyReportUrl;

    public InvoiceService(RestTemplate restTemplate, ObjectMapper objectMapper,
                          @Value("${backend.url:http://localhost:9001/pos/api/order/get}") String backendUrl,
                          @Value("${backend.daily-report.url:http://localhost:9001/pos/api/reports/daily/filter}") String dailyReportUrl) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.backendUrl = backendUrl;
        this.dailyReportUrl = dailyReportUrl;
    }

    public byte[] generateInvoice(Long orderId) throws IOException {
        logger.info("Starting invoice generation for order ID: {}", orderId);
        
        // Fetch order data from backend
        String orderData = fetchOrderData(orderId);
        logger.info("Raw JSON response from backend: {}", orderData);

        // Parse order data
        InvoiceData invoice = parseOrderData(orderData);
        logger.info("Order data parsed successfully. Order details: ID={}, Total Price={}, Items={}, Customer={}, Phone={}", 
            invoice.getOrderId(), 
            invoice.getTotalPrice(), 
            invoice.getOrderItems().size(),
            invoice.getClientName(),
            invoice.getClientPhone());

        // Generate PDF
        logger.info("Generating PDF for order...");
        return generatePdf(invoice);
    }

    public byte[] generateDailyReport(LocalDate startDate, LocalDate endDate) throws IOException {
        logger.info("Starting daily report generation from {} to {}", startDate, endDate);
        
        // Fetch report data from backend
        String reportData = fetchDailyReportData(startDate, endDate);
        logger.info("Raw JSON response from backend: {}", reportData);

        // Parse report data
        List<DailyReportData> report = parseDailyReportData(reportData);
        logger.info("Report data parsed successfully. Number of days: {}", report.size());

        // Check if report is empty
        if (report.isEmpty()) {
            logger.warn("No data found for the specified date range");
            // Create a PDF with a message indicating no data
            try (PDDocument document = new PDDocument()) {
                PDPage page = new PDPage();
                document.addPage(page);

                try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                    contentStream.setFont(PDType1Font.HELVETICA_BOLD, 12);
                    
                    // Add header
                    addDailyReportHeader(contentStream, startDate, endDate);
                    
                    // Add message
                    contentStream.beginText();
                    contentStream.setFont(PDType1Font.HELVETICA, 12);
                    contentStream.newLineAtOffset(50, 600);
                    contentStream.showText("No data available for the specified date range.");
                    contentStream.endText();
                    
                    // Add footer
                    addFooter(contentStream);
                }

                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                document.save(outputStream);
                return outputStream.toByteArray();
            }
        }

        // Generate PDF with data
        logger.info("Generating PDF for daily report...");
        return generateDailyReportPdf(report, startDate, endDate);
    }

    private String fetchOrderData(Long orderId) throws IOException {
        try {
            String url = backendUrl + "/" + orderId;
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new IOException("Failed to fetch order data. Status: " + response.getStatusCode());
            }
            return response.getBody();
        } catch (Exception e) {
            logger.error("Error fetching order data: {}", e.getMessage());
            throw new IOException("Failed to fetch order data: " + e.getMessage());
        }
    }

    private InvoiceData parseOrderData(String orderData) throws IOException {
        try {
            InvoiceData invoice = objectMapper.readValue(orderData, InvoiceData.class);
            logger.debug("Parsed invoice data: {}", objectMapper.writeValueAsString(invoice));
            return invoice;
        } catch (Exception e) {
            logger.error("Error parsing order data: {}", e.getMessage());
            throw new IOException("Failed to parse order data: " + e.getMessage());
        }
    }

    private byte[] generatePdf(InvoiceData invoice) throws IOException {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);

            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                // Set up fonts
                contentStream.setFont(PDType1Font.HELVETICA_BOLD, 12);
                
                // Add header
                addHeader(contentStream, invoice);
                
                // Add customer details
                addCustomerDetails(contentStream, invoice);
                
                // Add items table
                addInvoiceTable(contentStream, invoice);
                
                // Add footer
                addFooter(contentStream);
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            document.save(outputStream);
            return outputStream.toByteArray();
        } catch (Exception e) {
            logger.error("Error generating PDF: {}", e.getMessage());
            throw new IOException("Failed to generate PDF: " + e.getMessage());
        }
    }

    private String fetchDailyReportData(LocalDate startDate, LocalDate endDate) throws IOException {
        try {
            String url = dailyReportUrl;
            logger.info("Fetching daily report data from URL: {}", url);
            logger.info("Request parameters - startDate: {}, endDate: {}", startDate, endDate);
            
            // Create request body
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("startDate", startDate.toString());
            requestBody.put("endDate", endDate.toString());
            
            logger.info("Request body: {}", objectMapper.writeValueAsString(requestBody));
            
            try {
                // Use postForEntity instead of getForEntity
                ResponseEntity<String> response = restTemplate.postForEntity(url, requestBody, String.class);
                logger.info("Response status: {}", response.getStatusCode());
                
                if (!response.getStatusCode().is2xxSuccessful()) {
                    String errorMsg = "Failed to fetch report data. Status: " + response.getStatusCode();
                    logger.error(errorMsg);
                    throw new IOException(errorMsg);
                }
                
                String responseBody = response.getBody();
                logger.info("Received response from backend: {}", responseBody);
                return responseBody;
            } catch (RestClientException e) {
                logger.error("Error connecting to backend at {}: {}", url, e.getMessage());
                throw new IOException("Failed to connect to backend at " + url + ": " + e.getMessage());
            }
        } catch (Exception e) {
            logger.error("Error fetching report data: {}", e.getMessage(), e);
            throw new IOException("Failed to fetch report data: " + e.getMessage());
        }
    }

    private List<DailyReportData> parseDailyReportData(String reportData) throws IOException {
        try {
            // Parse the response as a JsonNode to handle the outer object
            JsonNode rootNode = objectMapper.readTree(reportData);
            JsonNode listNode = rootNode.get("list");
            
            if (listNode == null || !listNode.isArray()) {
                logger.warn("No 'list' array found in response");
                return new ArrayList<>();
            }
            
            List<DailyReportData> report = objectMapper.convertValue(listNode, 
                objectMapper.getTypeFactory().constructCollectionType(List.class, DailyReportData.class));
            
            logger.debug("Parsed report data: {}", objectMapper.writeValueAsString(report));
            return report;
        } catch (Exception e) {
            logger.error("Error parsing report data: {}", e.getMessage());
            throw new IOException("Failed to parse report data: " + e.getMessage());
        }
    }

    private byte[] generateDailyReportPdf(List<DailyReportData> report, LocalDate startDate, LocalDate endDate) throws IOException {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);

            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                // Set up fonts
                contentStream.setFont(PDType1Font.HELVETICA_BOLD, 12);
                
                // Add header
                addDailyReportHeader(contentStream, startDate, endDate);
                
                // Add report table
                addDailyReportTable(contentStream, report);
                
                // Add footer
                addFooter(contentStream);
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            document.save(outputStream);
            return outputStream.toByteArray();
        } catch (Exception e) {
            logger.error("Error generating PDF: {}", e.getMessage());
            throw new IOException("Failed to generate PDF: " + e.getMessage());
        }
    }

    private void addHeader(PDPageContentStream contentStream, InvoiceData invoice) throws IOException {
        // Center the INVOICE text
        contentStream.beginText();
        contentStream.setFont(PDType1Font.HELVETICA_BOLD, 20);
        String invoiceText = "INVOICE";
        float textWidth = PDType1Font.HELVETICA_BOLD.getStringWidth(invoiceText) / 1000 * 20; // Convert to points
        float pageWidth = 612; // Standard US Letter width in points
        float centerX = (pageWidth - textWidth) / 2;
        contentStream.newLineAtOffset(centerX, 750);
        contentStream.showText(invoiceText);
        contentStream.endText();

        // Add invoice number and date on the same line
        contentStream.beginText();
        contentStream.setFont(PDType1Font.HELVETICA, 10);
        contentStream.newLineAtOffset(50, 730);
        contentStream.showText("Invoice #: " + invoice.getOrderId());
        contentStream.endText();

        // Add date aligned to the right
        String dateText;
        try {
            dateText = "Date: " + (invoice.getOrderTime() != null ? 
                invoice.getOrderTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) :
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        } catch (Exception e) {
            logger.warn("Error formatting date, using current time: {}", e.getMessage());
            dateText = "Date: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        }

        float dateTextWidth = PDType1Font.HELVETICA.getStringWidth(dateText) / 1000 * 10; // Convert to points
        float rightAlignedX = pageWidth - dateTextWidth - 50; // 50 points margin from right edge

        contentStream.beginText();
        contentStream.setFont(PDType1Font.HELVETICA, 10);
        contentStream.newLineAtOffset(rightAlignedX, 730);
        contentStream.showText(dateText);
        contentStream.endText();
    }

    private void addCustomerDetails(PDPageContentStream contentStream, InvoiceData invoice) throws IOException {
        contentStream.beginText();
        contentStream.setFont(PDType1Font.HELVETICA_BOLD, 12);
        contentStream.newLineAtOffset(50, 680);
        contentStream.showText("Customer Details");
        contentStream.endText();

        contentStream.beginText();
        contentStream.setFont(PDType1Font.HELVETICA, 10);
        contentStream.newLineAtOffset(50, 665);
        contentStream.showText("Name: " + invoice.getClientName());
        contentStream.endText();

        contentStream.beginText();
        contentStream.newLineAtOffset(50, 650);
        contentStream.showText("Phone: " + invoice.getClientPhone());
        contentStream.endText();
    }

    private void addInvoiceTable(PDPageContentStream contentStream, InvoiceData invoice) throws IOException {
        float startX = 50;
        float startY = 620;
        float lineHeight = 20;
        float[] columnWidths = {150, 100, 100, 100}; // Widths for Item, Quantity, Price, Total columns
        float totalWidth = 0;
        for (float width : columnWidths) {
            totalWidth += width;
        }

        // Calculate total number of rows (items + header + total row)
        int totalRows = invoice.getOrderItems().size() + 2; // +2 for header and total row
        float tableHeight = totalRows * lineHeight;

        // Draw table header box
        contentStream.setLineWidth(1.5f);
        contentStream.addRect(startX, startY - 15, totalWidth, lineHeight);
        contentStream.stroke();

        // Draw vertical lines for columns
        float currentX = startX;
        for (float width : columnWidths) {
            currentX += width;
            contentStream.moveTo(currentX, startY - 15);
            contentStream.lineTo(currentX, startY - 15 - tableHeight + lineHeight); // Stop at the bottom of the table
            contentStream.stroke();
        }

        // Add header text
        contentStream.beginText();
        contentStream.setFont(PDType1Font.HELVETICA_BOLD, 10);
        contentStream.newLineAtOffset(startX + 5, startY - 10);
        contentStream.showText("Item");
        contentStream.endText();

        contentStream.beginText();
        contentStream.newLineAtOffset(startX + columnWidths[0] + 5, startY - 10);
        contentStream.showText("Quantity");
        contentStream.endText();

        contentStream.beginText();
        contentStream.newLineAtOffset(startX + columnWidths[0] + columnWidths[1] + 5, startY - 10);
        contentStream.showText("Price");
        contentStream.endText();

        contentStream.beginText();
        contentStream.newLineAtOffset(startX + columnWidths[0] + columnWidths[1] + columnWidths[2] + 5, startY - 10);
        contentStream.showText("Total");
        contentStream.endText();

        // Draw table rows
        float y = startY - lineHeight;
        for (InvoiceItemData item : invoice.getOrderItems()) {
            // Draw row box
            contentStream.addRect(startX, y - 15, totalWidth, lineHeight);
            contentStream.stroke();

            // Add row content
            contentStream.beginText();
            contentStream.setFont(PDType1Font.HELVETICA, 10);
            contentStream.newLineAtOffset(startX + 5, y - 10);
            contentStream.showText(item.getProductName());
            contentStream.endText();

            contentStream.beginText();
            contentStream.newLineAtOffset(startX + columnWidths[0] + 5, y - 10);
            contentStream.showText(String.valueOf(item.getQuantity()));
            contentStream.endText();

            contentStream.beginText();
            contentStream.newLineAtOffset(startX + columnWidths[0] + columnWidths[1] + 5, y - 10);
            contentStream.showText("Rs. " + String.format("%.2f", item.getSellingPrice()));
            contentStream.endText();

            contentStream.beginText();
            contentStream.newLineAtOffset(startX + columnWidths[0] + columnWidths[1] + columnWidths[2] + 5, y - 10);
            contentStream.showText("Rs. " + String.format("%.2f", item.getTotalPrice()));
            contentStream.endText();

            y -= lineHeight;
        }

        // Draw total row
        contentStream.setLineWidth(2.0f); // Make total row border thicker
        contentStream.addRect(startX, y - 15, totalWidth, lineHeight);
        contentStream.stroke();

        // Add total row content
        contentStream.beginText();
        contentStream.setFont(PDType1Font.HELVETICA_BOLD, 10);
        contentStream.newLineAtOffset(startX + 5, y - 10);
        contentStream.showText("Total Amount");
        contentStream.endText();

        // Leave quantity and price columns empty
        contentStream.beginText();
        contentStream.newLineAtOffset(startX + columnWidths[0] + columnWidths[1] + columnWidths[2] + 5, y - 10);
        contentStream.showText("Rs. " + String.format("%.2f", invoice.getTotalPrice()));
        contentStream.endText();
    }

    private void addFooter(PDPageContentStream contentStream) throws IOException {
        contentStream.beginText();
        contentStream.setFont(PDType1Font.HELVETICA, 8);
        contentStream.newLineAtOffset(50, 50);
        contentStream.showText("Thank you for your business!");
        contentStream.endText();
    }

    private void addDailyReportHeader(PDPageContentStream contentStream, LocalDate startDate, LocalDate endDate) throws IOException {
        // Center the REPORT text
        contentStream.beginText();
        contentStream.setFont(PDType1Font.HELVETICA_BOLD, 20);
        String reportText = "DAILY SALES REPORT";
        float textWidth = PDType1Font.HELVETICA_BOLD.getStringWidth(reportText) / 1000 * 20;
        float pageWidth = 612;
        float centerX = (pageWidth - textWidth) / 2;
        contentStream.newLineAtOffset(centerX, 750);
        contentStream.showText(reportText);
        contentStream.endText();

        // Add date range
        contentStream.beginText();
        contentStream.setFont(PDType1Font.HELVETICA, 10);
        contentStream.newLineAtOffset(50, 730);
        contentStream.showText("Period: " + startDate + " to " + endDate);
        contentStream.endText();
    }

    private void addDailyReportTable(PDPageContentStream contentStream, List<DailyReportData> report) throws IOException {
        float startX = 50;
        float startY = 680;
        float lineHeight = 25;
        float[] columnWidths = {150, 100, 100, 120};
        float totalWidth = 0;
        for (float width : columnWidths) {
            totalWidth += width;
        }

        // Calculate total table height
        float tableHeight = (report.size() + 2) * lineHeight; // +2 for header and total row

        // Draw the table structure
        contentStream.setLineWidth(1.0f);
        
        // Draw horizontal lines
        float y = startY - 15;
        for (int i = 0; i <= report.size() + 1; i++) {
            contentStream.moveTo(startX, y);
            contentStream.lineTo(startX + totalWidth, y);
            contentStream.stroke();
            y -= lineHeight;
        }

        // Draw vertical lines
        float x = startX;
        contentStream.moveTo(x, startY - 15);
        contentStream.lineTo(x, startY - 15 - tableHeight);
        contentStream.stroke();

        for (float width : columnWidths) {
            x += width;
            contentStream.moveTo(x, startY - 15);
            contentStream.lineTo(x, startY - 15 - tableHeight);
            contentStream.stroke();
        }

        // Draw thicker outer border
        contentStream.setLineWidth(2.0f);
        contentStream.addRect(startX, startY - 15 - tableHeight, totalWidth, tableHeight);
        contentStream.stroke();

        // Add header text
        contentStream.beginText();
        contentStream.setFont(PDType1Font.HELVETICA_BOLD, 12);
        contentStream.newLineAtOffset(startX + 10, startY - 10);
        contentStream.showText("Date");
        contentStream.endText();

        contentStream.beginText();
        contentStream.newLineAtOffset(startX + columnWidths[0] + 10, startY - 10);
        contentStream.showText("Orders");
        contentStream.endText();

        contentStream.beginText();
        contentStream.newLineAtOffset(startX + columnWidths[0] + columnWidths[1] + 10, startY - 10);
        contentStream.showText("Items");
        contentStream.endText();

        contentStream.beginText();
        contentStream.newLineAtOffset(startX + columnWidths[0] + columnWidths[1] + columnWidths[2] + 10, startY - 10);
        contentStream.showText("Revenue");
        contentStream.endText();

        // Add data rows
        y = startY - lineHeight;
        double totalRevenue = 0;
        int totalOrders = 0;
        int totalItems = 0;

        for (DailyReportData data : report) {
            contentStream.beginText();
            contentStream.setFont(PDType1Font.HELVETICA, 11);
            contentStream.newLineAtOffset(startX + 10, y - 10);
            contentStream.showText(data.getDate().toString());
            contentStream.endText();

            contentStream.beginText();
            contentStream.newLineAtOffset(startX + columnWidths[0] + 10, y - 10);
            contentStream.showText(String.valueOf(data.getOrderCount()));
            contentStream.endText();

            contentStream.beginText();
            contentStream.newLineAtOffset(startX + columnWidths[0] + columnWidths[1] + 10, y - 10);
            contentStream.showText(String.valueOf(data.getTotalItems()));
            contentStream.endText();

            contentStream.beginText();
            contentStream.newLineAtOffset(startX + columnWidths[0] + columnWidths[1] + columnWidths[2] + 10, y - 10);
            contentStream.showText("Rs. " + String.format("%.2f", data.getRevenue()));
            contentStream.endText();

            totalRevenue += data.getRevenue();
            totalOrders += data.getOrderCount();
            totalItems += data.getTotalItems();
            y -= lineHeight;
        }

        // Add total row
        contentStream.beginText();
        contentStream.setFont(PDType1Font.HELVETICA_BOLD, 12);
        contentStream.newLineAtOffset(startX + 10, y - 10);
        contentStream.showText("Total");
        contentStream.endText();

        contentStream.beginText();
        contentStream.newLineAtOffset(startX + columnWidths[0] + 10, y - 10);
        contentStream.showText(String.valueOf(totalOrders));
        contentStream.endText();

        contentStream.beginText();
        contentStream.newLineAtOffset(startX + columnWidths[0] + columnWidths[1] + 10, y - 10);
        contentStream.showText(String.valueOf(totalItems));
        contentStream.endText();

        contentStream.beginText();
        contentStream.newLineAtOffset(startX + columnWidths[0] + columnWidths[1] + columnWidths[2] + 10, y - 10);
        contentStream.showText("Rs. " + String.format("%.2f", totalRevenue));
        contentStream.endText();
    }
} 