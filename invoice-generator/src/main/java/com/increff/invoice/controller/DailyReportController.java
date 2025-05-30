package com.increff.invoice.controller;

import com.increff.invoice.dto.DailyReportDto;
import com.increff.invoice.model.DailyReportRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pos/api/order/invoice")
public class DailyReportController {

    @Autowired
    private DailyReportDto dailyReportDto;

    @RequestMapping(value = "/daily-report", 
                method = RequestMethod.POST,
                produces = {MediaType.APPLICATION_PDF_VALUE, MediaType.APPLICATION_JSON_VALUE},
                consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<?> generateDailyReport(
            @RequestBody DailyReportRequest request,
            @RequestHeader(value = "Accept", defaultValue = MediaType.APPLICATION_PDF_VALUE) String accept) {
        return dailyReportDto.generateDailyReport(request, accept);
    }
} 