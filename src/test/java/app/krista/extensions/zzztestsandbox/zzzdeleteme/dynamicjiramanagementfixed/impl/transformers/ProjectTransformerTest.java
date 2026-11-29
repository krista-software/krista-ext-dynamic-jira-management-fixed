package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.Project;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProjectTransformerTest {

    @Test
    void transform_mapsFieldsAndDerivesBrowseUrl() {
        String json = """
            {"id":"10000","key":"KE","name":"Krista Extensions","projectTypeKey":"software","style":"classic",
             "lead":{"accountId":"acc-1","displayName":"Alice"},
             "self":"https://example.atlassian.net/rest/api/3/project/10000"}
            """;
        Project project = ProjectTransformer.transform(JsonParser.parseString(json).getAsJsonObject());
        assertEquals("KE", project.key);
        assertEquals("Krista Extensions", project.name);
        assertEquals("software", project.projectType);
        assertEquals("acc-1", project.leadAccountId);
        assertEquals("https://example.atlassian.net/browse/KE", project.url);
    }

    @Test
    void browseUrlFromSelf_returnsNullWhenSelfHasNoRestSegment() {
        assertNull(ProjectTransformer.browseUrlFromSelf("not-a-rest-url", "KE"));
    }

    @Test
    void transform_returnsNullForNullInput() {
        assertNull(ProjectTransformer.transform(null));
    }
}
