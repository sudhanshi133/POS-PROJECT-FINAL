package com.increff.invoice.dto;

import com.increff.invoice.exception.ApiException;
import com.increff.invoice.model.DailyReportRequest;
import com.increff.invoice.service.InvoiceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

import java.io.IOException;
import java.util.Map;

@Component
public class DailyReportDto {
    private static final Logger logger = LoggerFactory.getLogger(DailyReportDto.class);

    @Autowired
    private InvoiceService invoiceGenerator;
    
    public ResponseEntity<?> generateDailyReport(DailyReportRequest request, String accept) {
        logger.info("Received request to generate daily report from {} to {}", 
                   request.getStartDate(), request.getEndDate());
        
        try {
            byte[] pdfBytes = invoiceGenerator.generateDailyReport(
                request.getStartDate(), request.getEndDate());
            logger.info("Successfully generated daily report PDF");

            if (accept.contains(MediaType.APPLICATION_PDF_VALUE)) {
                return createPdfResponse(pdfBytes);
            } else {
                return createJsonResponse(pdfBytes);
            }
        } catch (IOException e) {
            throw new ApiException("Failed to generate daily report: " + e.getMessage(), e);
        } catch (RestClientException e) {
            throw new ApiException("Failed to connect to backend server. Please ensure the backend server is running.", e);
        } catch (Exception e) {
            throw new ApiException("An unexpected error occurred: " + e.getMessage(), e);
        }
    }

    private ResponseEntity<?> createPdfResponse(byte[] pdfBytes) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "daily_report.pdf");
        return ResponseEntity.ok().headers(headers).body(pdfBytes);
    }

    private ResponseEntity<?> createJsonResponse(byte[] pdfBytes) {
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_JSON)
            .body(Map.of(
                "message", "Report generated successfully",
                "size", String.valueOf(pdfBytes.length)
            ));
    }
} 