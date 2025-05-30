package com.increff.pos.api;

import com.increff.pos.dao.AbstractDao;
import com.increff.pos.dao.ProductDao;
import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.pojo.ProductPojo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.time.ZonedDateTime;

@Service
@Transactional
public class ProductApi extends AbstractApi<ProductPojo>{

    @Autowired
    private ProductDao productDao;

    @Override
    protected AbstractDao<ProductPojo> getDao() {
        return productDao;
    }

    public ProductPojo getById(Integer id) throws ApiException {
        return getByField("productId", id);
    }

    public void updateProduct(ProductPojo updatedProduct) throws ApiException {
            ProductPojo current = getById(updatedProduct.getProductId());
        if (Objects.nonNull(updatedProduct.getUrl())) {
            current.setUrl(updatedProduct.getUrl());
        }
        if (Objects.nonNull(updatedProduct.getMrp())) {
            current.setMrp(current.getMrp());
            }
        if (Objects.nonNull(updatedProduct.getProductName())) {
            current.setProductName(current.getProductName());
        }
            update(current);
    }

    public void insertProduct(ProductPojo productPojo) {
        insert(productPojo);
    }

    public ProductPojo getByBarcode(String barcode) {
        return getByField("barcode", barcode);
    }

    // this is a direct call
    public List<ProductPojo> searchProducts(String barcode, String productName, int page, int size) {
        return productDao.searchProducts(barcode, productName, page, size);
    }

    public List<ProductPojo> getAllProducts(int page, int size) {
        return productDao.getAllProducts(page, size);
    }


}
