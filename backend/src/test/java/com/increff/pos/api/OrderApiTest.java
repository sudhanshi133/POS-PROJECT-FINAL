package com.increff.pos.api;

import com.increff.pos.AbstractTest;
import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.pojo.OrderItemPojo;
import com.increff.pos.pojo.OrderPojo;
import com.increff.pos.pojo.ProductPojo;
import com.increff.pos.pojo.InventoryPojo;
import org.junit.Before;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.sql.Timestamp;

public class OrderApiTest extends AbstractTest {

    @Autowired
    private OrderApi orderApi;
    @Autowired
    private ProductApi productApi;
    @Autowired
    private InventoryApi inventoryApi;
    @Autowired
    private OrderItemApi orderItemApi;
    @PersistenceContext
    private EntityManager em;

    @Before
    public void setup() throws ApiException {
        em.createQuery("DELETE FROM OrderItemPojo").executeUpdate();
        em.createQuery("DELETE FROM OrderPojo").executeUpdate();
        em.createQuery("DELETE FROM InventoryPojo").executeUpdate();
        em.createQuery("DELETE FROM ProductPojo").executeUpdate();
        em.flush();
    }

    private ProductPojo createProductPojo(String name, double mrp, int clientId, String url) {
        ProductPojo product = new ProductPojo();
        product.setBarcode("123");
        product.setProductName(name);
        product.setMrp(mrp);
        product.setClientId(clientId);
        product.setUrl(url);
        return product;
    }

    private InventoryPojo createInventoryPojo(int productId, int quantity) {
        InventoryPojo inventory = new InventoryPojo();
        inventory.setProductId(productId);
        inventory.setQuantity(quantity);
        return inventory;
    }

    private OrderPojo createOrderPojo(String clientName, String phoneNumber) {
        OrderPojo order = new OrderPojo();
        order.setClientName(clientName);
        order.setPhoneNumber(phoneNumber);
        return order;
    }

    private OrderItemPojo createOrderItemPojo(int orderId, int productId, int quantity, double sellingPrice) {
        OrderItemPojo item = new OrderItemPojo();
        item.setOrderId(orderId);
        item.setProductId(productId);
        item.setQuantity(quantity);
        item.setSellingPrice(sellingPrice);
        return item;
    }

    @Test(expected = ApiException.class)
    public void testCreateOrderNullOrder() throws ApiException {
        orderApi.createOrder(null);
    }

    @Test(expected = ApiException.class)
    public void testGetAllOrdersPaginatedNegativePage() throws ApiException {
        orderApi.getAllOrdersPaginated(-1, 10);
    }

    @Test(expected = ApiException.class)
    public void testGetAllOrdersPaginatedZeroSize() throws ApiException {
        orderApi.getAllOrdersPaginated(0, 0);
    }
}
