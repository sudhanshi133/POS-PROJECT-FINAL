package com.increff.pos.flow;

import com.increff.pos.api.OrderItemApi;
import com.increff.pos.api.ProductApi;
import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.model.data.OrderItemListData;
import com.increff.pos.pojo.OrderItemPojo;
import com.increff.pos.pojo.ProductPojo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.increff.pos.helpers.OrderDtoHelper.mapping;

@Service
@Transactional
public class OrderItemFlow {
    private static final Logger logger = LoggerFactory.getLogger(OrderItemFlow.class);

    @Autowired
    private OrderItemApi orderItemApi;
    @Autowired
    private ProductApi productApi;

    public OrderItemListData.OrderItemData convertToOrderItemData(OrderItemPojo pojo) throws ApiException {
        if (Objects.isNull(pojo)) {
            throw new ApiException("Order item pojo cannot be null");
        }
        OrderItemListData.OrderItemData data = mapping(pojo);
        ProductPojo product = productApi.getById(pojo.getProductId());
        if (Objects.isNull(product)) {
            throw new ApiException("Product not found for product ID: " + pojo.getProductId());
        }
        data.setProductName(product.getProductName());
        data.setBarcode(product.getBarcode());
        return data;
    }

    public List<OrderItemListData.OrderItemData> getAllItemsByOrderId(Integer orderId) throws ApiException {
        if (Objects.isNull(orderId)) {
            throw new ApiException("Order ID cannot be null");
        }
        try {
            List<OrderItemPojo> items = orderItemApi.getAllOrderItemsByOrderId(orderId);
            List<OrderItemListData.OrderItemData> result = new ArrayList<>();
            for (OrderItemPojo item : items) {
                    result.add(convertToOrderItemData(item));
            }
            return result;
        } catch (Exception e) {
            throw new ApiException("Error fetching order items: " + e.getMessage());
        }
    }
}
