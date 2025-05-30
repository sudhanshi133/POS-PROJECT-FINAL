package com.increff.pos.flow;

import com.increff.pos.api.ClientApi;
import com.increff.pos.api.InventoryApi;
import com.increff.pos.api.ProductApi;
import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.model.data.ProductListData;
import com.increff.pos.model.data.ResponseListData;
import com.increff.pos.model.form.ProductForm;
import com.increff.pos.pojo.ClientPojo;
import com.increff.pos.pojo.InventoryPojo;
import com.increff.pos.pojo.ProductPojo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.increff.pos.helpers.ProductDtoHelper.*;

@Service
@Transactional
public class ProductFlow {

    @Autowired
    private ProductApi productApi;
    @Autowired
    private ClientApi clientApi;
    @Autowired
    private InventoryApi inventoryApi;

    public void updateProduct(ProductPojo product, ProductForm form) throws ApiException {
        if (Objects.isNull(product)) {
            throw new ApiException("Product with this barcode does not exist");
        }
        InventoryPojo inventory = inventoryApi.getQuantityByProductId(product.getProductId());
        if (form.getQuantity() >= 0) {
            inventory.setQuantity(form.getQuantity());
        }
        productApi.updateProduct(convert(form, product));
    }


    public void validateAndInsertProduct(ProductForm form) throws ApiException {
        ClientPojo client = clientApi.getClientByName(form.getClientName());
        if (Objects.isNull(client)) {
            throw new ApiException("Client with name '" + form.getClientName() + "' does not exist");
        }
        ProductPojo existingProduct = productApi.getByBarcode(form.getBarcode());
        if (Objects.nonNull(existingProduct)) {
            throw new ApiException("Product with barcode '" + form.getBarcode() + "' already exists");
        }
        ProductPojo pojo = convertToPojo(form, client);
        productApi.insertProduct(pojo);
        InventoryPojo inventoryPojo = new InventoryPojo();
        inventoryApi.updateInventory(inventoryPojo);
        inventoryPojo.setProductId(pojo.getProductId());
        inventoryPojo.setQuantity(form.getQuantity() != null ? form.getQuantity() : 0);
        inventoryApi.insertInventory(inventoryPojo);
    }

    public ProductListData searchProduct(String productName, String barcode, int page, int size) throws ApiException {
        return getProductListData(productApi.searchProducts(barcode, productName, page, size));
    }

    public ProductListData getAllProducts(int page, int size) throws ApiException {
        return getProductListData(productApi.getAllProducts(page, size));
    }

    private ProductListData getProductListData(List<ProductPojo> products) throws ApiException {
        List<ProductListData.ProductData> productDataList = new ArrayList<>();
        for (ProductPojo product : products) {
            ClientPojo client = clientApi.getClientById(product.getClientId());
            String clientName = client.getClientName();
            int quantity = 0;
            InventoryPojo inventory = inventoryApi.getQuantityByProductId(product.getProductId());
            if (!Objects.isNull(inventory)) {
                quantity = inventory.getQuantity();
            }
            ProductListData.ProductData productData = convertToProductData(product, clientName, quantity);
            productDataList.add(productData);
        }
        ProductListData productListData = new ProductListData();
        productListData.setProducts(productDataList);
        return productListData;
    }


    public ResponseListData getResponseListData(List<ProductForm> productForms) {
        List<ResponseListData.ResponseData> successList = new ArrayList<>();
        List<ResponseListData.ResponseData> failureList = new ArrayList<>();
        for (ProductForm form : productForms) {
            try {
                validateAndInsertProduct(form);
                successList.add(createResponseData(form.getBarcode(), "Successfully added product"));
            } catch (ApiException e) {
                addToFailureList(failureList, form.getBarcode(), e.getMessage());
            }
        }
        ResponseListData response = new ResponseListData();
        response.setSuccessList(successList);
        response.setFailureList(failureList);
        return response;
    }

    private ResponseListData.ResponseData createResponseData(String barcode, String message) {
        ResponseListData.ResponseData data = new ResponseListData.ResponseData();
        data.setBarcode(barcode);
        data.setMessage(message);
        return data;
    }
}
