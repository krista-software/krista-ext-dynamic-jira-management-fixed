package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.integration;

import app.krista.extensions.util.KeyValueStore;
import com.google.gson.Gson;
import org.jvnet.hk2.annotations.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;

/**
 * Persists the OAuth 2.0 interactive (3LO) access/refresh token pair and the resolved Jira Cloud id
 * per invoker. KeyValueStore handles encryption at rest — no extra encryption layer added here.
 */
@Service
public class JiraTokenStore {

    private static final Logger LOG = LoggerFactory.getLogger(JiraTokenStore.class);
    private static final Gson GSON = new Gson();
    private static final String KEY_PREFIX = "jira.oauth.token.";

    private final KeyValueStore keyValueStore;

    @Inject
    public JiraTokenStore(KeyValueStore keyValueStore) {
        this.keyValueStore = keyValueStore;
    }

    public static final class StoredToken {
        public String accessToken;
        public String refreshToken;
        public long expiresAtEpochMs;
        public String cloudId;
    }

    public void save(String invokerId, StoredToken token) {
        keyValueStore.put(KEY_PREFIX + invokerId, GSON.toJson(token));
        LOG.info("Saved Jira OAuth token for invoker {}", invokerId);
    }

    public StoredToken load(String invokerId) {
        Object stored = keyValueStore.get(KEY_PREFIX + invokerId);
        if (stored == null) return null;
        try {
            return GSON.fromJson(String.valueOf(stored), StoredToken.class);
        } catch (Exception e) {
            LOG.error("Failed to deserialize Jira OAuth token for invoker {}", invokerId, e);
            return null;
        }
    }

    public void remove(String invokerId) {
        keyValueStore.remove(KEY_PREFIX + invokerId);
    }
}
