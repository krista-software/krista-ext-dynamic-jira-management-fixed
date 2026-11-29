package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.Project;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

import static app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers.JsonUtil.*;

public final class ProjectTransformer {
    private ProjectTransformer() {}

    public static Project transform(JsonObject json) {
        if (json == null) return null;
        Project p = new Project();
        p.id = getStringOrNull(json, "id");
        p.key = getStringOrNull(json, "key");
        p.name = getStringOrNull(json, "name");
        p.projectType = getStringOrNull(json, "projectTypeKey");
        p.style = getStringOrNull(json, "style");
        p.leadAccountId = getNestedString(json, "lead", "accountId");
        p.leadDisplayName = getNestedString(json, "lead", "displayName");
        p.url = browseUrlFromSelf(getStringOrNull(json, "self"), p.key);
        return p;
    }

    public static List<Project> transformList(JsonArray array) {
        List<Project> out = new ArrayList<>();
        if (array == null) return out;
        for (JsonElement el : array) {
            if (el.isJsonObject()) {
                Project p = transform(el.getAsJsonObject());
                if (p != null) out.add(p);
            }
        }
        return out;
    }

    /** Jira's "self" is the REST API URL, not the browse URL — derive the site root and rebuild it. */
    static String browseUrlFromSelf(String self, String key) {
        if (self == null || key == null) return null;
        int restIdx = self.indexOf("/rest/");
        if (restIdx < 0) return null;
        return self.substring(0, restIdx) + "/browse/" + key;
    }
}
