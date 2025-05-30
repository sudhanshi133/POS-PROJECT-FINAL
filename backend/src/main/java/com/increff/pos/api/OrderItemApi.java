package com.increff.pos.api;

import com.increff.pos.dao.AbstractDao;
import com.increff.pos.dao.OrderItemDao;
import com.increff.pos.pojo.OrderItemPojo;
import com.increff.pos.helpers.exception.ApiException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class OrderItemApi extends AbstractApi<OrderItemPojo> {

    @Autowired
    private OrderItemDao orderItemDao;

    @Override
    protected AbstractDao<OrderItemPojo> getDao() {
        return orderItemDao;
    }

    public void createOrderItem(OrderItemPojo orderItemPojo) {
            orderItemDao.insert(orderItemPojo);
    }


    public List<OrderItemPojo> getAllOrderItemsByOrderId(Integer orderId) {
        return orderItemDao.selectByOrderId(orderId);
    }
}
