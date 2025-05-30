package com.increff.pos.api;

import com.increff.pos.dao.AbstractDao;
import com.increff.pos.dao.ClientDao;
import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.pojo.ClientPojo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.ArrayList;

@Service
@Transactional
public class ClientApi extends AbstractApi<ClientPojo> {
    @Autowired
    private ClientDao clientDao;
    
    @Override
    protected AbstractDao<ClientPojo> getDao() {
        return clientDao;
    }

    public void insertClient(ClientPojo clientPojo) {
        insert(clientPojo);
    }

    public void updateClient(String clientName, ClientPojo updatedClient) throws ApiException {
        ClientPojo existing = getClientByName(clientName);
        ClientPojo checkIfExists = getClientByName(updatedClient.getClientName());
        if (Objects.nonNull(checkIfExists)) {
            throw new ApiException("Another Client with this name already exists");
        }
        if (Objects.isNull(existing)) {
            throw new ApiException("Client does not exist");
        }
        existing.setClientName(updatedClient.getClientName());
    }

    public ClientPojo getClientById(Integer id) {
        return getById(id);
    }

    public ClientPojo getClientByName(String name) {
        return clientDao.selectByName(name);
    }

    public List<ClientPojo> getAllClients() {
        return getAll();
    }


    public List<ClientPojo> getAllClients(int page, int size) {
        return clientDao.getAllClients(page, size);
    }
}
