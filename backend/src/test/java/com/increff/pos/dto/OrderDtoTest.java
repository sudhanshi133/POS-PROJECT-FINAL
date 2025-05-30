package com.increff.pos.dto;

import com.increff.pos.AbstractTest;
import com.increff.pos.api.InventoryApi;
import com.increff.pos.api.ProductApi;
import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.model.data.OrderListData;
import com.increff.pos.model.form.OrderForm;
import com.increff.pos.model.form.OrderItemForm;
import com.increff.pos.pojo.InventoryPojo;
import com.increff.pos.pojo.OrderPojo;
import com.increff.pos.pojo.ProductPojo;
import org.junit.Before;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class OrderDtoTest extends AbstractTest {

    @Autowired
    private OrderDto orderDto;

    @Autowired
    private ProductApi productApi;

    @Autowired
    private InventoryApi inventoryApi;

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

    private ProductPojo createProductPojo(String barcode, String name, double mrp, int clientId) {
        ProductPojo product = new ProductPojo();
        product.setBarcode(barcode);
        product.setProductName(name);
        product.setMrp(mrp);
        product.setUrl("http://example.com/product-image.jpg");
        product.setClientId(clientId);
        return product;
    }

    private InventoryPojo createInventoryPojo(int productId, int quantity) {
        InventoryPojo inventory = new InventoryPojo();
        inventory.setProductId(productId);
        inventory.setQuantity(quantity);
        return inventory;
    }

    private OrderItemForm createOrderItemForm(String barcode, int quantity) {
        OrderItemForm form = new OrderItemForm();
        form.setBarcode(barcode);
        form.setQuantity(quantity);
        return form;
    }

    private OrderForm createOrderForm(String clientName, String clientPhone, List<OrderItemForm> items) {
        OrderForm form = new OrderForm();
        form.setClientName(clientName);
        form.setClientPhone(clientPhone);
        form.setItems(items);
        return form;
    }

    @Test
    public void testCreateOrderSuccess() throws ApiException {
        ProductPojo product = createProductPojo("BARCODE1", "Test Product", 100.0, 1);
        productApi.insertProduct(product);
        InventoryPojo inventory = createInventoryPojo(product.getProductId(), 10);
        inventoryApi.insertInventory(inventory);
        List<OrderItemForm> items = new ArrayList<>();
        items.add(createOrderItemForm("BARCODE1", 5));
        OrderForm form = createOrderForm("Test Client", "1234567890", items);
        orderDto.createOrder(form);
        OrderListData result = orderDto.getAllOrders(0, 10);
        assertNotNull(result);
        assertNotNull(result.getOrders());
        assertEquals(1, result.getOrders().size());
        OrderListData.OrderData order = result.getOrders().get(0);
        assertEquals("Test Client", order.getName());
        assertEquals("1234567890", order.getPhoneNumber());
        assertNotNull(order.getOrderItems());
        assertEquals(1, order.getOrderItems().size());
        assertEquals(500.0, order.getTotalPrice(), 0.001);
    }

    @Test(expected = ApiException.class)
    public void testCreateOrderInsufficientInventory() throws ApiException {
        ProductPojo product = createProductPojo("BARCODE1", "Test Product", 100.0, 1);
        productApi.insertProduct(product);
        InventoryPojo inventory = createInventoryPojo(product.getProductId(), 3);
        inventoryApi.insertInventory(inventory);
        List<OrderItemForm> items = new ArrayList<>();
        items.add(createOrderItemForm("BARCODE1", 5));
        OrderForm form = createOrderForm("Test Client", "1234567890", items);
        orderDto.createOrder(form);
    }

    @Test(expected = ApiException.class)
    public void testCreateOrderInvalidForm() throws ApiException {
        OrderForm form = createOrderForm("Test Client", "1234567890", new ArrayList<>());
        orderDto.createOrder(form);
    }

    @Test
    public void testGetAllOrdersPagination() throws ApiException {
        for (int i = 0; i < 15; i++) {
            ProductPojo product = createProductPojo("BARCODE" + i, "Test Product " + i, 100.0, 1);
            productApi.insertProduct(product);
            InventoryPojo inventory = createInventoryPojo(product.getProductId(), 10);
            inventoryApi.insertInventory(inventory);
            List<OrderItemForm> items = new ArrayList<>();
            items.add(createOrderItemForm("BARCODE" + i, 1));
            OrderForm form = createOrderForm("Test Client " + i, "1234567890", items);
            orderDto.createOrder(form);
        }
        OrderListData firstPage = orderDto.getAllOrders(0, 10);
        assertNotNull(firstPage);
        assertNotNull(firstPage.getOrders());
        assertEquals(10, firstPage.getOrders().size());
        OrderListData secondPage = orderDto.getAllOrders(1, 10);
        assertNotNull(secondPage);
        assertNotNull(secondPage.getOrders());
        assertEquals(5, secondPage.getOrders().size());
    }

    @Test
    public void testGetOrderByIdSuccess() throws ApiException {
        ProductPojo product = createProductPojo("BARCODE1", "Test Product", 100.0, 1);
        productApi.insertProduct(product);
        InventoryPojo inventory = createInventoryPojo(product.getProductId(), 10);
        inventoryApi.insertInventory(inventory);
        List<OrderItemForm> items = new ArrayList<>();
        items.add(createOrderItemForm("BARCODE1", 5));
        OrderForm form = createOrderForm("Test Client", "1234567890", items);
        orderDto.createOrder(form);
        OrderListData allOrders = orderDto.getAllOrders(0, 10);
        Integer orderId = allOrders.getOrders().get(0).getOrderId();
        OrderListData.OrderData order = orderDto.getOrderById(orderId);
        assertNotNull(order);
        assertEquals(orderId, order.getOrderId());
        assertEquals("Test Client", order.getName());
        assertEquals("1234567890", order.getPhoneNumber());
        assertNotNull(order.getOrderItems());
        assertEquals(1, order.getOrderItems().size());
        assertEquals(500.0, order.getTotalPrice(), 0.001);
    }

    @Test(expected = ApiException.class)
    public void testGetOrderByIdNotFound() throws ApiException {
        orderDto.getOrderById(999);
    }
}
