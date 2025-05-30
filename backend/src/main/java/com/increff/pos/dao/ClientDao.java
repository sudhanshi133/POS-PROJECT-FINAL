package com.increff.pos.dao;

import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.pojo.ClientPojo;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

@Repository
public class ClientDao extends AbstractDao<ClientPojo> {
    
    public ClientDao() throws ApiException {
        super(ClientPojo.class);
    }

    public ClientPojo selectByName(String name) {
        return select("clientName", name);
    }

    public List<ClientPojo> getAllClients(int page, int size) {
        return paginated(page, size);
    }
}