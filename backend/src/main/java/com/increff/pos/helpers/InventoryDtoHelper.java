package com.increff.pos.helpers;

import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.model.data.InventoryListData;
import com.increff.pos.model.data.ResponseListData;
import com.increff.pos.model.form.InventoryForm;
import com.increff.pos.pojo.InventoryPojo;
import com.increff.pos.pojo.ProductPojo;

import java.util.List;
import java.util.Objects;

import static com.increff.pos.helpers.util.NormalizeUtil.normalize;
import static com.increff.pos.helpers.util.ValidationUtil.validate;

public class InventoryDtoHelper {
    public  static InventoryPojo validateInventory(InventoryPojo inventory) throws ApiException {
        if (Objects.isNull(inventory)) {
            inventory = new InventoryPojo();
            inventory.setProductId(inventory.getProductId());
            inventory.setQuantity(0);
        }
        return inventory;
    }

    public static void setInventory(InventoryPojo pojo, ProductPojo product, List<InventoryListData.InventoryData> dataList) {
        InventoryListData.InventoryData data = new InventoryListData.InventoryData();
        data.setBarcode(product.getBarcode());
        data.setQuantity(pojo.getQuantity());
        dataList.add(data);
    }

    public static void productFailed(InventoryForm form, ResponseListData response) {
        ResponseListData.ResponseData failureData = new ResponseListData.ResponseData();
        failureData.setBarcode(form.getBarcode());
        failureData.setMessage("Failed");
        response.getFailureList().add(failureData);
    }

    public static void addingProduct(InventoryForm form, ResponseListData response) {
        ResponseListData.ResponseData successData = new ResponseListData.ResponseData();
        successData.setBarcode(form.getBarcode());
        successData.setMessage("Success");
        response.getSuccessList().add(successData);
    }
}