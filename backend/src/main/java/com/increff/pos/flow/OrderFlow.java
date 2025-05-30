package com.increff.pos.flow;

import com.increff.pos.api.OrderApi;
import com.increff.pos.api.OrderItemApi;
import com.increff.pos.api.ProductApi;
import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.model.data.OrderItemListData;
import com.increff.pos.model.data.OrderListData;
import com.increff.pos.model.form.OrderForm;
import com.increff.pos.model.form.OrderItemForm;
import com.increff.pos.pojo.InventoryPojo;
import com.increff.pos.pojo.OrderItemPojo;
import com.increff.pos.pojo.OrderPojo;
import com.increff.pos.pojo.ProductPojo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.increff.pos.helpers.OrderDtoHelper.*;

@Service
@Transactional
public class OrderFlow {

    @Autowired
    private OrderApi orderApi;
    @Autowired
    private InventoryFlow inventoryFlow;
    @Autowired
    private OrderItemFlow orderItemflow;
    @Autowired
    private ProductApi productApi;
    @Autowired
    private OrderItemApi orderItemApi;


    public OrderListData fetchingOrders(int page, int size) throws ApiException {
        return getOrderListData(page, size);
    }

    public OrderListData.OrderData getOrderData(Integer orderId) throws ApiException {
        try {
            OrderPojo pojo = orderApi.getOrderById(orderId);
            return mappingData(pojo);
        } catch (Exception e) {
            throw new ApiException("Error fetching order: " + e.getMessage());
        }
    }

    public void createOrder(OrderForm form) throws ApiException {
        OrderPojo orderPojo = createNewOrder(form.getClientName(),form.getClientPhone());
        orderApi.createOrder(orderPojo);
        List<OrderItemForm> items = form.getItems();
        for (OrderItemForm orderItemForm : items) {
            InventoryPojo inv = inventoryFlow.getInventoryByBarcode(orderItemForm.getBarcode());
            if(inv.getQuantity() >= orderItemForm.getQuantity()){
                inv.setQuantity(inv.getQuantity() - orderItemForm.getQuantity());
                insertingItem(orderItemForm, orderPojo.getOrderId());
            } else {
                throw new ApiException("Quantity Not Available");
            }
        }
    }

    private OrderListData.OrderData mappingData(OrderPojo pojo) throws ApiException {
        List<OrderItemListData.OrderItemData> itemDataList = orderItemflow.getAllItemsByOrderId(pojo.getOrderId());
        return mappingOrderData(pojo, itemDataList);
    }

    private OrderListData getOrderListData(int page, int size) throws ApiException {
        List<OrderPojo> orders = orderApi.getAllOrdersPaginated(page, size);
        List<OrderListData.OrderData> orderDataList = new ArrayList<>();
        for (OrderPojo pojo : orders) {
            OrderPojo order = orderApi.getOrderById(pojo.getOrderId());
            OrderListData.OrderData data = mappingData(order);
            orderDataList.add(data);
        }
        OrderListData listData = new OrderListData();
        listData.setOrders(orderDataList);
        return listData;
    }

    private void insertingItem(OrderItemForm orderItemForm, Integer orderId) throws ApiException {
        ProductPojo product = productApi.getByBarcode(orderItemForm.getBarcode());
        OrderItemPojo orderItem = getOrderItemPojo(orderId, product, orderItemForm);
        orderItemApi.createOrderItem(orderItem);
    }
}