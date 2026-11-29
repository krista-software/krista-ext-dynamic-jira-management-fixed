package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.authentication;

import app.krista.extension.authorization.MustAuthenticateException;
import app.krista.extension.authorization.MustAuthorizeException;
import app.krista.extension.authorization.RequestAuthenticator;
import app.krista.extension.request.ProtoRequest;
import app.krista.extension.request.ProtoResponse;
import app.krista.extension.request.protos.http.HttpRequest;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.JiraAttributes;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.integration.JiraAttributeStore;
import app.krista.ksdk.context.AuthorizationContext;
import app.krista.model.field.NamedField;
import app.krista.model.field.NamedValuedField;
import com.github.scribejava.core.oauth.OAuth20Service;

import javax.ws.rs.core.MultivaluedMap;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Hybrid request authenticator for the three admin-selectable auth modes (Pattern A/C combined, per
 * the user's confirmed "api-key,oauth2-client-credentials,oauth2-interactive" answer — this is NOT a
 * Microsoft product so Pattern D never applies regardless).
 *
 * For API Token / OAuth Client Credentials mode the invoker itself is the authenticated account — no
 * browser round-trip, same shape as the simple TokenAuthenticator pattern. For OAuth Interactive mode
 * this is a verbatim-adapted port of the Gmail extension's GmailRequestAuthenticator (Pattern C): the
 * goal is only to return the current user's account id (from `state` on the callback) and to build
 * the authorize URL — no custom state format, pending-auth registry, or reflective parsing invented.
 *
 * Built with plain `new` inside the main @Extension class's constructor — NOT @Service/@Inject on its
 * own constructor. HK2 cannot bind a bare String (invokerId/routingUrl) in any context in this
 * container; getting this wrong blanks every custom tab, not just auth (Trap 0.6).
 */
public class JiraRequestAuthenticator implements RequestAuthenticator {

    /** Router-relative callback path: "/<@ApplicationPath>/callback". */
    static final String CALLBACK_PATH = "/" + JiraAttributes.APPLICATION_PATH + "/callback";

    private static final String STATE = "state";
    private static final String HASH = "#";
    private static final String AUTH_CONTEXT_ID = "authContextId";
    private static final String AUTHORIZE_URL_EXTRA_PARAMS = "&prompt=consent&response_type=code";
    private static final String FAILED_TO_AUTHENTICATE_USER = "Failed to authenticate user ";
    private static final String FAILED_TO_GET_AUTHORIZE_RESPONSE = "Failed to get authorize response ";

    private final JiraAttributeStore attributeStore;
    private final JiraAttributes attributes;
    private final String invokerId;
    private final AuthorizationContext context;

    public JiraRequestAuthenticator(JiraAttributeStore attributeStore, JiraAttributes attributes,
                                     String invokerId, AuthorizationContext context) {
        this.attributeStore = attributeStore;
        this.attributes = attributes;
        this.invokerId = invokerId;
        this.context = context;
    }

    @Override
    public String getScheme() {
        return null;
    }

    @Override
    public Set<String> getSupportedProtocols() {
        return Set.of("http");
    }

    /**
     * Returns the authenticated (current user) account id for the incoming request.
     * - OAuth callback: the user id is the first segment of the `state` query parameter.
     * - Any other inbound path (API Token / Client Credentials modes never reach this resource at
     *   all): the invoker itself is the authenticated account.
     */
    @Override
    public String getAuthenticatedAccountId(ProtoRequest protoRequest) {
        try {
            HttpRequest httpRequest = (HttpRequest) protoRequest;
            String path = httpRequest.getUri().getPath();
            if (path.equals(CALLBACK_PATH)) {
                httpRequest.bufferBody();
                MultivaluedMap<String, String> queryParameters = httpRequest.getQueryParameters();
                String state = String.valueOf(queryParameters.get(STATE).getFirst());
                String[] parts = state.split(HASH);
                return parts[0];
            }
            return invokerId;
        } catch (IOException cause) {
            throw new RuntimeException(FAILED_TO_AUTHENTICATE_USER + cause.getMessage(), cause.getCause());
        }
    }

    @Override
    public boolean setServiceAuthorization(String s) {
        return false;
    }

    @Override
    public Map<String, NamedField> getAttributeFields() {
        return Map.of();
    }

    @Override
    public ProtoResponse getMustAuthenticateResponse(MustAuthenticateException cause, ProtoRequest request) {
        return null;
    }

    @Override
    public AuthorizationResponse getMustAuthenticateResponse(MustAuthenticateException cause) {
        return null;
    }

    @Override
    public ProtoResponse getMustAuthorizeResponse(MustAuthorizeException cause, ProtoRequest request) {
        return null;
    }

    /**
     * Builds the Atlassian authorize URL for OAuth Interactive mode. API Token / Client Credentials
     * modes never throw MustAuthorizeException from business logic (their credentials are either
     * present and valid or fail with a normal error response), so this path is effectively unreachable
     * for them — the no-op response below is a safe fallback, never actually exercised.
     */
    @Override
    public AuthorizationResponse getMustAuthorizeResponse(MustAuthorizeException cause) {
        if (!attributes.isOAuthInteractiveMode()) {
            return new AuthorizationResponse(null, List.of());
        }
        try {
            String userId = (String) cause.getDetails().getFirst().getValue();
            Optional<NamedValuedField> authContextIdField = cause.getDetails().stream()
                    .filter(f -> Objects.equals(f.getName(), AUTH_CONTEXT_ID)).findFirst();

            JiraAttributes effectiveAttributes;
            String state;
            if (authContextIdField.isPresent()) {
                String authContextId = (String) authContextIdField.get().getValue();
                effectiveAttributes = attributeStore.load(authContextId);
                state = userId + HASH + authContextId;
            } else {
                effectiveAttributes = attributes;
                state = userId;
            }

            OAuth20Service oAuth20Service = effectiveAttributes.getOAuth20Service();
            String url = oAuth20Service.getAuthorizationUrl(state);
            return new AuthorizationResponse(url + AUTHORIZE_URL_EXTRA_PARAMS, List.of());
        } catch (RuntimeException runtimeException) {
            throw new RuntimeException(FAILED_TO_GET_AUTHORIZE_RESPONSE, runtimeException);
        }
    }
}
