package com.increff.pos.controller;

import com.increff.pos.dto.ProductDto;
import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.model.data.ProductListData;
import com.increff.pos.model.data.ResponseListData;
import com.increff.pos.model.form.ProductForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@RestController
@RequestMapping("/api/product")
public class ProductController {

    @Autowired
    private ProductDto productDto;

    @RequestMapping(value = "/bulk-create", method = RequestMethod.POST)
    public ResponseListData createProductMaster(@RequestBody List<ProductForm> productForms) throws ApiException {
        return productDto.insertProductMasterList(productForms);
    }

    @RequestMapping(value = "/get", method = RequestMethod.GET)
    public ProductListData getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) throws ApiException {
        return productDto.getAllProducts(page, size);
    }

    @RequestMapping(value = "/update/{barcode}", method = RequestMethod.PUT)
    public void updateProduct(@PathVariable String barcode, @RequestBody ProductForm form) throws ApiException {
            productDto.updateProduct(barcode, form);
    }


    @RequestMapping(value = "/search", method = RequestMethod.GET)
    public ProductListData searchProductByName(
            @RequestParam(required = false) String productName,
            @RequestParam(required = false) String barcode,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "12") int size) throws ApiException {
        return productDto.searchProducts(productName, barcode, page, size);
    }

    @RequestMapping(value = "/create", method = RequestMethod.POST)
    public void createProduct(@RequestBody ProductForm productForm) throws ApiException {
        productDto.insertSingleProduct(productForm); // New method for adding a single product
    }
}
