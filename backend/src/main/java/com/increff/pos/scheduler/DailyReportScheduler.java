package com.increff.pos.scheduler;

import com.increff.pos.api.DailyReportApi;
import com.increff.pos.api.OrderApi;
import com.increff.pos.api.RevenueApi;
import com.increff.pos.model.data.DailyRevenueData;
import com.increff.pos.pojo.DailyReportPojo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Objects;

import static com.increff.pos.helpers.dailyReportHelper.toPojo;
import static com.increff.pos.helpers.dailyReportHelper.updatePojo;

@Component
public class DailyReportScheduler {

    private static final Logger logger = LoggerFactory.getLogger(DailyReportScheduler.class);

    @Autowired
    private RevenueApi revenueApi;
    @Autowired
    private DailyReportApi dailyReportApi;
    @Autowired
    private OrderApi orderApi;

    @PostConstruct
    public void init() {
        try {
            logger.info("Initializing daily report scheduler");
            if (orderApi.getTotalOrders() > 0) {
                for (int i = 0; i < 7; i++) {
                    generateReport(ZonedDateTime.now().minusDays(i));
                }
            }
        } catch (Exception e) {
            logger.error("Scheduler init error: ", e);
        }
    }

    @Scheduled(cron = "0 */15 * * * ?")
    public void updateTodayReport() {
        try {
            logger.info("Updating today's report");
            generateReport(ZonedDateTime.now());
        } catch (Exception e) {
            logger.error("Error updating today's report: ", e);
        }
    }

    @Scheduled(cron = "0 0 1 * * ?")
    public void generateDailyReport() {
        try {
            logger.info("Generating yesterday's report");
            generateReport(ZonedDateTime.now().minusDays(1));
        } catch (Exception e) {
            logger.error("Error generating daily report: ", e);
        }
    }

    private void generateReport(ZonedDateTime dateTime) {
        try {
            LocalDate date = dateTime.toLocalDate();
            List<DailyRevenueData> dataList = revenueApi.getDailyRevenue(date, date);
            if (dataList.isEmpty()) {
                logger.info("No revenue data for {}", date);
                return;
            }
            DailyRevenueData data = dataList.get(0);
            DailyReportPojo report = dailyReportApi.getByDate(dateTime);
            if (Objects.isNull(report)) {
                dailyReportApi.add(toPojo(dateTime, data));
                logger.info("Created report for {}", date);
            } else {
                updatePojo(report, data);
                dailyReportApi.update(report);
                logger.info("Updated report for {}", date);
            }
        } catch (Exception e) {
            logger.error("Error generating report for {}: ", dateTime, e);
        }
    }

    // For testing
    public void triggerReportGeneration() {
        generateReport(ZonedDateTime.now());
    }
}
