package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.integration;

import app.krista.extension.authorization.MustAuthorizeException;
import app.krista.extension.executor.Invoker;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.JiraAttributes;
import app.krista.model.field.NamedValuedField;
import com.github.scribejava.core.model.OAuth2AccessToken;
import com.github.scribejava.core.oauth.OAuth20Service;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import okhttp3.FormBody;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.jvnet.hk2.annotations.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

/**
 * HTTP client for the Jira Cloud REST API v3. One shared OkHttpClient; auth header + base URL are
 * resolved per the connection's Auth Mode (API Token / OAuth Interactive / OAuth Client Credentials)
 * on every call, since a single extension instance may switch modes if an admin reconfigures it.
 *
 * Error mapping (compact idiom): 401/403 -> SecurityException, 404/422 -> IllegalArgumentException,
 * 409 -> IllegalStateException, 429/5xx -> IOException. MustAuthorizeException is thrown directly
 * (never via the HTTP error path) when OAuth Interactive mode has no usable token yet.
 */
@Service
public class JiraApiClient {

    private static final Logger LOG = LoggerFactory.getLogger(JiraApiClient.class);
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private static final String ACCESSIBLE_RESOURCES_URL = "https://api.atlassian.com/oauth/token/accessible-resources";
    private static final String CLIENT_CREDENTIALS_TOKEN_URL = "https://auth.atlassian.com/oauth/token";
    /** Refresh this many ms before actual expiry to avoid racing a request against a borderline-valid token. */
    private static final long EXPIRY_SAFETY_MARGIN_MS = 30_000L;

    private static final OkHttpClient HTTP = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build();

    private final JiraAttributes attributes;
    private final JiraTokenStore tokenStore;
    private final String invokerId;

    @Inject
    public JiraApiClient(JiraAttributes attributes, JiraTokenStore tokenStore, Invoker invoker) {
        this.attributes = attributes;
        this.tokenStore = tokenStore;
        this.invokerId = invoker.getInvokerId();
    }

    // =====================================================================================
    // verbs
    // =====================================================================================

    public JsonObject getObject(String path) throws IOException {
        return asObject(execute(new Request.Builder().url(resolveBaseUrl() + path).get().build()));
    }

    public JsonArray getArray(String path) throws IOException {
        return asArray(execute(new Request.Builder().url(resolveBaseUrl() + path).get().build()));
    }

    public JsonObject postObject(String path, JsonObject body) throws IOException {
        return asObject(execute(new Request.Builder().url(resolveBaseUrl() + path)
                .post(RequestBody.create(body.toString(), JSON)).build()));
    }

    /** POST that returns no body (204) — returns the status code. */
    public int postNoContent(String path, JsonObject body) throws IOException {
        try (Response r = execute(new Request.Builder().url(resolveBaseUrl() + path)
                .post(RequestBody.create(body.toString(), JSON)).build())) {
            return r.code();
        }
    }

    /** PUT — most Jira update endpoints return 204 No Content. */
    public int put(String path, JsonObject body) throws IOException {
        try (Response r = execute(new Request.Builder().url(resolveBaseUrl() + path)
                .put(RequestBody.create(body.toString(), JSON)).build())) {
            return r.code();
        }
    }

    public int delete(String path) throws IOException {
        try (Response r = execute(new Request.Builder().url(resolveBaseUrl() + path).delete().build())) {
            return r.code();
        }
    }

    // =====================================================================================
    // execute + auth + error mapping
    // =====================================================================================

    private Response execute(Request request) throws IOException {
        Request authed = request.newBuilder()
                .addHeader("Authorization", resolveAuthHeader())
                .addHeader("Accept", "application/json")
                .build();
        LOG.info("Jira API {} {}", authed.method(), authed.url());
        Response response = HTTP.newCall(authed).execute();
        if (!response.isSuccessful()) {
            handleErrorResponse(response);
        }
        return response;
    }

