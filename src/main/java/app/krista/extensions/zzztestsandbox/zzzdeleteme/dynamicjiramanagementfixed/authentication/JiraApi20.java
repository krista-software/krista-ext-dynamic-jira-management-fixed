package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.authentication;

import com.github.scribejava.core.builder.api.DefaultApi20;
import com.github.scribejava.core.extractors.OAuth2AccessTokenJsonExtractor;
import com.github.scribejava.core.extractors.TokenExtractor;
import com.github.scribejava.core.model.OAuth2AccessToken;

/** Atlassian's OAuth 2.0 (3LO) endpoints — product-agnostic across Jira/Confluence/Bitbucket. */
public class JiraApi20 extends DefaultApi20 {

    private static final JiraApi20 INSTANCE = new JiraApi20();

    public static JiraApi20 instance() {
        return INSTANCE;
    }

    @Override
    public String getAccessTokenEndpoint() {
        return "https://auth.atlassian.com/oauth/token";
    }

    @Override
    protected String getAuthorizationBaseUrl() {
        return "https://auth.atlassian.com/authorize";
    }

    @Override
    public TokenExtractor<OAuth2AccessToken> getAccessTokenExtractor() {
        return OAuth2AccessTokenJsonExtractor.instance();
    }
}
