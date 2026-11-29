package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.integration;

import app.krista.extension.executor.Invoker;
import app.krista.extension.request.RoutingInfo;
import app.krista.extension.request.protos.http.HttpProtocol;
import app.krista.extensions.util.KeyValueStore;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.JiraAttributes;
import com.google.gson.Gson;
import org.jvnet.hk2.annotations.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import java.util.Map;
import java.util.UUID;

/**
 * Persists JiraAttributes as JSON in the platform KeyValueStore.
 *
 * Two uses:
 *  - save(attrs, invokerId) / load(invokerId): the permanent per-invoker config.
 *  - save(attrs) -> temporary "authContextId_<uuid>" key: carries config through the OAuth browser
 *    round-trip during validate-before-save; the caller removes the key once consumed.
 */
@Service
public class JiraAttributeStore {

    private static final Logger LOG = LoggerFactory.getLogger(JiraAttributeStore.class);
    private static final Gson GSON = new Gson();

    private final KeyValueStore keyValueStore;
    private final String routingUrl;

    @Inject
    public JiraAttributeStore(KeyValueStore keyValueStore, Invoker invoker) {
        this.keyValueStore = keyValueStore;
        this.routingUrl = invoker.getRoutingInfo().getRoutingURL(HttpProtocol.PROTOCOL_NAME, RoutingInfo.Type.APPLIANCE);
    }

    public void save(JiraAttributes attributes, String invokerId) {
        keyValueStore.put(invokerId, GSON.toJson(attributes.toMap()));
        LOG.info("Saved Jira attributes for invoker {}", invokerId);
    }

    public String save(JiraAttributes attributes) {
        String key = "authContextId_" + UUID.randomUUID();
        keyValueStore.put(key, GSON.toJson(attributes.toMap()));
        return key;
    }

    @SuppressWarnings("unchecked")
    public JiraAttributes load(String key) {
        if (key == null || key.isBlank()) return null;
        Object stored = keyValueStore.get(key);
        if (stored == null) {
            return null;
        }
        try {
            Map<String, Object> map = GSON.fromJson(String.valueOf(stored), Map.class);
            return new JiraAttributes(map, routingUrl);
        } catch (Exception e) {
            LOG.error("Failed to deserialize Jira attributes for key {}", key, e);
            return null;
        }
    }

    public void remove(String key) {
        keyValueStore.remove(key);
    }
}
