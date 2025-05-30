package com.increff.pos.dto;

import com.increff.pos.api.ClientApi;
import com.increff.pos.flow.ClientFlow;
import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.model.form.ClientForm;
import com.increff.pos.model.data.ClientListData;
import com.increff.pos.pojo.ClientPojo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import static com.increff.pos.helpers.ClientDtoHelper.convert;
import static com.increff.pos.helpers.ClientDtoHelper.convertToClientData;
import static com.increff.pos.helpers.util.NormalizeUtil.normalize;
import static com.increff.pos.helpers.util.ValidationUtil.validate;

import java.util.List;
import java.util.Objects;

@Component
public class ClientDto {

    @Autowired
    private ClientFlow clientFlow;
    @Autowired
    private ClientApi clientApi;


    public void add(ClientForm form) throws ApiException {
        validate(form);
        normalize(form);
        clientFlow.insertClient(convert(form));
    }

    public void update(String clientName, ClientForm form) throws ApiException {
        validate(form);
        normalize(form);
        clientApi.updateClient(clientName, convert(form));
    }

    public ClientListData getAllClients(int page, int size) throws ApiException {
        List<ClientPojo> clients = clientApi.getAllClients(page, size);
        return convertToClientData(clients);
    }
}