    private JsonObject asObject(Response response) throws IOException {
        try (response) {
            String body = response.body() != null ? response.body().string() : "{}";
            if (body.isBlank()) return new JsonObject();
            return JsonParser.parseString(body).getAsJsonObject();
        }
    }

    private JsonArray asArray(Response response) throws IOException {
        try (response) {
            String body = response.body() != null ? response.body().string() : "[]";
            if (body.isBlank()) return new JsonArray();
            return JsonParser.parseString(body).getAsJsonArray();
        }
    }

    private void handleErrorResponse(Response response) throws IOException {
        int code = response.code();
        String rawBody = response.body() != null ? response.body().string() : "";
        String apiMsg = extractMessage(rawBody);
        LOG.error("Jira API error: {} {} -> HTTP {} | message='{}'",
                response.request().method(), response.request().url(), code, apiMsg);
        response.close();
        switch (code) {
            case 401 -> throw new SecurityException(withDetail("Jira rejected the credentials. Verify the "
                    + "Setup tab configuration (or re-authorize via Test Connection) and try again.", apiMsg));
            case 403 -> throw new SecurityException(withDetail("Permission denied by Jira. The connected "
                    + "account does not have the permission this action requires.", apiMsg));
            case 404 -> throw new IllegalArgumentException(withDetail("Jira could not find the requested "
                    + "project, issue, or resource. Verify the key/id and try again.", apiMsg));
            case 400, 422 -> throw new IllegalArgumentException(withDetail("Jira rejected one or more field "
                    + "values.", apiMsg));
            case 409 -> throw new IllegalStateException(withDetail("Jira reports a conflict — the resource "
                    + "may have changed since it was last read.", apiMsg));
            case 429 -> throw new IOException("Jira rate limit exceeded. Retry after a short delay.");
            default -> throw new IOException("Jira API error (" + code + "): " + apiMsg);
        }
    }

    private static String withDetail(String friendly, String api) {
        return (api == null || api.isBlank()) ? friendly : friendly + " (" + api + ")";
    }

    private static String extractMessage(String body) {
        try {
            JsonObject o = JsonParser.parseString(body).getAsJsonObject();
            if (o.has("errorMessages") && o.get("errorMessages").isJsonArray() && !o.getAsJsonArray("errorMessages").isEmpty()) {
                return o.getAsJsonArray("errorMessages").get(0).getAsString();
            }
            if (o.has("errors") && o.get("errors").isJsonObject()) {
                JsonObject errors = o.getAsJsonObject("errors");
                if (!errors.entrySet().isEmpty()) {
                    var first = errors.entrySet().iterator().next();
                    return first.getKey() + ": " + first.getValue().getAsString();
                }
            }
            if (o.has("message")) return o.get("message").getAsString();
        } catch (Exception ignored) {
            // fall through to raw body below
        }
        return body.length() > 300 ? body.substring(0, 300) : body;
    }

    // =====================================================================================
    // base URL + auth header resolution per Auth Mode
    // =====================================================================================

    private String resolveBaseUrl() throws IOException {
        if (attributes.isApiTokenMode()) {
            return attributes.getHostUrl() + "/rest/api/3";
        }
        if (attributes.isOAuthInteractiveMode()) {
            JiraTokenStore.StoredToken token = requireInteractiveToken();
            return "https://api.atlassian.com/ex/jira/" + token.cloudId + "/rest/api/3";
        }
        // Client Credentials (2LO)
        String cloudId = clientCredentialsCloudId(acquireClientCredentialsAccessToken());
        return "https://api.atlassian.com/ex/jira/" + cloudId + "/rest/api/3";
    }

    private String resolveAuthHeader() throws IOException {
        if (attributes.isApiTokenMode()) {
            String creds = attributes.getAccountEmail() + ":" + attributes.getApiToken();
            return "Basic " + Base64.getEncoder().encodeToString(creds.getBytes(StandardCharsets.UTF_8));
        }
        if (attributes.isOAuthInteractiveMode()) {
            return "Bearer " + requireInteractiveToken().accessToken;
        }
        return "Bearer " + acquireClientCredentialsAccessToken();
    }

