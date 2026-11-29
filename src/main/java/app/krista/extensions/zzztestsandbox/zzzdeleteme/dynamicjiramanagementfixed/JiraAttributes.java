package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed;

import app.krista.extension.executor.Invoker;
import app.krista.extension.request.RoutingInfo;
import app.krista.extension.request.protos.http.HttpProtocol;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.authentication.CallbackUrls;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.authentication.JiraApi20;
import com.github.scribejava.core.builder.ServiceBuilder;
import com.github.scribejava.core.oauth.OAuth20Service;
import org.jvnet.hk2.annotations.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Connection configuration for the three admin-selectable auth modes this extension supports
 * (user confirmed "api-key,oauth2-client-credentials,oauth2-interactive"): a pasted Jira API token
 * (email + token, Basic auth under the hood), OAuth 2.0 three-legged (interactive sign-in), and
 * OAuth 2.0 client-credentials (service account). The Setup tab's Auth Mode @Field.PickOne picks
 * which of the remaining fields apply — see authentication-patterns.md's "more than one mechanism"
 * guidance and the servicenow Oauth/BasicAuth reference it cites.
 */
@Service
public class JiraAttributes {

    private static final Logger LOG = LoggerFactory.getLogger(JiraAttributes.class);

    public static final String AUTH_MODE = "Auth Mode";
    public static final String HOST_URL = "Jira Site URL";
    public static final String ACCOUNT_EMAIL = "Account Email";
    public static final String API_TOKEN = "API Token";
    public static final String CLIENT_ID = "OAuth Client Id";
    public static final String CLIENT_SECRET = "OAuth Client Secret";

    public static final String AUTH_MODE_API_TOKEN = "API Token";
    public static final String AUTH_MODE_OAUTH_INTERACTIVE = "OAuth 2.0 (Interactive)";
    public static final String AUTH_MODE_OAUTH_CLIENT_CREDENTIALS = "OAuth 2.0 (Client Credentials)";

    /** JAX-RS @ApplicationPath for the OAuth callback resource — kept in one place with CallbackUrls. */
    public static final String APPLICATION_PATH = "jiraauth";

    private String authMode;
    private String hostUrl;
    private String accountEmail;
    private String apiToken;
    private String clientId;
    private String clientSecret;
    private String routingUrl;

    @Inject
    public JiraAttributes(Invoker invoker) {
        this.routingUrl = invoker.getRoutingInfo().getRoutingURL(HttpProtocol.PROTOCOL_NAME, RoutingInfo.Type.APPLIANCE);
        update(invoker.getAttributes());
    }

    /** Used by JiraAttributeStore to rebuild a deserialized instance (no live Invoker available). */
    public JiraAttributes(Map<String, Object> attributes, String routingUrl) {
        this.routingUrl = routingUrl;
        update(attributes);
    }

    public static JiraAttributes create(Invoker invoker, Map<String, Object> attributes) {
        JiraAttributes result = new JiraAttributes(invoker);
        result.update(attributes);
        return result;
    }

    public void update(Map<String, Object> attributes) {
        this.authMode = getString(attributes, AUTH_MODE, AUTH_MODE_API_TOKEN);
        this.hostUrl = normalizeHostUrl(getString(attributes, HOST_URL, ""));
        this.accountEmail = getString(attributes, ACCOUNT_EMAIL, "");
        this.apiToken = getString(attributes, API_TOKEN, "");
        this.clientId = getString(attributes, CLIENT_ID, "");
        this.clientSecret = getString(attributes, CLIENT_SECRET, "");
        LOG.info("Jira attributes updated - mode: {}, host: {}", authMode, hostUrl);
    }

    private static String normalizeHostUrl(String url) {
        if (url == null) return "";
        String trimmed = url.trim();
        while (trimmed.endsWith("/")) trimmed = trimmed.substring(0, trimmed.length() - 1);
        return trimmed;
    }

    private String getString(Map<String, Object> attributes, String key, String defaultValue) {
        Object value = attributes == null ? null : attributes.get(key);
        return value != null ? value.toString() : defaultValue;
    }

    public String getAuthMode() { return authMode; }
    public String getHostUrl() { return hostUrl; }
    public String getAccountEmail() { return accountEmail; }
    public String getApiToken() { return apiToken; }
    public String getClientId() { return clientId; }
    public String getClientSecret() { return clientSecret; }
    public String getRoutingUrl() { return routingUrl; }

    public boolean isApiTokenMode() { return AUTH_MODE_API_TOKEN.equals(authMode); }
    public boolean isOAuthInteractiveMode() { return AUTH_MODE_OAUTH_INTERACTIVE.equals(authMode); }
    public boolean isClientCredentialsMode() { return AUTH_MODE_OAUTH_CLIENT_CREDENTIALS.equals(authMode); }

    public String getCallbackUrl() {
        return CallbackUrls.callbackUrl(routingUrl, null, APPLICATION_PATH);
    }

    /** ScribeJava OAuth20Service for the interactive (3LO) and client-credentials (2LO) token exchanges. */
    public OAuth20Service getOAuth20Service() {
        return new ServiceBuilder(clientId)
                .apiSecret(clientSecret)
                .defaultScope("read:jira-user read:jira-work write:jira-work manage:jira-project offline_access")
                .callback(getCallbackUrl())
                .build(new JiraApi20());
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put(AUTH_MODE, authMode);
        map.put(HOST_URL, hostUrl);
        map.put(ACCOUNT_EMAIL, accountEmail);
        map.put(API_TOKEN, apiToken);
        map.put(CLIENT_ID, clientId);
        map.put(CLIENT_SECRET, clientSecret);
        return map;
    }

    /** Fail-fast validation called from VALIDATE_ATTRIBUTES — mode-specific required fields only. */
    public void validate() {
        if (authMode == null || authMode.isBlank()) {
            throw new IllegalArgumentException(AUTH_MODE + " is required. Choose API Token, "
                    + "OAuth 2.0 (Interactive), or OAuth 2.0 (Client Credentials).");
        }
        if (isApiTokenMode()) {
            requireNonBlank(hostUrl, HOST_URL);
            requireNonBlank(accountEmail, ACCOUNT_EMAIL);
            requireNonBlank(apiToken, API_TOKEN);
            if (!hostUrl.startsWith("https://") && !hostUrl.startsWith("http://")) {
                throw new IllegalArgumentException(HOST_URL + " must start with https:// (your Jira "
                        + "Cloud site URL, e.g. https://yourcompany.atlassian.net).");
            }
        } else {
            requireNonBlank(clientId, CLIENT_ID);
            requireNonBlank(clientSecret, CLIENT_SECRET);
        }
    }

    private void requireNonBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required for the selected Auth Mode.");
        }
    }
}
