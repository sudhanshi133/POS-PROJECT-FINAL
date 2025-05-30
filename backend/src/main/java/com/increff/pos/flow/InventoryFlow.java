package com.increff.pos.flow;

import com.increff.pos.api.InventoryApi;
import com.increff.pos.api.ProductApi;
import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.model.data.InventoryListData;
import com.increff.pos.model.data.ResponseListData;
import com.increff.pos.model.form.InventoryForm;
import com.increff.pos.pojo.InventoryPojo;
import com.increff.pos.pojo.ProductPojo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.increff.pos.helpers.InventoryDtoHelper.*;
import static com.increff.pos.helpers.util.NormalizeUtil.normalize;
import static com.increff.pos.helpers.util.ValidationUtil.validate;

@Service
@Transactional
public class InventoryFlow {
    @Autowired
    private InventoryApi inventoryApi;

    @Autowired
    private ProductApi productApi;

    public void updateByBarcode(Integer productId, int newQuantity) throws ApiException {
       InventoryPojo inventory = inventoryApi.getInventoryByProductId(productId);
       inventory.setQuantity(newQuantity);
    }

    public ResponseListData updateInventoryInBulk(List<InventoryForm> inventoryForms) {
        ResponseListData response = new ResponseListData();
        for (InventoryForm form : inventoryForms) {
            try {
                productAdded(form, response);
            } catch (ApiException e) {
                productFailed(form, response);
            }
        }
        return response;
    }

    public InventoryPojo getInventoryByBarcode(String barcode) throws ApiException {
        ProductPojo product = productApi.getByBarcode(barcode);
        if (Objects.isNull(product)) {
            throw new ApiException("Product with barcode" + barcode + "not found");
        }
        return validateInventory(inventoryApi.getInventoryByProductId(product.getProductId()));
    }

    public InventoryListData convertToInventoryDataList(List<InventoryPojo> list) throws ApiException {
        List<InventoryListData.InventoryData> dataList = new ArrayList<>();
        for (InventoryPojo pojo : list) {
            ProductPojo product = productApi.getById(pojo.getProductId());
            setInventory(pojo, product, dataList);
        }
        return new InventoryListData(dataList);
    }

    private void productAdded(InventoryForm form, ResponseListData response) throws ApiException {
        validate(form);
        normalize(form);
        ProductPojo productPojo = productApi.getByBarcode(form.getBarcode());
        updateByBarcode(productPojo.getProductId(), form.getQuantity());
        addingProduct(form, response);
    }
}
