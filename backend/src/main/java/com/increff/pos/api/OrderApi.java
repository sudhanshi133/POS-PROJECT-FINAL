package com.increff.pos.api;

import com.increff.pos.dao.AbstractDao;
import com.increff.pos.dao.OrderDao;
import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.pojo.OrderPojo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class OrderApi extends AbstractApi<OrderPojo> {

    @Autowired
    private OrderDao orderDao;

    @Override
    protected AbstractDao<OrderPojo> getDao() {
        return orderDao;
    }

    public void createOrder(OrderPojo orderPojo) {
            orderDao.insert(orderPojo);
    }


    public OrderPojo getOrderById(Integer orderId) {
        return orderDao.select(orderId);
    }


    public List<OrderPojo> getAllOrders() {
            return orderDao.selectAll();
    }

    public List<OrderPojo> getAllOrdersPaginated(int page, int size) throws ApiException {
            return orderDao.selectAllPaginated(page, size);
    }

    public long getTotalOrders() {
        return orderDao.getOrderCount();
    }
}