    /**
     * Loads the stored interactive token, refreshing it if past expiry. Throws MustAuthorizeException
     * (never swallowed — must propagate through every catalog request's audited() wrapper) when no
     * token has ever been obtained, so the platform drives the sign-in flow.
     */
    private JiraTokenStore.StoredToken requireInteractiveToken() throws IOException {
        JiraTokenStore.StoredToken stored = tokenStore.load(invokerId);
        if (stored == null || stored.refreshToken == null) {
            throw new MustAuthorizeException("Jira authorization required. Please sign in via Test Connection "
                    + "or the next catalog request.",
                    List.of(new NamedValuedField("userId", "Text", invokerId, Map.of(), Map.of())));
        }
        if (System.currentTimeMillis() < stored.expiresAtEpochMs - EXPIRY_SAFETY_MARGIN_MS) {
            return stored;
        }
        return refreshInteractiveToken(stored);
    }

    private JiraTokenStore.StoredToken refreshInteractiveToken(JiraTokenStore.StoredToken stored) throws IOException {
        try {
            OAuth20Service service = attributes.getOAuth20Service();
            OAuth2AccessToken refreshed = service.refreshAccessToken(stored.refreshToken);
            JiraTokenStore.StoredToken updated = new JiraTokenStore.StoredToken();
            updated.accessToken = refreshed.getAccessToken();
            updated.refreshToken = refreshed.getRefreshToken() != null ? refreshed.getRefreshToken() : stored.refreshToken;
            updated.expiresAtEpochMs = System.currentTimeMillis()
                    + (refreshed.getExpiresIn() != null ? refreshed.getExpiresIn() * 1000L : 3600_000L);
            updated.cloudId = stored.cloudId;
            tokenStore.save(invokerId, updated);
            return updated;
        } catch (Exception e) {
            LOG.error("Failed to refresh Jira OAuth token for invoker {}", invokerId, e);
            throw new MustAuthorizeException("The stored Jira authorization has expired and could not be "
                    + "refreshed. Please sign in again.",
                    List.of(new NamedValuedField("userId", "Text", invokerId, Map.of(), Map.of())));
        }
    }

    /** Acquires a fresh client-credentials (2LO) access token. Not cached across requests — see class note. */
    private String acquireClientCredentialsAccessToken() throws IOException {
        RequestBody body = new FormBody.Builder()
                .add("grant_type", "client_credentials")
                .add("client_id", attributes.getClientId())
                .add("client_secret", attributes.getClientSecret())
                .build();
        Request request = new Request.Builder().url(CLIENT_CREDENTIALS_TOKEN_URL).post(body).build();
        try (Response response = HTTP.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                throw new SecurityException("Could not acquire a Jira client-credentials token. Verify the "
                        + "OAuth Client Id/Secret and that this app is configured for server-to-server access.");
            }
            JsonObject json = JsonParser.parseString(response.body().string()).getAsJsonObject();
            return json.get("access_token").getAsString();
        }
    }

    private String clientCredentialsCloudId(String accessToken) throws IOException {
        Request request = new Request.Builder()
                .url(ACCESSIBLE_RESOURCES_URL)
                .header("Authorization", "Bearer " + accessToken)
                .header("Accept", "application/json")
                .get().build();
        try (Response response = HTTP.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                throw new SecurityException("Could not resolve the authorized Jira site for this client-credentials token.");
            }
            JsonArray resources = JsonParser.parseString(response.body().string()).getAsJsonArray();
            if (resources.isEmpty()) {
                throw new IllegalStateException("No Jira site is accessible to this OAuth app.");
            }
            return resources.get(0).getAsJsonObject().get("id").getAsString();
        }
    }
}
