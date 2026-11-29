package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.integration;

import app.krista.extension.executor.Invoker;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.JiraAttributes;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.util.Base64;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class JiraApiClientTest {

    private MockWebServer server;

    @BeforeEach
    void setUp() throws IOException {
        server = new MockWebServer();
        server.start();
    }

    @AfterEach
    void tearDown() throws IOException {
        server.shutdown();
    }

    private JiraApiClient clientForApiTokenMode() {
        Map<String, Object> attrs = Map.of(
                JiraAttributes.AUTH_MODE, JiraAttributes.AUTH_MODE_API_TOKEN,
                JiraAttributes.HOST_URL, server.url("/").toString(),
                JiraAttributes.ACCOUNT_EMAIL, "user@example.com",
                JiraAttributes.API_TOKEN, "secret-token");
        JiraAttributes attributes = new JiraAttributes(attrs, "https://routing.example.com/extension/api/inv-1");
        Invoker invoker = Mockito.mock(Invoker.class);
        when(invoker.getInvokerId()).thenReturn("test-invoker");
        JiraTokenStore tokenStore = new JiraTokenStore(Mockito.mock(app.krista.extensions.util.KeyValueStore.class));
        return new JiraApiClient(attributes, tokenStore, invoker);
    }

    @Test
    void getObject_sendsBasicAuthHeaderForApiTokenMode() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(200).setBody("{\"accountId\":\"acc-1\"}"));
        JiraApiClient client = clientForApiTokenMode();

        client.getObject("/myself");

        RecordedRequest recorded = server.takeRequest();
        String expectedAuth = "Basic " + Base64.getEncoder().encodeToString("user@example.com:secret-token".getBytes());
        assertEquals(expectedAuth, recorded.getHeader("Authorization"));
        assertTrue(recorded.getPath().endsWith("/rest/api/3/myself"));
    }

    @Test
    void getObject_mapsNotFoundToIllegalArgumentException() {
        server.enqueue(new MockResponse().setResponseCode(404).setBody("{\"errorMessages\":[\"Issue does not exist\"]}"));
        JiraApiClient client = clientForApiTokenMode();
        assertThrows(IllegalArgumentException.class, () -> client.getObject("/issue/NOPE-1"));
    }

    @Test
    void getObject_mapsUnauthorizedToSecurityException() {
        server.enqueue(new MockResponse().setResponseCode(401).setBody("{}"));
        JiraApiClient client = clientForApiTokenMode();
        assertThrows(SecurityException.class, () -> client.getObject("/myself"));
    }

    @Test
    void getObject_mapsRateLimitToIOException() {
        server.enqueue(new MockResponse().setResponseCode(429));
        JiraApiClient client = clientForApiTokenMode();
        assertThrows(IOException.class, () -> client.getObject("/myself"));
    }

    @Test
    void put_returns204StatusCodeWithoutParsingBody() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(204));
        JiraApiClient client = clientForApiTokenMode();
        int status = client.put("/issue/KE-1", new com.google.gson.JsonObject());
        assertEquals(204, status);
    }

    @Test
    void getObject_mapsConflictToIllegalStateException() {
        server.enqueue(new MockResponse().setResponseCode(409).setBody("{}"));
        JiraApiClient client = clientForApiTokenMode();
        assertThrows(IllegalStateException.class, () -> client.getObject("/issue/KE-1"));
    }
}
