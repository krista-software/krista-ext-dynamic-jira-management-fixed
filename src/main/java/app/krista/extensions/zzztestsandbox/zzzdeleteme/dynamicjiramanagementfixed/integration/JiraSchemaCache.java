package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.integration;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.FieldSchema;
import org.jvnet.hk2.annotations.Service;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Caches discovered Field Schema lists keyed by "Project Key + Issue Type" (create) or "Issue Key"
 * (edit), per Section 6 of the requirement. Default refresh interval: 60 minutes. Entries are also
 * invalidated explicitly whenever Jira reports a field-validation error that looks like a stale/unknown
 * field, so a create/update never validates against outdated metadata without a refresh path.
 */
@Service
public class JiraSchemaCache {

    public static final long DEFAULT_TTL_MS = 60L * 60 * 1000;

    private static final class Entry {
        final List<FieldSchema> fields;
        final long fetchedAtEpochMs;
        Entry(List<FieldSchema> fields, long fetchedAtEpochMs) {
            this.fields = fields;
            this.fetchedAtEpochMs = fetchedAtEpochMs;
        }
    }

    private final ConcurrentHashMap<String, Entry> cache = new ConcurrentHashMap<>();
    private final long ttlMs;

    public JiraSchemaCache() {
        this(DEFAULT_TTL_MS);
    }

    public JiraSchemaCache(long ttlMs) {
        this.ttlMs = ttlMs;
    }

    public static String createKey(String projectKey, String issueType) {
        return "create:" + projectKey.trim().toUpperCase() + ":" + issueType.trim().toLowerCase();
    }

    public static String editKey(String issueKey) {
        return "edit:" + issueKey.trim().toUpperCase();
    }

    public List<FieldSchema> get(String key) {
        Entry entry = cache.get(key);
        if (entry == null) return null;
        if (System.currentTimeMillis() - entry.fetchedAtEpochMs > ttlMs) {
            cache.remove(key);
            return null;
        }
        return entry.fields;
    }

    public void put(String key, List<FieldSchema> fields) {
        cache.put(key, new Entry(fields, System.currentTimeMillis()));
    }

    public void invalidate(String key) {
        cache.remove(key);
    }
}
