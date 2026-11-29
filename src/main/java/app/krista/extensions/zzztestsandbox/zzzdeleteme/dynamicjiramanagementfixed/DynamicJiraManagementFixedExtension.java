package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed;

import app.krista.extension.authorization.RequestAuthenticator;
import app.krista.extension.executor.Invoker;
import app.krista.extension.impl.anno.ChangeLog;
import app.krista.extension.impl.anno.Extension;
import app.krista.extension.impl.anno.Field;
import app.krista.extension.impl.anno.InvokerRequest;
import app.krista.extension.impl.anno.Java;
import app.krista.extension.impl.anno.StaticResource;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.authentication.JiraRequestAuthenticator;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.integration.JiraApiClient;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.integration.JiraAttributeStore;
import app.krista.ksdk.context.AuthorizationContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import java.io.IOException;
import java.util.Map;

/**
 * Dynamic Jira Project Management extension entry point. Jira projects are dynamic (different
 * schemas, issue types, custom fields per project) so this extension discovers each project + issue
 * type's real field schema from Jira at the moment a ticket is created or edited, rather than using a
 * single fixed ticket form — see the Schema Discovery / Issue Types & Schema areas.
 */
@Field.PickOne(name = JiraAttributes.AUTH_MODE,
        values = {JiraAttributes.AUTH_MODE_API_TOKEN, JiraAttributes.AUTH_MODE_OAUTH_INTERACTIVE,
                JiraAttributes.AUTH_MODE_OAUTH_CLIENT_CREDENTIALS},
        required = true, attributes = {}, options = {})
@Field.Text(value = JiraAttributes.HOST_URL, required = false,
        description = "Your Jira Cloud site URL, e.g. https://yourcompany.atlassian.net. Required for API Token mode.")
@Field.Text(value = JiraAttributes.ACCOUNT_EMAIL, required = false,
        description = "The Atlassian account email the API Token belongs to. Required for API Token mode.")
@Field.Text(value = JiraAttributes.API_TOKEN, isSecured = true, required = false,
        description = "An Atlassian API token (id.atlassian.com/manage-profile/security/api-tokens). Required for API Token mode.")
@Field.Text(value = JiraAttributes.CLIENT_ID, required = false,
        description = "OAuth 2.0 client id from the Atlassian Developer Console app. Required for either OAuth mode.")
@Field.Text(value = JiraAttributes.CLIENT_SECRET, isSecured = true, required = false,
        description = "OAuth 2.0 client secret from the Atlassian Developer Console app. Required for either OAuth mode.")
@Extension(name = "Dynamic Jira Management-Fixed", version = "1.0.0",
        description = "Discover each Jira project's real field schema and manage tickets dynamically — "
                + "create, update, comment, transition, assign, and search across any project and issue type.")
@StaticResource(path = "docs", file = "docs")
@Java(version = Java.Version.JAVA_21)
@ChangeLog(file = "docs/pages/release-notes.md")
public final class DynamicJiraManagementFixedExtension {

    private static final Logger LOG = LoggerFactory.getLogger(DynamicJiraManagementFixedExtension.class);

    private final Invoker invoker;
    private final JiraAttributes attributes;
    private final JiraApiClient apiClient;
    private final JiraRequestAuthenticator requestAuthenticator;

    @Inject
    public DynamicJiraManagementFixedExtension(Invoker invoker, JiraAttributes attributes, JiraApiClient apiClient,
                                                JiraAttributeStore attributeStore, AuthorizationContext authorizationContext) {
        this.invoker = invoker;
        this.attributes = attributes;
        this.apiClient = apiClient;
        // Built with plain `new` — NOT @Service/@Inject on its own constructor. HK2 cannot bind a bare
        // String (invokerId) in any context in this container; getting this wrong blanks every custom
        // tab, not just auth, because getCustomTabs() must construct this whole class first.
        this.requestAuthenticator = new JiraRequestAuthenticator(attributeStore, attributes,
                invoker.getInvokerId(), authorizationContext);
    }

    /** Setup-tab tabs. Only Documentation — patterns A/B/C use the standard Setup tab, no custom tab. */
    @InvokerRequest(InvokerRequest.Type.CUSTOM_TABS)
    public Map<String, String> customTabs() {
        return Map.of("Documentation", "static/docs");
    }

    /** Validate configuration before it is saved. Throw to reject. */
    @InvokerRequest(InvokerRequest.Type.VALIDATE_ATTRIBUTES)
    public void validateAttributes(Map<String, Object> connectionAttributes) {
        JiraAttributes candidate = JiraAttributes.create(invoker, connectionAttributes);
        candidate.validate();
    }

    /** Setup-tab Test Connection button — checks the already-saved configuration. */
    @InvokerRequest(InvokerRequest.Type.TEST_CONNECTION)
    public void testConnection() throws IOException {
        attributes.validate();
        apiClient.getObject("/myself");
        LOG.info("Jira test connection succeeded for invoker {}", invoker.getInvokerId());
    }

    /** React to Setup-tab configuration changes. */
    @InvokerRequest(InvokerRequest.Type.INVOKER_UPDATED)
    public void attributesUpdated(Map<String, Object> oldAttributes, Map<String, Object> newAttributes) {
        attributes.update(newAttributes);
    }

    /** Registers the authenticator so OAuth Interactive mode can drive the sign-in popup. */
    @InvokerRequest(InvokerRequest.Type.AUTHENTICATOR)
    public RequestAuthenticator getRequestAuthenticator() {
        return requestAuthenticator;
    }
}
