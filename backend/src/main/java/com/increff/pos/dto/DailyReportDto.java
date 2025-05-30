package com.increff.pos.dto;

import com.increff.pos.api.DailyReportApi;
import com.increff.pos.flow.DailyReportFlow;
import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.model.data.DailyReportListData;
import com.increff.pos.model.form.DailyReportForm;
import com.increff.pos.pojo.DailyReportPojo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class DailyReportDto {

    @Autowired
    private DailyReportFlow dailyReportFlow;

    public DailyReportListData getAllDailyReports() throws ApiException {
        return dailyReportFlow.getDailyReportListData();
    }

    public DailyReportListData getDailyReportsBetweenDates(DailyReportForm form) throws ApiException {
        return dailyReportFlow.getDailyReportListData(form);
    }
}