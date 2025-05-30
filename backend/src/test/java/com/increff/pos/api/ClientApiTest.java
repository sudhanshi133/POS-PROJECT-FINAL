package com.increff.pos.api;

import com.increff.pos.AbstractTest;
import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.pojo.ClientPojo;
import org.junit.Before;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import static org.junit.Assert.*;

public class ClientApiTest extends AbstractTest {

    @Autowired
    private ClientApi clientApi;

    @PersistenceContext
    private EntityManager em;

    @Before
    public void setup() throws ApiException {
        em.createQuery("DELETE FROM ClientPojo").executeUpdate();
        em.flush();
    }

    // Removed ID from parameters, no manual ID setting
    public ClientPojo createClientPojo(String name) {
        ClientPojo client = new ClientPojo();
        client.setClientName(name);
        return client;
    }

    @Test
    public void testInsertClient() throws ApiException {
        ClientPojo client = createClientPojo("testclient");
        clientApi.insertClient(client);
        List<ClientPojo> clients = clientApi.getAllClients();
        assertEquals(1, clients.size());
    }

    @Test(expected = ApiException.class)
    public void testInsertClientDuplicateName() throws ApiException {
        ClientPojo client1 = createClientPojo("testclient");
        ClientPojo client2 = createClientPojo("testclient");
        clientApi.insertClient(client1);
        clientApi.insertClient(client2);
    }

    @Test(expected = ApiException.class)
    public void testInsertClientNullInsert() throws ApiException {
        clientApi.insertClient(null);
    }

    @Test
    public void testGetClientByNameSuccess() throws ApiException {
        ClientPojo client = createClientPojo("testclient");
        clientApi.insertClient(client);
        ClientPojo retrieved = clientApi.getClientByName("testclient");
        assertNotNull(retrieved);
        assertEquals("testclient", retrieved.getClientName());
    }

    @Test
    public void testGetClientByName() throws ApiException {
        ClientPojo retrieved = clientApi.getClientByName("nonexistent");
        assertNull(retrieved);
    }

    @Test
    public void testGetClientByIdSuccess() throws ApiException {
        ClientPojo client = createClientPojo("testclient");
        clientApi.insertClient(client);
        ClientPojo savedClient = clientApi.getClientByName("testclient");
        ClientPojo retrieved = clientApi.getClientById(savedClient.getClientId());
        assertNotNull(retrieved);
        assertEquals("testclient", retrieved.getClientName());
    }

    @Test
    public void testUpdateClient() throws ApiException {
        ClientPojo client = createClientPojo("testclient");
        clientApi.insertClient(client);
        ClientPojo savedClient = clientApi.getClientByName("testclient");
        ClientPojo updatedClient = createClientPojo("updatedclient");
        clientApi.updateClient(savedClient.getClientName(), updatedClient);
        ClientPojo retrieved = clientApi.getClientById(savedClient.getClientId());
        assertEquals("updatedclient", retrieved.getClientName());
    }

    @Test(expected = ApiException.class)
    public void testUpdateClientDuplicateName() throws ApiException {
        ClientPojo client1 = createClientPojo("client1");
        ClientPojo client2 = createClientPojo("client2");
        clientApi.insertClient(client1);
        clientApi.insertClient(client2);
        ClientPojo savedClient1 = clientApi.getClientByName("client1");
        ClientPojo updatedClient = createClientPojo("client2");
        clientApi.updateClient(savedClient1.getClientName(), updatedClient);
    }

    @Test
    public void testGetAllClientPagination() throws ApiException {
        clientApi.insertClient(createClientPojo("client1"));
        clientApi.insertClient(createClientPojo("client2"));
        clientApi.insertClient(createClientPojo("client3"));
        em.flush();
        List<ClientPojo> firstPage = clientApi.getAllClients(0, 2);
        assertEquals(2, firstPage.size());
    }


    @Test
    public void testGetAllClients() throws ApiException {
        List<ClientPojo> clients = clientApi.getAllClients();
        assertTrue(clients.isEmpty());
    }
}
