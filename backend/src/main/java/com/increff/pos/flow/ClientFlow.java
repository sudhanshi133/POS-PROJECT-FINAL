package com.increff.pos.flow;

import com.increff.pos.api.ClientApi;
import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.pojo.ClientPojo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@Transactional
public class ClientFlow {
    @Autowired
    private ClientApi clientApi;

    public void insertClient(ClientPojo clientPojo) throws ApiException{
        ClientPojo checkIfExists = clientApi.getClientByName(clientPojo.getClientName());
        if(Objects.nonNull(checkIfExists)){
            throw new ApiException("cant add thic client");
        }
        clientApi.insertClient(clientPojo);
    }
}
