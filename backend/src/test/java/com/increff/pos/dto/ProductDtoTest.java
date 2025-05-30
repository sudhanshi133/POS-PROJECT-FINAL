package com.increff.pos.dto;

import com.increff.pos.AbstractTest;
import com.increff.pos.api.ClientApi;
import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.model.data.ProductListData;
import com.increff.pos.model.data.ResponseListData;
import com.increff.pos.model.form.ProductForm;
import com.increff.pos.pojo.ClientPojo;
import org.junit.Before;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ProductDtoTest extends AbstractTest {

    @Autowired
    private ProductDto productDto;

    @Autowired
    private ClientApi clientApi;

    @PersistenceContext
    private EntityManager em;

    private ClientPojo testClient;

    @Before
    public void setup() throws ApiException {
        // Clear the database
        em.createQuery("DELETE FROM ProductPojo").executeUpdate();
        em.createQuery("DELETE FROM ClientPojo").executeUpdate();
        em.flush();

        // Create a test client
        testClient = new ClientPojo();
        testClient.setClientName("testclient");
        clientApi.insertClient(testClient);
        em.flush();
    }

    private ProductForm createProductForm(String barcode, String name, Double mrp) {
        ProductForm form = new ProductForm();
        form.setBarcode(barcode);
        form.setProductName(name);
        form.setMrp(mrp);
        form.setClientName("testclient");
        form.setUrl("test.jpg");
        form.setQuantity(0);
        return form;
    }

    @Test
    public void testInsertSingleProductSuccess() throws ApiException {
        ProductForm form = createProductForm("123456", "Test Product", 99.99);
        productDto.insertSingleProduct(form);

        ProductListData products = productDto.getAllProducts(0, 10);
        assertTrue("Expected products list", !products.getProducts().isEmpty());
        ProductListData.ProductData product = products.getProducts().get(0);
        assertEquals("test product", product.getProductName());
        assertEquals("123456", product.getBarcode());
        assertEquals(99.99, product.getMrp(), 0.001);
        assertEquals("testclient", product.getClientName());
    }

    @Test(expected = ApiException.class)
    public void testInsertSingleProductInvalidForm() throws ApiException {
        ProductForm form = new ProductForm(); // Empty form
        productDto.insertSingleProduct(form);
    }

    @Test
    public void testGetAllProducts() throws ApiException {
        ProductForm form1 = createProductForm("123456", "Test Product 1", 99.99);
        ProductForm form2 = createProductForm("789012", "Test Product 2", 88.88);
        productDto.insertSingleProduct(form1);
        productDto.insertSingleProduct(form2);
        ProductListData firstPage = productDto.getAllProducts(0, 1);
        assertEquals("Expected 1 product in first page", 1, firstPage.getProducts().size());
        ProductListData secondPage = productDto.getAllProducts(1, 1);
        assertEquals("Expected 1 product in second page", 1, secondPage.getProducts().size());
    }

    @Test
    public void testSearchProducts() throws ApiException {
        ProductForm form1 = createProductForm("123456", "Test Product 1", 99.99);
        ProductForm form2 = createProductForm("789012", "Test Product 2", 88.88);
        productDto.insertSingleProduct(form1);
        productDto.insertSingleProduct(form2);
        ProductListData results = productDto.searchProducts(null, "123456", 0, 10);
        assertEquals("Expected 1 product with barcode 123456", 1, results.getProducts().size());
        assertEquals("123456", results.getProducts().get(0).getBarcode());
        results = productDto.searchProducts("Test Product 1", null, 0, 10);
        assertEquals("Expected 1 product with name Test Product 1", 1, results.getProducts().size());
        assertEquals("test product 1", results.getProducts().get(0).getProductName());
        results = productDto.searchProducts("nonexistent", "nonexistent", 0, 10);
        assertTrue("Expected empty results", results.getProducts().isEmpty());
    }

    @Test
    public void testUpdateProduct() throws ApiException {
        ProductForm form = createProductForm("123456", "Test Product", 99.99);
        productDto.insertSingleProduct(form);
        ProductForm updateForm = createProductForm("123456", "Updated Product", 88.88);
        productDto.updateProduct("123456", updateForm);
        ProductListData products = productDto.getAllProducts(0, 10);
        ProductListData.ProductData updatedProduct = products.getProducts().get(0);
        assertEquals("updated product", updatedProduct.getProductName());
        assertEquals(88.88, updatedProduct.getMrp(), 0.001);
    }

    @Test(expected = ApiException.class)
    public void testUpdateProductNotFound() throws ApiException {
        ProductForm form = createProductForm("123456", "Test Product", 99.99);
        productDto.updateProduct("nonexistent", form);
    }

    @Test
    public void testInsertProductMasterList() throws ApiException {
        List<ProductForm> forms = new ArrayList<>();
        forms.add(createProductForm("123456", "Test Product 1", 99.99));
        forms.add(createProductForm("789012", "Test Product 2", 88.88));
        ResponseListData response = productDto.insertProductMasterList(forms);
        assertTrue("Expected success list", !response.getSuccessList().isEmpty());
        assertTrue("Expected empty failure list", response.getFailureList().isEmpty());
        assertEquals("Expected 2 successful insertions", 2, response.getSuccessList().size());
    }

    @Test
    public void testInsertProductMasterListWithFailures() throws ApiException {
        List<ProductForm> forms = new ArrayList<>();
        forms.add(createProductForm("123456", "Test Product 1", 99.99));
        forms.add(new ProductForm()); // Invalid form
        forms.add(createProductForm("789012", "Test Product 2", 88.88));
        ResponseListData response = productDto.insertProductMasterList(forms);
        assertTrue("Expected success list", !response.getSuccessList().isEmpty());
        assertTrue("Expected failure list", !response.getFailureList().isEmpty());
        assertEquals("Expected 2 successful insertions", 2, response.getSuccessList().size());
        assertEquals("Expected 1 failed insertion", 1, response.getFailureList().size());
    }
}
