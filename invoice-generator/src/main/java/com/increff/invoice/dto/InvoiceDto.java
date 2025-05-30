package com.increff.invoice.dto;

import com.increff.invoice.exception.ApiException;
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
import java.util.Arrays;

@Component
public class InvoiceDto {
    private static final Logger logger = LoggerFactory.getLogger(InvoiceDto.class);

    @Autowired
    private InvoiceService invoiceGenerator;
    
    public ResponseEntity<?> generateInvoice(Long orderId) {
        logger.info("Received request to generate invoice for order ID: {}", orderId);
        
        try {
            byte[] pdfBytes = invoiceGenerator.generateInvoice(orderId);
            logger.info("Successfully generated PDF for order ID: {}", orderId);
            return createInvoiceResponse(pdfBytes, orderId);
        } catch (IOException e) {
            throw new ApiException("Failed to generate invoice: " + e.getMessage(), e);
        } catch (RestClientException e) {
            throw new ApiException("Failed to connect to backend server. Please ensure the backend server is running.", e);
        } catch (Exception e) {
            throw new ApiException("An unexpected error occurred: " + e.getMessage(), e);
        }
    }

    private ResponseEntity<?> createInvoiceResponse(byte[] pdfBytes, Long orderId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "invoice_" + orderId + ".pdf");
        headers.setAccessControlExposeHeaders(Arrays.asList("Content-Disposition"));
        return ResponseEntity.ok().headers(headers).body(pdfBytes);
    }
} 