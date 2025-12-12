//package com.increff.pos.dto;
//
//import com.increff.pos.AbstractTest;
//import com.increff.pos.api.InventoryApi;
//import com.increff.pos.api.ProductApi;
//import com.increff.pos.helpers.exception.ApiException;
//import com.increff.pos.model.data.InventoryListData;
//import com.increff.pos.model.data.ResponseListData;
//import com.increff.pos.model.form.InventoryForm;
//import com.increff.pos.pojo.InventoryPojo;
//import com.increff.pos.pojo.ProductPojo;
//import org.junit.Before;
//import org.junit.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//
//import javax.persistence.EntityManager;
//import javax.persistence.PersistenceContext;
//
//import static org.junit.Assert.*;
//
//
//public class InventoryDtoTest extends AbstractTest {
//
//    @Autowired
//    private InventoryDto inventoryDto;
//    @Autowired
//    private InventoryApi inventoryApi;
//    @Autowired
//    private ProductApi productApi;
//    @PersistenceContext
//    private EntityManager em;
//
//    @Before
//    public void setup() throws ApiException {
//        em.createQuery("DELETE FROM InventoryPojo").executeUpdate();
//        em.createQuery("DELETE FROM ProductPojo").executeUpdate();
//        em.flush();
//    }
//
//    private ProductPojo createProductPojo(String barcode, String name, double mrp, int clientId) {
//        ProductPojo product = new ProductPojo();
//        product.setBarcode(barcode);
//        product.setProductName(name);
//        product.setMrp(mrp);
//        product.setUrl("http://example.com/product-image.jpg");
//        product.setClientId(clientId);
//        return product;
//    }
//
//    private InventoryForm createInventoryForm(String barcode, int quantity) {
//        InventoryForm form = new InventoryForm();
//        form.setBarcode(barcode);
//        form.setQuantity(quantity);
//        return form;
//    }
//
//    @Test
//    public void testUpdateInventoryByBarcodeSuccess() throws ApiException {
//        ProductPojo product = createProductPojo("BARCODE1", "Test Product", 100.0, 1);
//        productApi.insertProduct(product);  // assign ID here
//        InventoryPojo inventory = new InventoryPojo();
//        inventory.setProductId(product.getProductId());  // now not null
//        inventory.setQuantity(10);
//        inventoryApi.insertInventory(inventory);
//        InventoryForm form = createInventoryForm("BARCODE1", 20);
//       // inventoryDto.updateInventoryByBarcode("BARCODE1", form);
//        InventoryListData result = inventoryDto.getAllInventory();
//        assertNotNull(result);
//        assertNotNull(result.getInventories());
//        assertEquals(1, result.getInventories().size());
//        assertEquals(Integer.valueOf(20), result.getInventories().get(0).getQuantity());
//    }
//
//    @Test(expected = ApiException.class)
//    public void testUpdateInventoryByBarcodeInvalidQuantity() throws ApiException {
//        ProductPojo product = createProductPojo("BARCODE1", "Test Product", 100.0, 1);
//        productApi.insertProduct(product);
//        InventoryForm form = createInventoryForm("BARCODE1", -1);
//        inventoryDto.updateInventoryByBarcode("BARCODE1", form);
//    }
//
//    @Test(expected = ApiException.class)
//    public void testUpdateInventoryByBarcodeProductNotFound() throws ApiException {
//        InventoryForm form = createInventoryForm("NONEXISTENT", 10);
//        inventoryDto.updateInventoryByBarcode("NONEXISTENT", form);
//    }
//
//    @Test
//    public void testGetAllInventory() throws ApiException {
//        ProductPojo product1 = createProductPojo("BARCODE1", "Test Product 1", 100.0, 1);
//        ProductPojo product2 = createProductPojo("BARCODE2", "Test Product 2", 200.0, 1);
//        productApi.insertProduct(product1);
//        productApi.insertProduct(product2);
//        InventoryPojo inventory1 = new InventoryPojo();
//        inventory1.setProductId(product1.getProductId());
//        inventory1.setQuantity(10);
//        inventoryApi.insertInventory(inventory1);
//        InventoryPojo inventory2 = new InventoryPojo();
//        inventory2.setProductId(product2.getProductId());
//        inventory2.setQuantity(20);
//        inventoryApi.insertInventory(inventory2);
//        InventoryListData result = inventoryDto.getAllInventory();
//        assertNotNull(result);
//        assertNotNull(result.getInventories());
//        assertEquals(2, result.getInventories().size());
//        InventoryListData.InventoryData firstInventory = result.getInventories().get(0);
//        assertEquals("BARCODE1", firstInventory.getBarcode());
//        assertEquals(Integer.valueOf(10), firstInventory.getQuantity());
//        InventoryListData.InventoryData secondInventory = result.getInventories().get(1);
//        assertEquals("BARCODE2", secondInventory.getBarcode());
//        assertEquals(Integer.valueOf(20), secondInventory.getQuantity());
//    }
//}
