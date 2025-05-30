package com.increff.pos.dao;

import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.pojo.ProductPojo;
import org.springframework.stereotype.Repository;

import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import javax.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;

@Transactional
@Repository
public class ProductDao extends AbstractDao<ProductPojo> {
    public ProductDao() throws ApiException {
        super(ProductPojo.class);
    }

    public List<ProductPojo> searchProducts(String barcode, String productName, int page, int size) {
        return paginated(page, size, barcode, productName, "productId");
    }

    public List<ProductPojo> getAllProducts(int page, int size) {
        return paginated(page, size);
    }

    private List<ProductPojo> paginated(int page, int size, String barcode, String productName, String orderBy) {
        CriteriaBuilder cb = getCriteriaBuilder();
        CriteriaQuery<ProductPojo> cq = cb.createQuery(ProductPojo.class);
        Root<ProductPojo> root = cq.from(ProductPojo.class);
        List<Predicate> predicates = new ArrayList<>();
        if (barcode != null) {
            predicates.add(cb.like(cb.lower(root.get("barcode")), "%" + barcode.toLowerCase() + "%"));
        }
        if (productName != null) {
            predicates.add(cb.like(cb.lower(root.get("productName")), "%" + productName.toLowerCase() + "%"));
        }
        cq.where(predicates.toArray(new Predicate[0]));
        cq.orderBy(cb.asc(root.get(orderBy)));
        TypedQuery<ProductPojo> query = em.createQuery(cq);
        query.setFirstResult(page * size);
        query.setMaxResults(size);
        return query.getResultList();
    }
}
