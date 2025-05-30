package com.increff.pos.dao;

import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.pojo.DailyReportPojo;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.TypedQuery;
import javax.persistence.criteria.*;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

@Repository
@Transactional
public class DailyReportDao extends AbstractDao<DailyReportPojo> {
    public DailyReportDao() throws ApiException {
        super(DailyReportPojo.class);
    }

    public DailyReportPojo selectByDate(ZonedDateTime startOfDay, ZonedDateTime endOfDay) {
        CriteriaBuilder cb = getCriteriaBuilder();
        CriteriaQuery<DailyReportPojo> cq = cb.createQuery(DailyReportPojo.class);
        Root<DailyReportPojo> root = cq.from(DailyReportPojo.class);
        Predicate betweenDates = cb.between(root.get("date"), startOfDay, endOfDay);
        cq.select(root).where(betweenDates);
        TypedQuery<DailyReportPojo> query = em.createQuery(cq);
        return getSingle(query);
    }

    public List<DailyReportPojo> selectAllOrderedByDate() {
        CriteriaBuilder cb = getCriteriaBuilder();
        CriteriaQuery<DailyReportPojo> cq = cb.createQuery(DailyReportPojo.class);
        Root<DailyReportPojo> root = cq.from(DailyReportPojo.class);
        cq.select(root).orderBy(cb.desc(root.get("date")));
        return em.createQuery(cq).getResultList();
    }

    public List<DailyReportPojo> selectReportsBetweenDates(ZonedDateTime startOfDay, ZonedDateTime endOfDay) {
        CriteriaBuilder cb = getCriteriaBuilder();
        CriteriaQuery<DailyReportPojo> cq = cb.createQuery(DailyReportPojo.class);
        Root<DailyReportPojo> root = cq.from(DailyReportPojo.class);
        Predicate betweenDates = cb.between(root.get("date"), startOfDay, endOfDay);
        cq.select(root).where(betweenDates).orderBy(cb.desc(root.get("date")));
        return em.createQuery(cq).getResultList();
    }
}
