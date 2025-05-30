package com.increff.pos.dto;

import com.increff.pos.AbstractTest;
import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.model.data.ClientListData;
import com.increff.pos.model.form.ClientForm;
import org.junit.Before;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit4.SpringRunner;
import org.junit.runner.RunWith;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.transaction.annotation.Transactional;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import static org.junit.Assert.*;

public class ClientDtoTest extends AbstractTest {

    @Autowired
    private ClientDto clientDto;

    @PersistenceContext
    private EntityManager em;

    @Before
    public void setup() throws ApiException {
        // Clear the database
        em.createQuery("DELETE FROM ClientPojo").executeUpdate();
        em.flush();
    }

    private ClientForm createClientForm(String name) {
        ClientForm form = new ClientForm();
        form.setClientName(name);
        return form;
    }

    @Test
    public void testAddClientSuccess() throws ApiException {
        ClientForm form = createClientForm("testclient");
        clientDto.add(form);
        
        ClientListData clients = clientDto.getAllClients(0, 10);
        assertTrue("Expected clients list", !clients.getClientDataList().isEmpty());
        
        ClientListData.ClientData client = clients.getClientDataList().get(0);
        assertEquals("testclient", client.getClientName());
    }

    @Test(expected = ApiException.class)
    public void testAddClientEmptyName() throws ApiException {
        ClientForm form = createClientForm("");
        clientDto.add(form);
    }

    @Test(expected = ApiException.class)
    public void testAddClientNullName() throws ApiException {
        ClientForm form = createClientForm(null);
        clientDto.add(form);
    }

    @Test(expected = ApiException.class)
    public void testAddClientSpecialCharacters() throws ApiException {
        ClientForm form = createClientForm("test@client");
        clientDto.add(form);
    }

    @Test
    public void testUpdateClientSuccess() throws ApiException {
        ClientForm form = createClientForm("testclient");
        clientDto.add(form);
        ClientForm updateForm = createClientForm("updatedclient");
        clientDto.update("testclient", updateForm);
        ClientListData clients = clientDto.getAllClients(0, 10);
        ClientListData.ClientData client = clients.getClientDataList().get(0);
        assertEquals("updatedclient", client.getClientName());
    }

    @Test(expected = ApiException.class)
    public void testUpdateClientDuplicateName() throws ApiException {
        ClientForm form1 = createClientForm("client1");
        ClientForm form2 = createClientForm("client2");
        clientDto.add(form1);
        clientDto.add(form2);
        ClientForm updateForm = createClientForm("client2");
        clientDto.update("client1", updateForm);
    }

    @Test
    public void testGetAllClientsPagination() throws ApiException {
        clientDto.add(createClientForm("client1"));
        clientDto.add(createClientForm("client2"));
        clientDto.add(createClientForm("client3"));
        ClientListData page1 = clientDto.getAllClients(0, 2);
        assertEquals(2, page1.getClientDataList().size());
        ClientListData page2 = clientDto.getAllClients(1, 2);
        assertEquals(1, page2.getClientDataList().size());
    }

    @Test
    public void testGetAllClientsEmpty() throws ApiException {
        ClientListData clients = clientDto.getAllClients(0, 10);
        assertTrue(clients.getClientDataList().isEmpty());
    }
} 