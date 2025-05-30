package com.increff.invoice.model.form;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DailyReportRequest {
    private DailyReportFilter filter;

    @Getter
    @Setter
    public static class DailyReportFilter {
        private String startDate;
        private String endDate;
    }
} 