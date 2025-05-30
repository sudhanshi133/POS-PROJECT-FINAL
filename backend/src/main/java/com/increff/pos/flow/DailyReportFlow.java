package com.increff.pos.flow;


import com.increff.pos.api.DailyReportApi;
import com.increff.pos.flow.DailyReportFlow;
import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.model.data.DailyReportListData;
import com.increff.pos.model.form.DailyReportForm;
import com.increff.pos.pojo.DailyReportPojo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;
import static com.increff.pos.helpers.util.ValidationUtil.validate;

@Service
public class DailyReportFlow {

    @Autowired
    private DailyReportApi dailyReportApi;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final ZoneId INDIA_ZONE = ZoneId.of("Asia/Kolkata");

    public DailyReportListData getDailyReportListData() throws ApiException {
            List<DailyReportPojo> pojos = dailyReportApi.getAll();
            List<DailyReportListData.DailyReportData> reports = convertToDataList(pojos);
            DailyReportListData data = new DailyReportListData();
            data.setList(reports);
            return data;
    }

    public DailyReportListData getDailyReportListData(DailyReportForm form) throws ApiException {
            validate(form);
            ZonedDateTime startDate = form.getStartDate().atStartOfDay(INDIA_ZONE);
            ZonedDateTime endDate = form.getEndDate().atTime(23, 59, 59).atZone(INDIA_ZONE);
            List<DailyReportPojo> pojos = dailyReportApi.getReportsBetweenDates(startDate, endDate);
            List<DailyReportListData.DailyReportData> filteredReports = convertToDataList(pojos);
            DailyReportListData data = new DailyReportListData();
            data.setList(filteredReports);
            return data;
    }

    public List<DailyReportListData.DailyReportData> convertToDataList(List<DailyReportPojo> pojos) {
        return pojos.stream()
                .map(this::convertToData)
                .collect(Collectors.toList());
    }

    public DailyReportListData.DailyReportData convertToData(DailyReportPojo pojo) {
        DailyReportListData.DailyReportData data = new DailyReportListData.DailyReportData();
        data.setDate(pojo.getDate().format(DATE_FORMATTER));
        data.setOrderCount(pojo.getOrderCount());
        data.setTotalItems(pojo.getTotalItems());
        data.setRevenue(pojo.getRevenue());
        return data;
    }
}
