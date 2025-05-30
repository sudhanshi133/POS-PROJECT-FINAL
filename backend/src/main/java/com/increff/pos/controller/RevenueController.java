package com.increff.pos.controller;

import com.increff.pos.dto.RevenueDto;
import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.model.data.RevenueListData;
import com.increff.pos.model.form.SalesReportFilterForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import javax.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/revenue")
public class RevenueController {

    @Autowired
    private RevenueDto revenueDto;

    @RequestMapping(path="/sales-report", method = RequestMethod.GET)
    public RevenueListData getMonthlyProductRevenue() throws ApiException {
        return revenueDto.getMonthlyProductRevenue();
    }

    @RequestMapping(path = "/filtered-sales-report", method = RequestMethod.POST)
    public RevenueListData getFilteredSalesReport(@Valid @RequestBody SalesReportFilterForm form) throws ApiException {
        return revenueDto.getFilteredSalesReport(form);
    }
}