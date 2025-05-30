package com.increff.pos.api;

import com.increff.pos.AbstractTest;
import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.pojo.InventoryPojo;
import com.increff.pos.pojo.ProductPojo;
import org.junit.Before;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import static org.junit.Assert.*;

public class InventoryApiTest extends AbstractTest {

    @Autowired
    private InventoryApi inventoryApi;

    @Autowired
    private ProductApi productApi;

    @PersistenceContext
    private EntityManager em;

    @Before
    public void setup() throws ApiException {
        em.createQuery("DELETE FROM InventoryPojo").executeUpdate();
        em.createQuery("DELETE FROM ProductPojo").executeUpdate();
        em.flush();
    }

    // Removed productId parameter and setting, letting Hibernate generate it
    private ProductPojo createProductPojo(String barcode, String name, double mrp, int clientId) {
        ProductPojo product = new ProductPojo();
        product.setBarcode(barcode);
        product.setProductName(name);
        product.setMrp(mrp);
        product.setUrl("http://dummy-url.com/image.jpg");
        product.setClientId(clientId);
        return product;
    }

    private InventoryPojo createInventoryPojo(int productId, int quantity) {
        InventoryPojo inventory = new InventoryPojo();
        inventory.setProductId(productId);
        inventory.setQuantity(quantity);
        return inventory;
    }

    @Test
    public void testInsertInventorySuccess() throws ApiException {
        ProductPojo product = createProductPojo("BARCODE1", "Test Product", 100.0, 1);
        productApi.insertProduct(product);  // productId generated here
        InventoryPojo inventory = createInventoryPojo(product.getProductId(), 10);
        inventoryApi.insertInventory(inventory);
        InventoryPojo retrieved = inventoryApi.getInventoryByProductId(product.getProductId());
        assertNotNull(retrieved);
        assertEquals(Integer.valueOf(10), retrieved.getQuantity());
    }

    @Test(expected = ApiException.class)
    public void testInsertInventoryDuplicateProduct() throws ApiException {
        ProductPojo product = createProductPojo("BARCODE1", "Test Product", 100.0, 1);
        productApi.insertProduct(product);
        InventoryPojo inventory1 = createInventoryPojo(product.getProductId(), 10);
        inventoryApi.insertInventory(inventory1);
        InventoryPojo inventory2 = createInventoryPojo(product.getProductId(), 20);
        inventoryApi.insertInventory(inventory2);
    }

    @Test
    public void testGetInventoryByProductIdSuccess() throws ApiException {
        ProductPojo product = createProductPojo("BARCODE1", "Test Product", 100.0, 1);
        productApi.insertProduct(product);
        InventoryPojo inventory = createInventoryPojo(product.getProductId(), 10);
        inventoryApi.insertInventory(inventory);
        InventoryPojo retrieved = inventoryApi.getInventoryByProductId(product.getProductId());
        assertNotNull(retrieved);
        assertEquals(Integer.valueOf(10), retrieved.getQuantity());
    }

    @Test
    public void testGetQuantityByProductIdSuccess() throws ApiException {
        ProductPojo product = createProductPojo("BARCODE1", "Test Product", 100.0, 1);
        productApi.insertProduct(product);
        InventoryPojo inventory = createInventoryPojo(product.getProductId(), 10);
        inventoryApi.insertInventory(inventory);
        InventoryPojo retrieved = inventoryApi.getQuantityByProductId(product.getProductId());
        assertEquals(Integer.valueOf(10), retrieved.getQuantity());
    }

    @Test
    public void testUpdateInventorySuccess() throws ApiException {
        ProductPojo product = createProductPojo("BARCODE1", "Test Product", 100.0, 1);
        productApi.insertProduct(product);
        InventoryPojo inventory = createInventoryPojo(product.getProductId(), 10);
        inventoryApi.insertInventory(inventory);
        inventory.setQuantity(20);
        inventoryApi.updateInventory(inventory);
        InventoryPojo updated = inventoryApi.getInventoryByProductId(product.getProductId());
        assertEquals(Integer.valueOf(20), updated.getQuantity());
    }

    @Test
    public void testGetAllInventory() throws ApiException {
        ProductPojo product1 = createProductPojo("BARCODE1", "Test Product 1", 100.0, 1);
        ProductPojo product2 = createProductPojo("BARCODE2", "Test Product 2", 200.0, 1);
        productApi.insertProduct(product1);
        productApi.insertProduct(product2);
        InventoryPojo inventory1 = createInventoryPojo(product1.getProductId(), 10);
        InventoryPojo inventory2 = createInventoryPojo(product2.getProductId(), 20);
        inventoryApi.insertInventory(inventory1);
        inventoryApi.insertInventory(inventory2);
        List<InventoryPojo> allInventory = inventoryApi.getAllInventory();
        assertEquals(2, allInventory.size());
    }
}
