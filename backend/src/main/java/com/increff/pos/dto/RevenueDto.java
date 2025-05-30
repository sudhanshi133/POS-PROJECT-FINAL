package com.increff.pos.dto;

import com.increff.pos.flow.RevenueFlow;
import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.model.data.RevenueListData;
import com.increff.pos.model.form.SalesReportFilterForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class RevenueDto {

    @Autowired
    private RevenueFlow revenueFlow;

    public RevenueListData getMonthlyProductRevenue() throws ApiException {
        return revenueFlow.getRevenueListData();
    }

    public RevenueListData getFilteredSalesReport(SalesReportFilterForm form) throws ApiException {
        return revenueFlow.getRevenueListData(form);
    }
}