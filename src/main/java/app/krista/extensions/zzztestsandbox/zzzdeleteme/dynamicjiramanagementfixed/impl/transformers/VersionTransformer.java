package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.Version;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

import static app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers.JsonUtil.*;

public final class VersionTransformer {
    private VersionTransformer() {}

    public static Version transform(JsonObject json) {
        if (json == null) return null;
        Version v = new Version();
        v.id = getStringOrNull(json, "id");
        v.name = getStringOrNull(json, "name");
        v.released = getBoolOrNull(json, "released");
        v.archived = getBoolOrNull(json, "archived");
        v.releaseDate = getEpochMillisOrNull(json, "releaseDate");
        return v;
    }

    public static List<Version> transformList(JsonArray array) {
        List<Version> out = new ArrayList<>();
        if (array == null) return out;
        for (JsonElement el : array) {
            if (el.isJsonObject()) {
                Version v = transform(el.getAsJsonObject());
                if (v != null) out.add(v);
            }
        }
        return out;
    }
}
