package com.increff.pos.api;

import com.increff.pos.dao.AbstractDao;
import com.increff.pos.dao.DailyReportDao;
import com.increff.pos.pojo.DailyReportPojo;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@Transactional
public class DailyReportApi extends AbstractApi<DailyReportPojo>{
    private static final ZoneId INDIA_ZONE = ZoneId.of("Asia/Kolkata");
    @Override
    protected AbstractDao<DailyReportPojo> getDao() {
        return dailyReportDao;
    }
    @Autowired
    private DailyReportDao dailyReportDao;

    // Add a new daily report
    public void add(DailyReportPojo p) {
            dailyReportDao.insert(p);
    }

    // Update an existing daily report
    public void update(DailyReportPojo dailyReportPojo){
        DailyReportPojo report = getById(dailyReportPojo.getId());
        report.setOrderCount(dailyReportPojo.getOrderCount());
        report.setTotalItems(dailyReportPojo.getTotalItems());
        report.setRevenue(dailyReportPojo.getRevenue());
    }

    // Get daily report for a specific date
    public DailyReportPojo getByDate(ZonedDateTime date) {
        ZonedDateTime startOfDay = date.toLocalDate().atStartOfDay(INDIA_ZONE);
        ZonedDateTime endOfDay = date.toLocalDate().atTime(23, 59, 59).atZone(INDIA_ZONE);
        return dailyReportDao.selectByDate(startOfDay, endOfDay);
    }

    // Get all daily reports
    public List<DailyReportPojo> getAll() {
        return dailyReportDao.selectAllOrderedByDate();
    }

    // Get reports between dates
    public List<DailyReportPojo> getReportsBetweenDates(ZonedDateTime startDate, ZonedDateTime endDate) {
        ZonedDateTime startOfDay = startDate.toLocalDate().atStartOfDay(INDIA_ZONE);
        ZonedDateTime endOfDay = endDate.toLocalDate().atTime(23, 59, 59).atZone(INDIA_ZONE);
        return dailyReportDao.selectReportsBetweenDates(startOfDay, endOfDay);
    }
}
