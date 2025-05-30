package com.increff.pos.dao;

import com.increff.pos.model.data.DailyRevenueData;
import com.increff.pos.model.data.RevenueListData;
import com.increff.pos.model.form.SalesReportFilterForm;
import com.increff.pos.pojo.ClientPojo;
import com.increff.pos.pojo.OrderItemPojo;
import com.increff.pos.pojo.OrderPojo;
import com.increff.pos.pojo.ProductPojo;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.criteria.*;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Repository
@Transactional
public class RevenueDao {
    @PersistenceContext
    private EntityManager entityManager;

    private static final ZoneId INDIA_ZONE = ZoneId.of("Asia/Kolkata");

    // Convert ZonedDateTime to java.util.Date
    private Date toDate(ZonedDateTime zonedDateTime) {
        return Date.from(zonedDateTime.toInstant());
    }

    public List<RevenueListData.RevenueData> getMonthlyProductRevenue() {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<RevenueListData.RevenueData> query = cb.createQuery(RevenueListData.RevenueData.class);
        Root<OrderPojo> order = query.from(OrderPojo.class);
        Root<OrderItemPojo> orderItem = query.from(OrderItemPojo.class);
        Root<ProductPojo> product = query.from(ProductPojo.class);
        Root<ClientPojo> client = query.from(ClientPojo.class);
        Predicate join1 = cb.equal(orderItem.get("orderId"), order.get("orderId"));
        Predicate join2 = cb.equal(orderItem.get("productId"), product.get("productId"));
        Predicate join3 = cb.equal(product.get("clientId"), client.get("clientId"));
        ZonedDateTime now = ZonedDateTime.now(INDIA_ZONE);
        ZonedDateTime startOfMonth = now.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
        ZonedDateTime endOfMonth = now.withDayOfMonth(now.toLocalDate().lengthOfMonth())
                .withHour(23).withMinute(59).withSecond(59).withNano(999_999_999);
        Predicate dateStart = cb.greaterThanOrEqualTo(order.get("orderTime"), toDate(startOfMonth));
        Predicate dateEnd = cb.lessThanOrEqualTo(order.get("orderTime"), toDate(endOfMonth));
        List<Predicate> predicates = new ArrayList<>();
        predicates.add(join1);
        predicates.add(join2);
        predicates.add(join3);
        predicates.add(dateStart);
        predicates.add(dateEnd);
        Expression<Long> totalQty = cb.sum(orderItem.get("quantity"));
        Expression<Double> totalRevenue = cb.sum(cb.prod(orderItem.get("quantity"), orderItem.get("sellingPrice")));

        query.select(cb.construct(
                        RevenueListData.RevenueData.class,
                        client.get("clientName").as(String.class),
                        product.get("productName").as(String.class),
                        product.get("barcode").as(String.class),
                        cb.toLong(totalQty),
                        cb.toDouble(totalRevenue)
                ))
                .where(cb.and(predicates.toArray(new Predicate[0])))
                .groupBy(client.get("clientName"), product.get("productName"), product.get("barcode"))
                .orderBy(cb.desc(totalRevenue));

        return entityManager.createQuery(query).getResultList();
    }

    public List<RevenueListData.RevenueData> getFilteredSalesReport(SalesReportFilterForm form) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<RevenueListData.RevenueData> query = cb.createQuery(RevenueListData.RevenueData.class);
        Root<OrderPojo> order = query.from(OrderPojo.class);
        Root<OrderItemPojo> orderItem = query.from(OrderItemPojo.class);
        Root<ProductPojo> product = query.from(ProductPojo.class);
        Root<ClientPojo> client = query.from(ClientPojo.class);

        Predicate join1 = cb.equal(orderItem.get("orderId"), order.get("orderId"));
        Predicate join2 = cb.equal(orderItem.get("productId"), product.get("productId"));
        Predicate join3 = cb.equal(product.get("clientId"), client.get("clientId"));

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(join1);
        predicates.add(join2);
        predicates.add(join3);
        ZonedDateTime startZdt = form.getStartDate()
                .withHour(0).withMinute(0).withSecond(0).withNano(0);
        ZonedDateTime endZdt = form.getEndDate()
                .withHour(23).withMinute(59).withSecond(59).withNano(999_999_999);

        predicates.add(cb.greaterThanOrEqualTo(order.get("orderTime"), toDate(startZdt)));
        predicates.add(cb.lessThanOrEqualTo(order.get("orderTime"), toDate(endZdt)));
        if (!Objects.isNull(form.getClientName()) && !form.getClientName().isEmpty()) {
            predicates.add(cb.equal(client.get("clientName"), form.getClientName()));
        }
        Expression<Long> totalQty = cb.sum(orderItem.get("quantity"));
        Expression<Double> totalRevenue = cb.sum(cb.prod(orderItem.get("quantity"), orderItem.get("sellingPrice")));
        query.select(cb.construct(
                        RevenueListData.RevenueData.class,
                        client.get("clientName").as(String.class),
                        product.get("productName").as(String.class),
                        product.get("barcode").as(String.class),
                        cb.toLong(totalQty),
                        cb.toDouble(totalRevenue)
                ))
                .where(cb.and(predicates.toArray(new Predicate[0])))
                .groupBy(client.get("clientName"), product.get("productName"), product.get("barcode"))
                .orderBy(cb.desc(totalRevenue));

        return entityManager.createQuery(query).getResultList();
    }

    public List<DailyRevenueData> getDailyRevenue(ZonedDateTime startDate, ZonedDateTime endDate) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<DailyRevenueData> query = cb.createQuery(DailyRevenueData.class);
        Root<OrderPojo> order = query.from(OrderPojo.class);
        Root<OrderItemPojo> orderItem = query.from(OrderItemPojo.class);
        Predicate join = cb.equal(orderItem.get("orderId"), order.get("orderId"));
        ZonedDateTime startDateTime = startDate.withHour(0).withMinute(0).withSecond(0).withNano(0);
        ZonedDateTime endDateTime = endDate.withHour(23).withMinute(59).withSecond(59).withNano(999_999_999);
        Predicate dateStart = cb.greaterThanOrEqualTo(order.get("orderTime"), toDate(startDateTime));
        Predicate dateEnd = cb.lessThanOrEqualTo(order.get("orderTime"), toDate(endDateTime));
        Expression<Date> dateExpr = cb.function("DATE", Date.class,
                cb.function("CONVERT_TZ", Date.class,
                        order.get("orderTime"),
                        cb.literal("UTC"),
                        cb.literal(INDIA_ZONE.getId())
                )
        );
        Expression<Long> orderCount = cb.countDistinct(order.get("orderId"));
        Expression<Long> totalItems = cb.sum(orderItem.get("quantity"));
        Expression<Double> revenue = cb.sum(cb.prod(orderItem.get("quantity"), orderItem.get("sellingPrice")));
        query.select(cb.construct(DailyRevenueData.class, dateExpr, orderCount, totalItems, revenue))
                .where(cb.and(join, dateStart, dateEnd))
                .groupBy(dateExpr)
                .orderBy(cb.asc(dateExpr));
        return entityManager.createQuery(query).getResultList();
    }
}
