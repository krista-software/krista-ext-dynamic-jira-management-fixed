package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.Priority;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

import static app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers.JsonUtil.*;

public final class PriorityTransformer {
    private PriorityTransformer() {}

    public static Priority transform(JsonObject json) {
        if (json == null) return null;
        Priority p = new Priority();
        p.id = getStringOrNull(json, "id");
        p.name = getStringOrNull(json, "name");
        p.iconUrl = getStringOrNull(json, "iconUrl");
        return p;
    }

    public static List<Priority> transformList(JsonArray array) {
        List<Priority> out = new ArrayList<>();
        if (array == null) return out;
        for (JsonElement el : array) {
            if (el.isJsonObject()) {
                Priority p = transform(el.getAsJsonObject());
                if (p != null) out.add(p);
            }
        }
        return out;
    }
}
