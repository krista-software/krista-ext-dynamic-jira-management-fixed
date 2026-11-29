package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.integration;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.FieldSchema;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JiraSchemaCacheTest {

    @Test
    void get_returnsNullWhenNotCached() {
        JiraSchemaCache cache = new JiraSchemaCache();
        assertNull(cache.get(JiraSchemaCache.createKey("KE", "Bug")));
    }

    @Test
    void put_thenGet_returnsCachedValueWithinTtl() {
        JiraSchemaCache cache = new JiraSchemaCache(60_000);
        String key = JiraSchemaCache.createKey("KE", "Bug");
        cache.put(key, List.of(new FieldSchema()));
        assertEquals(1, cache.get(key).size());
    }

    @Test
    void get_returnsNullAfterTtlExpires() throws InterruptedException {
        JiraSchemaCache cache = new JiraSchemaCache(1);
        String key = JiraSchemaCache.createKey("KE", "Bug");
        cache.put(key, List.of(new FieldSchema()));
        Thread.sleep(10);
        assertNull(cache.get(key));
    }

    @Test
    void invalidate_removesTheEntry() {
        JiraSchemaCache cache = new JiraSchemaCache();
        String key = JiraSchemaCache.editKey("KE-1");
        cache.put(key, List.of(new FieldSchema()));
        cache.invalidate(key);
        assertNull(cache.get(key));
    }

    @Test
    void createKey_isCaseNormalizedAndStableAcrossCalls() {
        assertEquals(JiraSchemaCache.createKey("ke", "bug"), JiraSchemaCache.createKey("KE", "Bug"));
    }
}
