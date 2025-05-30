package com.increff.pos.dto;

import com.increff.pos.api.InventoryApi;
import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.flow.InventoryFlow;
import com.increff.pos.model.form.InventoryForm;
import com.increff.pos.model.data.InventoryListData;
import com.increff.pos.model.data.ResponseListData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import javax.transaction.Transactional;
import java.util.List;
import static com.increff.pos.helpers.util.NormalizeUtil.normalize;
import static com.increff.pos.helpers.util.ValidationUtil.validate;

@Component
public class InventoryDto {

    @Autowired
    private InventoryFlow inventoryFlow;
    @Autowired
    private InventoryApi inventoryApi;

    public void updateInventoryByProductId(Integer productId,InventoryForm inventoryForm) throws ApiException {
        validate(inventoryForm);
        normalize(inventoryForm);
        inventoryFlow.updateByBarcode(productId,inventoryForm.getQuantity());
    }

    public ResponseListData bulkUpdateInventory(List<InventoryForm> inventoryForms) throws ApiException {
        return inventoryFlow.updateInventoryInBulk(inventoryForms);
    }

    public InventoryListData getAllInventory() throws ApiException {
        return inventoryFlow.convertToInventoryDataList(inventoryApi.getAllInventory());
    }
}
