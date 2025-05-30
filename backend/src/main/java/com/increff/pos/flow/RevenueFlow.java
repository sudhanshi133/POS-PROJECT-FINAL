package com.increff.pos.flow;

import com.increff.pos.controller.RevenueController;
import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.model.data.RevenueListData;
import com.increff.pos.model.form.SalesReportFilterForm;
import java.util.List;
import com.increff.pos.api.RevenueApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;

import static com.increff.pos.helpers.util.ValidationUtil.validate;

@Service
@Transactional
public class RevenueFlow {

    @Autowired
    private RevenueApi revenueApi;

    public RevenueListData getRevenueListData(SalesReportFilterForm form) throws ApiException {
        validate(form);
        List<RevenueListData.RevenueData> revenueList = revenueApi.getFilteredSalesReport(form);
        RevenueListData result = new RevenueListData();
        result.setList(revenueList);
        return result;
    }

    public RevenueListData getRevenueListData() throws ApiException {
        List<RevenueListData.RevenueData> revenueList = revenueApi.getMonthlyProductRevenue();
        RevenueListData result = new RevenueListData();
        result.setList(revenueList);
        return result;
    }
}
