package com.increff.pos.dao;

import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.pojo.OrderItemPojo;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import javax.transaction.Transactional;
import javax.persistence.TypedQuery;

@Repository
@Transactional
public class OrderItemDao extends AbstractDao<OrderItemPojo> {

    public OrderItemDao() throws ApiException {
        super(OrderItemPojo.class);
    }

    public void insert(OrderItemPojo orderItemPojo) {
        em.persist(orderItemPojo);
    }

    public OrderItemPojo select(Integer itemId) {
        return em.find(OrderItemPojo.class, itemId);
    }

    public List<OrderItemPojo> selectAll() {
        TypedQuery<OrderItemPojo> query = em.createQuery("SELECT p FROM OrderItemPojo p", OrderItemPojo.class);
        return query.getResultList();
    }

    public List<OrderItemPojo> selectByOrderId(Integer orderId) {
        CriteriaBuilder cb = em().getCriteriaBuilder();
        CriteriaQuery<OrderItemPojo> cq = cb.createQuery(OrderItemPojo.class);
        Root<OrderItemPojo> root = cq.from(OrderItemPojo.class);
        Predicate condition = cb.equal(root.get("orderId"), orderId);
        cq.select(root).where(condition);
        TypedQuery<OrderItemPojo> query = em().createQuery(cq);
        return query.getResultList();
    }

}
