package com.smartresto.personal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.smartresto.personal.network.HttpClient;

import org.junit.Test;

public class AuthenticationUnitTest {

    @Test
    public void testHttpClientBaseUrlConfiguration() {
        HttpClient client = HttpClient.getInstance();
        assertNotNull(client.getBaseUrl());
        client.setBaseUrl("https://api.smartresto.io");
        assertEquals("https://api.smartresto.io", client.getBaseUrl());
    }

    @Test
    public void testLoginStringPayloadFormatting() {
        String username = "owner@resto.io";
        String password = "Pass1234";
        String jsonPayload = String.format("{\"username\":\"%s\",\"password\":\"%s\"}", username, password);

        assertTrue(jsonPayload.contains("owner@resto.io"));
        assertTrue(jsonPayload.contains("Pass1234"));
    }

    @Test
    public void testDevicePairingStringPayloadFormatting() {
        String deviceName = "POS Terminal 1";
        String jsonPayload = String.format("{\"deviceName\":\"%s\"}", deviceName);

        assertTrue(jsonPayload.contains("POS Terminal 1"));
    }

    @Test
    public void testHttpResponseObject() {
        HttpClient.HttpResponse resp = new HttpClient.HttpResponse(200, null, "{\"status\":\"SUCCESS\"}");

        assertEquals(200, resp.statusCode);
        assertEquals("{\"status\":\"SUCCESS\"}", resp.rawBody);
    }

    @Test
    public void testHttpExceptionStatusCode() {
        HttpClient.HttpException ex = new HttpClient.HttpException(401, "Unauthorized");
        assertEquals(401, ex.statusCode);
        assertEquals("Unauthorized", ex.getMessage());
    }
}