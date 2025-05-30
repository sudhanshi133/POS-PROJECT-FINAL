package com.increff.pos.api;

import com.increff.pos.dao.AbstractDao;
import com.increff.pos.dao.InventoryDao;
import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.pojo.InventoryPojo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Objects;
import java.util.ArrayList;

@Service
@Transactional
public class InventoryApi extends AbstractApi<InventoryPojo> {
    @Autowired
    private InventoryDao inventoryDao;
    
    @Override
    protected AbstractDao<InventoryPojo> getDao() {
        return inventoryDao;
    }

    public InventoryPojo getQuantityByProductId(int id) {
        return getInventoryByProductId(id);
    }

    public void updateInventory(InventoryPojo inventory) {
            update(inventory);
    }

    public InventoryPojo getInventoryByProductId(int productId) {
        return inventoryDao.getByProductId(productId);
    }

    public List<InventoryPojo> getAllInventory() {
        return getAll();
    }

    public void insertInventory(InventoryPojo inventory) {
            insert(inventory);
    }
}
