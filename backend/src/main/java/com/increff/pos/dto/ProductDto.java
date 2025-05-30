package com.increff.pos.dto;

import com.increff.pos.api.ProductApi;
import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.flow.ProductFlow;
import com.increff.pos.model.form.ProductForm;
import com.increff.pos.model.data.ProductListData;
import com.increff.pos.model.data.ResponseListData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.*;

import static com.increff.pos.helpers.ProductDtoHelper.normalizeBarcodeProductName;
import static com.increff.pos.helpers.util.NormalizeUtil.normalize;
import static com.increff.pos.helpers.util.ValidationUtil.validate;

@Component
public class ProductDto {

    @Autowired
    private ProductApi productApi;
    @Autowired
    private ProductFlow productFlow;

    public ProductListData searchProducts(String productName, String barcode, int page, int size) throws ApiException {
        normalizeBarcodeProductName(barcode, productName);
        return productFlow.searchProduct(productName, barcode, page, size);
    }

    public void insertSingleProduct(ProductForm form) throws ApiException {
        validate(form);
        normalize(form);
        productFlow.validateAndInsertProduct(form);
    }

    public ProductListData getAllProducts(int page, int size) throws ApiException {
        return productFlow.getAllProducts(page, size);
    }

    public void updateProduct(String barcode, ProductForm form) throws ApiException {
        validate(form);
        normalize(form);
        productFlow.updateProduct(productApi.getByBarcode(barcode), form);
    }

    public ResponseListData insertProductMasterList(List<ProductForm> productForms) throws ApiException {
        return productFlow.getResponseListData(productForms);
    }
}