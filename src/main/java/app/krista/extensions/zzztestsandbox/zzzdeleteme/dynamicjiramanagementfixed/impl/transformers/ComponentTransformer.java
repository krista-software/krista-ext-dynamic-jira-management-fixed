package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.Component;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

import static app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers.JsonUtil.*;

public final class ComponentTransformer {
    private ComponentTransformer() {}

    public static Component transform(JsonObject json) {
        if (json == null) return null;
        Component c = new Component();
        c.id = getStringOrNull(json, "id");
        c.name = getStringOrNull(json, "name");
        c.description = getStringOrNull(json, "description");
        return c;
    }

    public static List<Component> transformList(JsonArray array) {
        List<Component> out = new ArrayList<>();
        if (array == null) return out;
        for (JsonElement el : array) {
            if (el.isJsonObject()) {
                Component c = transform(el.getAsJsonObject());
                if (c != null) out.add(c);
            }
        }
        return out;
    }
}
