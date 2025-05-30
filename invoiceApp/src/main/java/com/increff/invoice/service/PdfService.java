package com.increff.invoice.service;

import com.increff.invoice.pojo.InvoicePojo;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.properties.UnitValue;
import org.springframework.http.ResponseEntity;
import com.increff.invoice.exception.ApiException;
import com.increff.invoice.model.form.DailyReportData;
import com.increff.invoice.model.form.OrderData;
import com.increff.invoice.model.form.SalesReportData;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PdfService {
    private static final String ORDER_SERVICE_URL = "http://localhost:9001/pos/api/order/get";
    private static final String DAILY_REPORT_SERVICE_URL = "http://localhost:9001/pos/api/reports/daily/filter";
    private static final Logger logger = LoggerFactory.getLogger(PdfService.class);

    @Autowired
    private RestTemplate restTemplate;

    public byte[] generateInvoicePdf(InvoicePojo invoicePojo) throws ApiException {
        try {
            String url = ORDER_SERVICE_URL + "/" + invoicePojo.getOrderId();
            logger.info("Attempting to fetch order data from: {}", url);
            
            ResponseEntity<OrderData> response = restTemplate.getForEntity(url, OrderData.class);
            
            logger.info("Received response status: {}", response.getStatusCode());
            OrderData orderData = response.getBody();
            
            if (orderData == null) {
                logger.error("Order data is null in response");
                throw new ApiException("Failed to get order data");
            }
            
            logger.info("Successfully retrieved order data: orderId={}, name={}, totalPrice={}, items={}", 
                orderData.getOrderId(), 
                orderData.getName(), 
                orderData.getTotalPrice(),
                orderData.getOrderItems().size());

            // Generate PDF
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            // Add content to PDF
            addContentToPdf(document, orderData);

            // Close document
            document.close();

            return baos.toByteArray();
        } catch (Exception e) {
            logger.error("Error generating invoice PDF: {}", e.getMessage(), e);
            throw new ApiException("Error generating invoice PDF: " + e.getMessage());
        }
    }

    public byte[] generateSalesReportPdf(LocalDateTime startDate, LocalDateTime endDate, String clientName, SalesReportData[] reportData) throws ApiException {
        try {
            if (reportData == null || reportData.length == 0) {
                throw new ApiException("No data provided for sales report");
            }

            // Generate PDF
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            // Add content to PDF
            addSalesReportContentToPdf(document, reportData);

            // Close document
            document.close();

            return baos.toByteArray();
        } catch (Exception e) {
            logger.error("Error generating sales report PDF", e);
            throw new ApiException("Error generating sales report PDF: " + e.getMessage());
        }
    }

    public byte[] generateDailyReportPdf(LocalDateTime startDate, LocalDateTime endDate, DailyReportData[] reportData) throws ApiException {
        try {
            logger.info("Generating daily report PDF for period: {} to {}", startDate, endDate);
            
            // Create request body
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("startDate", startDate.toLocalDate().toString());
            requestBody.put("endDate", endDate.toLocalDate().toString());
            
            logger.info("Sending request to: {} with body: {}", DAILY_REPORT_SERVICE_URL, requestBody);
            
            ResponseEntity<Map> response = restTemplate.postForEntity(
                DAILY_REPORT_SERVICE_URL,
                requestBody,
                Map.class
            );
            
            logger.info("Received response status: {}", response.getStatusCode());
            
            if (response.getBody() == null || !response.getBody().containsKey("list")) {
                throw new ApiException("Invalid response format from daily report service");
            }
            
            List<Map<String, Object>> reportList = (List<Map<String, Object>>) response.getBody().get("list");
            if (reportList == null || reportList.isEmpty()) {
                throw new ApiException("No data available for the selected date range");
            }

            // Generate PDF
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            // Add content to PDF
            addDailyReportContentToPdf(document, reportList);

            // Close document
            document.close();

            return baos.toByteArray();
        } catch (Exception e) {
            logger.error("Error generating daily report PDF: {}", e.getMessage(), e);
            throw new ApiException("Error generating daily report PDF: " + e.getMessage());
        }
    }

    private void addContentToPdf(Document document, OrderData orderData) {
        // Add title
        Paragraph title = new Paragraph("INVOICE")
                .setTextAlignment(TextAlignment.CENTER)
                .setFontSize(20)
                .setBold();
        document.add(title);

        // Add order details
        document.add(new Paragraph("Order ID: " + orderData.getOrderId()));
        document.add(new Paragraph("Date: " + orderData.getOrderTime().split(" ")[0]));
        document.add(new Paragraph("Customer: " + orderData.getName()));
        if (orderData.getPhoneNumber() != null && !orderData.getPhoneNumber().isEmpty()) {
            document.add(new Paragraph("Contact: " + orderData.getPhoneNumber()));
        }

        // Create table for items
        Table table = new Table(UnitValue.createPercentArray(new float[]{40, 20, 20, 20}));
        table.setWidth(UnitValue.createPercentValue(100));

        // Add headers
        String[] headers = {"Item", "Quantity", "Price", "Total"};
        for (String header : headers) {
            Cell cell = new Cell().add(new Paragraph(header))
                    .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                    .setBold();
            table.addHeaderCell(cell);
        }

        // Add items
        orderData.getOrderItems().forEach(item -> {
            table.addCell(new Cell().add(new Paragraph(item.getProductName())));
            table.addCell(new Cell().add(new Paragraph(String.valueOf(item.getQuantity()))));
            table.addCell(new Cell().add(new Paragraph(String.format("%.2f", item.getSellingPrice()))));
            table.addCell(new Cell().add(new Paragraph(String.format("%.2f", item.getTotalPrice()))));
        });

        document.add(table);

        // Add total
        document.add(new Paragraph("Total Amount: " + String.format("%.2f", orderData.getTotalPrice()))
                .setBold()
                .setTextAlignment(TextAlignment.RIGHT));
    }

    private void addSalesReportContentToPdf(Document document, SalesReportData[] reportData) {
        // Add title
        Paragraph title = new Paragraph("SALES REPORT")
                .setTextAlignment(TextAlignment.CENTER)
                .setFontSize(20)
                .setBold();
        document.add(title);

        // Create table for report data
        Table table = new Table(UnitValue.createPercentArray(new float[]{25, 25, 20, 15, 15}));
        table.setWidth(UnitValue.createPercentValue(100));

        // Add headers
        String[] headers = {"Client Name", "Product Name", "Barcode", "Quantity", "Revenue"};
        for (String header : headers) {
            Cell cell = new Cell().add(new Paragraph(header))
                    .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                    .setBold();
            table.addHeaderCell(cell);
        }

        // Add data rows
        for (SalesReportData data : reportData) {
            table.addCell(new Cell().add(new Paragraph(data.getClientName())));
            table.addCell(new Cell().add(new Paragraph(data.getProductName())));
            table.addCell(new Cell().add(new Paragraph(data.getBarcode())));
            table.addCell(new Cell().add(new Paragraph(String.valueOf(data.getQuantity()))));
            table.addCell(new Cell().add(new Paragraph(String.format("%.2f", data.getRevenue()))));
        }

        document.add(table);
    }

    private void addDailyReportContentToPdf(Document document, List<Map<String, Object>> reportData) {
        // Add title
        Paragraph title = new Paragraph("DAILY REPORT")
                .setTextAlignment(TextAlignment.CENTER)
                .setFontSize(20)
                .setBold();
        document.add(title);

        // Create table for report data
        Table table = new Table(UnitValue.createPercentArray(new float[]{25, 25, 25, 25}));
        table.setWidth(UnitValue.createPercentValue(100));

        // Add headers
        String[] headers = {"Date", "Order Count", "Total Items", "Revenue"};
        for (String header : headers) {
            Cell cell = new Cell().add(new Paragraph(header))
                    .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                    .setBold();
            table.addHeaderCell(cell);
        }

        // Add data rows
        for (Map<String, Object> data : reportData) {
            table.addCell(new Cell().add(new Paragraph(data.get("date").toString())));
            table.addCell(new Cell().add(new Paragraph(data.get("orderCount").toString())));
            table.addCell(new Cell().add(new Paragraph(data.get("totalItems").toString())));
            table.addCell(new Cell().add(new Paragraph(String.format("%.2f", Double.parseDouble(data.get("revenue").toString())))));
        }

        document.add(table);
    }
} 