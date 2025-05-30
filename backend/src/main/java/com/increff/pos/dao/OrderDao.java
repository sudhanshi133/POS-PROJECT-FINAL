package com.increff.pos.dao;

import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.pojo.OrderPojo;
import org.springframework.stereotype.Repository;
import javax.transaction.Transactional;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import javax.persistence.TypedQuery;
import java.util.List;

@Repository
@Transactional
public class OrderDao extends AbstractDao<OrderPojo>{
    public OrderDao() throws ApiException {
        super(OrderPojo.class);
    }

    public List<OrderPojo> selectAllPaginated(int page, int size) throws ApiException {
        return paginated(page, size);
    }

    public Long getOrderCount() {
        CriteriaBuilder cb = em().getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<OrderPojo> root = cq.from(OrderPojo.class);
        cq.select(cb.count(root));
        TypedQuery<Long> query = em().createQuery(cq);
        return query.getSingleResult();
    }
}
