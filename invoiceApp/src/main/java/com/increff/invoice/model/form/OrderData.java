package com.increff.invoice.model.form;

import java.util.List;

import com.increff.invoice.model.form.OrderItemData;
import com.increff.invoice.model.enums.OrderStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderData {
    private Integer orderId;
    private String orderTime;
    private List<OrderItemData> orderItems;
    private Double totalPrice;
    private String name;
    private String phoneNumber;
}