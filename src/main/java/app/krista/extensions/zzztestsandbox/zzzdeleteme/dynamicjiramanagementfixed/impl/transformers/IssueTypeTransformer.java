package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.IssueType;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

import static app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers.JsonUtil.*;

public final class IssueTypeTransformer {
    private IssueTypeTransformer() {}

    public static IssueType transform(JsonObject json) {
        if (json == null) return null;
        IssueType t = new IssueType();
        t.id = getStringOrNull(json, "id");
        t.name = getStringOrNull(json, "name");
        t.description = getStringOrNull(json, "description");
        t.subtask = getBoolOrNull(json, "subtask");
        t.iconUrl = getStringOrNull(json, "iconUrl");
        return t;
    }

    public static List<IssueType> transformList(JsonArray array) {
        List<IssueType> out = new ArrayList<>();
        if (array == null) return out;
        for (JsonElement el : array) {
            if (el.isJsonObject()) {
                IssueType t = transform(el.getAsJsonObject());
                if (t != null) out.add(t);
            }
        }
        return out;
    }
}
