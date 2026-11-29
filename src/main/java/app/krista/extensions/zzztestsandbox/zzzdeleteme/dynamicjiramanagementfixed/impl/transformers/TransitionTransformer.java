package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.Transition;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

import static app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers.JsonUtil.*;

public final class TransitionTransformer {
    private TransitionTransformer() {}

    public static Transition transform(JsonObject json) {
        if (json == null) return null;
        Transition t = new Transition();
        t.id = getStringOrNull(json, "id");
        t.name = getStringOrNull(json, "name");
        JsonObject to = getObjectOrNull(json, "to");
        t.toStatusName = to == null ? null : getStringOrNull(to, "name");
        t.toStatusCategory = to == null ? null : getNestedString(to, "statusCategory", "name");
        t.hasScreen = getBoolOrNull(json, "hasScreen");
        t.available = getBoolOrNull(json, "isAvailable");
        t.initial = getBoolOrNull(json, "isInitial");
        t.global = getBoolOrNull(json, "isGlobal");
        return t;
    }

    public static List<Transition> transformList(JsonArray array) {
        List<Transition> out = new ArrayList<>();
        if (array == null) return out;
        for (JsonElement el : array) {
            if (el.isJsonObject()) {
                Transition t = transform(el.getAsJsonObject());
                if (t != null) out.add(t);
            }
        }
        return out;
    }
}
