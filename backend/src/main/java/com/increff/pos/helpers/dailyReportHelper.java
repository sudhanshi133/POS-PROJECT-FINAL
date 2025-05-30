package com.increff.pos.helpers;

import com.increff.pos.model.data.DailyRevenueData;
import com.increff.pos.pojo.DailyReportPojo;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class dailyReportHelper {

    public static DailyReportPojo toPojo(ZonedDateTime date, DailyRevenueData data) {
        DailyReportPojo pojo = new DailyReportPojo();
        pojo.setDate(date);
        pojo.setOrderCount(data.getOrderCount());
        pojo.setTotalItems(data.getTotalItems());
        pojo.setRevenue(data.getRevenue());
        return pojo;
    }

    public static void updatePojo(DailyReportPojo report, DailyRevenueData data) {
        report.setOrderCount(data.getOrderCount());
        report.setTotalItems(data.getTotalItems());
        report.setRevenue(data.getRevenue());
    }

}
