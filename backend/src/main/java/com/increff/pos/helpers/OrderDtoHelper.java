package com.increff.pos.helpers;

import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.model.data.OrderItemListData;
import com.increff.pos.model.data.OrderListData;
import com.increff.pos.model.form.OrderItemForm;
import com.increff.pos.pojo.OrderItemPojo;
import com.increff.pos.pojo.OrderPojo;
import com.increff.pos.pojo.ProductPojo;
import com.increff.pos.model.data.OrderListData.OrderData;

import java.sql.Timestamp;
import java.util.List;
import java.util.Objects;

public class OrderDtoHelper {

    public static OrderPojo createNewOrder(String clientName, String phoneNumber) throws ApiException {
        OrderPojo order = new OrderPojo();
        order.setClientName(clientName.trim());
        order.setPhoneNumber(phoneNumber.trim());
        return order;
    }
    public static OrderItemPojo getOrderItemPojo(Integer orderId, ProductPojo product, OrderItemForm orderItemForm) {
        OrderItemPojo orderItem = new OrderItemPojo();
        orderItem.setOrderId(orderId);
        orderItem.setProductId(product.getProductId());
        orderItem.setQuantity(orderItemForm.getQuantity());
        orderItem.setSellingPrice(product.getMrp());
        return orderItem;
    }

    public static OrderListData.OrderData mappingOrderData(OrderPojo pojo, List<OrderItemListData.OrderItemData> itemDataList) {
        OrderListData.OrderData data = new OrderListData.OrderData();
        data.setOrderId(pojo.getOrderId());
        data.setOrderTime(pojo.getOrderTime().toString());
        data.setOrderItems(itemDataList);
        data.setName(pojo.getClientName());
        data.setPhoneNumber(pojo.getPhoneNumber());
        double total = 0.0;
        if (!Objects.isNull(itemDataList)) {
            for (OrderItemListData.OrderItemData item : itemDataList) {
                if (item != null) {
                    total += item.getTotalPrice();
                }
            }
        }
        data.setTotalPrice(total);
        return data;
    }

    public static OrderItemListData.OrderItemData mapping(OrderItemPojo pojo) {
        OrderItemListData.OrderItemData data = new OrderItemListData.OrderItemData();
        data.setItemId(pojo.getItemId());
        data.setQuantity(pojo.getQuantity());
        data.setSellingPrice(pojo.getSellingPrice());
        double totalPrice = pojo.getQuantity() * pojo.getSellingPrice();
        data.setTotalPrice(totalPrice);
        return data;
    }
}

