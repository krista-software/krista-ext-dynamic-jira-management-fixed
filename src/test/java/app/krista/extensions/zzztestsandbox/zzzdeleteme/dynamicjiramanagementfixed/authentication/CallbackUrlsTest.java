package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.authentication;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CallbackUrlsTest {

    @Test
    void callbackUrl_usesPlatformDefaultJaxrsIdWhenNoneSet() {
        String url = CallbackUrls.callbackUrl("https://host/extension/api/inv-1", null, "jiraauth");
        assertEquals("https://host/extension/api/inv-1/rest/jiraauth/callback", url);
    }

    @Test
    void callbackUrl_usesCustomJaxrsIdWhenSet() {
        String url = CallbackUrls.callbackUrl("https://host/extension/api/inv-1", "jiraext", "jiraauth");
        assertEquals("https://host/extension/api/inv-1/jiraext/jiraauth/callback", url);
    }

    @Test
    void callbackUrl_trimsTrailingAndLeadingSlashes() {
        String url = CallbackUrls.callbackUrl("https://host/base/", null, "/jiraauth/");
        assertEquals("https://host/base/rest/jiraauth/callback", url);
    }

    @Test
    void callbackUrl_handlesBlankApplicationPath() {
        String url = CallbackUrls.callbackUrl("https://host/base", null, "");
        assertEquals("https://host/base/rest/callback", url);
    }
}
