package com.increff.invoice.dto;

import com.increff.invoice.service.PdfService;
import com.increff.invoice.exception.ApiException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class DailyReportDto {

    private static final Logger logger = LoggerFactory.getLogger(DailyReportDto.class);
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Autowired
    private PdfService pdfService;

    public byte[] generateDailyReportPdf(String startDate, String endDate) throws ApiException {
        logger.info("Generating daily report PDF for period: {} to {}", startDate, endDate);
        
        LocalDateTime start = LocalDateTime.parse(startDate + "T00:00:00");
        LocalDateTime end = LocalDateTime.parse(endDate + "T23:59:59");
        
        return pdfService.generateDailyReportPdf(start, end, null);
    }
}