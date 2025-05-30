package com.increff.pos.helpers;

import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.model.data.ProductListData;
import com.increff.pos.model.data.ResponseListData;
import com.increff.pos.model.form.ProductForm;
import com.increff.pos.pojo.ClientPojo;
import com.increff.pos.pojo.ProductPojo;
import org.springframework.security.access.method.P;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ProductDtoHelper {

    public static void normalizeBarcodeProductName(String barcode,String productName){
        if (barcode != null) {
            barcode = barcode.trim().toLowerCase();
        }
        if (productName != null) {
            productName = productName.trim().toLowerCase();
        }
    }
    public static ProductPojo convertToPojo(ProductForm form, ClientPojo client) throws ApiException {
        checkingForNull(form, client);
        ProductPojo productPojo = new ProductPojo();
        productPojo.setClientId(client.getClientId());
        productPojo.setProductName(form.getProductName().trim().toLowerCase());
        productPojo.setBarcode(form.getBarcode().trim().toLowerCase());
        productPojo.setUrl(form.getUrl() != null ? form.getUrl().trim() : "");
        productPojo.setMrp(form.getMrp().doubleValue());
        return productPojo;
    }

    private static void checkingForNull(ProductForm form, ClientPojo client) throws ApiException {
        if (Objects.isNull(form)) {
            throw new ApiException("Product form cannot be null");
        }
        if (Objects.isNull(client)) {
            throw new ApiException("Client cannot be null");
        }
        if (Objects.isNull(form.getProductName()) || form.getProductName().trim().isEmpty()) {
            throw new ApiException("Product name cannot be null or empty");
        }
        if (Objects.isNull(form.getBarcode()) || form.getBarcode().trim().isEmpty()) {
            throw new ApiException("Barcode cannot be null or empty");
        }
        if (Objects.isNull(form.getMrp())) {
            throw new ApiException("MRP cannot be null");
        }
        if (form.getMrp() > Integer.MAX_VALUE) {
            throw new ApiException("MRP cannot exceed " + Integer.MAX_VALUE);
        }
    }

    public static ProductListData.ProductData convertToProductData(ProductPojo productPojo, String clientName,
                                                                   Integer inv) throws ApiException {
        ProductListData.ProductData productData = new ProductListData.ProductData();
        productData.setProductName(productPojo.getProductName());
        productData.setBarcode(productPojo.getBarcode());
        productData.setUrl(productPojo.getUrl());
        productData.setMrp(productPojo.getMrp());
        productData.setClientName(clientName);
        productData.setQuantity(inv);
        return productData;
    }
    public static void addToFailureList(List<ResponseListData.ResponseData> failureList, String barcode, String message) {
        ResponseListData.ResponseData failureData = new ResponseListData.ResponseData();
        failureData.setBarcode(barcode);
        failureData.setMessage(message);
        failureList.add(failureData);
    }

 public static ProductPojo convert(ProductForm form,ProductPojo productPojo){
ProductPojo newProduct = new ProductPojo();
newProduct.setProductId(productPojo.getProductId());
newProduct.setClientId(productPojo.getClientId());
newProduct.setBarcode(productPojo.getBarcode());
newProduct.setUrl(productPojo.getUrl());
newProduct.setMrp(productPojo.getMrp());
return newProduct;
 }
}

