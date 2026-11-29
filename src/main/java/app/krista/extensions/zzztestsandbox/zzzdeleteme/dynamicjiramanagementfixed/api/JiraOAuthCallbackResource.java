package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.api;

import app.krista.extension.executor.Invoker;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.JiraAttributes;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.integration.JiraAttributeStore;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.integration.JiraTokenStore;
import app.krista.ksdk.authentication.AuthorizationListener;
import com.github.scribejava.core.model.OAuth2AccessToken;
import com.github.scribejava.core.oauth.OAuth20Service;
import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

/**
 * OAuth 2.0 (3LO) callback for OAuth Interactive mode. Full route:
 * rest/{@value JiraAttributes#APPLICATION_PATH}/callback (see CallbackUrls).
 *
 * Exchanges the authorization code for an access/refresh token pair, resolves this connection's Jira
 * Cloud id from Atlassian's accessible-resources endpoint, and persists both via JiraTokenStore keyed
 * by invokerId so every subsequent catalog request can load them without a fresh consent round-trip.
 */
@Path("/")
public final class JiraOAuthCallbackResource {

    private static final Logger LOG = LoggerFactory.getLogger(JiraOAuthCallbackResource.class);
    private static final OkHttpClient HTTP = new OkHttpClient.Builder().build();
    private static final String ACCESSIBLE_RESOURCES_URL = "https://api.atlassian.com/oauth/token/accessible-resources";
    private static final String SUCCESS_HTML =
            "<html><body><h3>Jira authorization complete.</h3><p>You may close this window.</p></body></html>";

    private final AuthorizationListener authorizationListener;
    private final JiraAttributeStore attributeStore;
    private final JiraAttributes attributes;
    private final JiraTokenStore tokenStore;
    private final String invokerId;

    @Inject
    public JiraOAuthCallbackResource(AuthorizationListener authorizationListener, JiraAttributeStore attributeStore,
                                      JiraAttributes attributes, JiraTokenStore tokenStore, Invoker invoker) {
        this.authorizationListener = authorizationListener;
        this.attributeStore = attributeStore;
        this.attributes = attributes;
        this.tokenStore = tokenStore;
        this.invokerId = invoker.getInvokerId();
    }

    @GET
    @Path("/callback")
    @Produces(MediaType.TEXT_HTML)
    public javax.ws.rs.core.Response callback(@QueryParam("code") String code, @QueryParam("state") String state) {
        if (code == null || code.isBlank()) {
            return errorResponse("No authorization code received from Atlassian.");
        }
        try {
            JiraAttributes effectiveAttributes = resolveEffectiveAttributes(state);
            OAuth20Service oAuthService = effectiveAttributes.getOAuth20Service();
            OAuth2AccessToken token = oAuthService.getAccessToken(code);

            JiraTokenStore.StoredToken stored = new JiraTokenStore.StoredToken();
            stored.accessToken = token.getAccessToken();
            stored.refreshToken = token.getRefreshToken();
            stored.expiresAtEpochMs = System.currentTimeMillis()
                    + (token.getExpiresIn() != null ? token.getExpiresIn() * 1000L : 3600_000L);
            stored.cloudId = resolveCloudId(token.getAccessToken());
            tokenStore.save(invokerId, stored);

            authorizationListener.authorized();
            LOG.info("Jira OAuth authorization completed for invoker {}", invokerId);
            return javax.ws.rs.core.Response.ok(SUCCESS_HTML).build();
        } catch (Exception e) {
            LOG.error("Jira OAuth callback failed for invoker {}", invokerId, e);
            return errorResponse("Authorization failed: " + e.getMessage());
        }
    }

    private JiraAttributes resolveEffectiveAttributes(String state) {
        if (state == null || state.isBlank() || !state.contains("#")) {
            return attributes;
        }
        String[] parts = state.split("#", 2);
        String authContextId = parts[1];
        JiraAttributes candidate = attributeStore.load(authContextId);
        return candidate != null ? candidate : attributes;
    }

    /** GET accessible-resources, returns the first (only, in practice) authorized site's cloudId. */
    private String resolveCloudId(String accessToken) throws Exception {
        Request request = new Request.Builder()
                .url(ACCESSIBLE_RESOURCES_URL)
                .header("Authorization", "Bearer " + accessToken)
                .header("Accept", "application/json")
                .get().build();
        try (okhttp3.Response response = HTTP.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                throw new IllegalStateException("Could not resolve the authorized Jira site (accessible-resources returned "
                        + response.code() + ").");
            }
            JsonArray resources = JsonParser.parseString(response.body().string()).getAsJsonArray();
            if (resources.isEmpty()) {
                throw new IllegalStateException("No Jira site is accessible to this OAuth app. Grant it access to a site "
                        + "in your Atlassian organization and try again.");
            }
            return resources.get(0).getAsJsonObject().get("id").getAsString();
        }
    }

    private javax.ws.rs.core.Response errorResponse(String message) {
        return javax.ws.rs.core.Response.ok(
                "<html><body><h3>Jira authorization failed.</h3><p>" + escape(message) + "</p></body></html>").build();
    }

    private static String escape(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
