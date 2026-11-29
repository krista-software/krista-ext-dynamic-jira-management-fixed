package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.User;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

import static app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers.JsonUtil.*;

public final class UserTransformer {
    private UserTransformer() {}

    public static User transform(JsonObject json) {
        if (json == null) return null;
        User u = new User();
        u.accountId = getStringOrNull(json, "accountId");
        u.displayName = getStringOrNull(json, "displayName");
        u.emailAddress = getStringOrNull(json, "emailAddress");
        u.active = getBoolOrNull(json, "active");
        u.timeZone = getStringOrNull(json, "timeZone");
        return u;
    }

    public static List<User> transformList(JsonArray array) {
        List<User> out = new ArrayList<>();
        if (array == null) return out;
        for (JsonElement el : array) {
            if (el.isJsonObject()) {
                User u = transform(el.getAsJsonObject());
                if (u != null) out.add(u);
            }
        }
        return out;
    }
}
