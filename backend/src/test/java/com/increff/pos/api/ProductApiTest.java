package com.increff.pos.api;

import com.increff.pos.AbstractTest;
import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.pojo.ClientPojo;
import com.increff.pos.pojo.ProductPojo;
import org.junit.Before;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;
import static org.junit.Assert.*;

public class ProductApiTest extends AbstractTest {

    @Autowired
    private ProductApi productApi;

    @Autowired
    private ClientApi clientApi;

    private ClientPojo testClient;

    @Before
    public void setup() throws ApiException {
        // Create a test client
        testClient = new ClientPojo();
        testClient.setClientName("testclient");
        clientApi.insertClient(testClient);
    }

    private ProductPojo createProductPojo(String barcode, String name, Double mrp) {
        ProductPojo pojo = new ProductPojo();
        pojo.setBarcode(barcode);
        pojo.setProductName(name);
        pojo.setMrp(mrp);
        pojo.setClientId(testClient.getClientId());
        pojo.setUrl("http://example.com/image.jpg");
        return pojo;
    }

    @Test
    public void testInsertProduct() throws ApiException {
        ProductPojo pojo = createProductPojo("1234567890", "Test Product", 100.0);
        productApi.insert(pojo);
        ProductPojo inserted = productApi.getByBarcode(pojo.getBarcode());
        assertNotNull(inserted);
        assertEquals(pojo.getBarcode(), inserted.getBarcode());
        assertEquals(pojo.getProductName(), inserted.getProductName());
        assertEquals(pojo.getMrp(), inserted.getMrp(), 0.001);
        assertEquals(pojo.getClientId(), inserted.getClientId());
    }

    @Test
    public void testGetProductById() throws ApiException {
        ProductPojo pojo = createProductPojo("1234567891", "Test Product", 100.0);
        productApi.insert(pojo);
        int id = productApi.getByBarcode(pojo.getBarcode()).getProductId();
        ProductPojo retrieved = productApi.getById(id);
        assertNotNull(retrieved);
        assertEquals(pojo.getBarcode(), retrieved.getBarcode());
        assertEquals(pojo.getProductName(), retrieved.getProductName());
    }

    @Test
    public void testGetAllProducts() throws ApiException {
        ProductPojo pojo1 = createProductPojo("1234567892", "Test Product 1", 100.0);
        ProductPojo pojo2 = createProductPojo("0987654321", "Test Product 2", 200.0);
        productApi.insert(pojo1);
        productApi.insert(pojo2);
        List<ProductPojo> products = productApi.getAll();
        assertNotNull(products);
        assertTrue("Expected at least 2 products", products.size() >= 2);
    }

    @Test
    public void testUpdateProduct() throws ApiException {
        ProductPojo pojo = createProductPojo("1234567893", "Test Product", 100.0);
        productApi.insert(pojo);
        ProductPojo inserted = productApi.getByBarcode(pojo.getBarcode());
        inserted.setProductName("updated");
        inserted.setMrp(150.0);
        productApi.updateProduct(inserted);
        ProductPojo updated = productApi.getById(inserted.getProductId());
        assertNotNull(updated);
        assertEquals("updated", updated.getProductName());
        assertEquals(150.0, updated.getMrp(), 0.001);
    }

    @Test(expected = ApiException.class)
    public void testUpdateProduct_notFound() throws ApiException {
        ProductPojo pojo = createProductPojo("1234567894", "Test Product", 100.0);
        pojo.setProductId(999999); // Non-existent ID to force exception
        productApi.updateProduct(pojo);
    }
}
