package com.increff.pos.api;

import com.increff.pos.dao.RevenueDao;
import com.increff.pos.model.data.RevenueListData;
import com.increff.pos.model.data.DailyRevenueData;
import com.increff.pos.model.form.SalesReportFilterForm;
import com.increff.pos.helpers.exception.ApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

@Service
public class RevenueApi {
    private static final Logger logger = LoggerFactory.getLogger(RevenueApi.class);

    @Autowired
    private RevenueDao revenueDao;

    private static final ZoneId INDIA_ZONE = ZoneId.of("Asia/Kolkata");

    public List<RevenueListData.RevenueData> getMonthlyProductRevenue() {
        return revenueDao.getMonthlyProductRevenue();
    }

    public List<DailyRevenueData> getDailyRevenue(LocalDate startDate, LocalDate endDate) {
        ZonedDateTime startZdt = startDate.atStartOfDay(INDIA_ZONE);
        ZonedDateTime endZdt = endDate.atTime(23, 59, 59, 999_999_999).atZone(INDIA_ZONE);
        return revenueDao.getDailyRevenue(startZdt, endZdt);
    }

    public List<RevenueListData.RevenueData> getFilteredSalesReport(SalesReportFilterForm form) {
        return revenueDao.getFilteredSalesReport(form);
    }
}

