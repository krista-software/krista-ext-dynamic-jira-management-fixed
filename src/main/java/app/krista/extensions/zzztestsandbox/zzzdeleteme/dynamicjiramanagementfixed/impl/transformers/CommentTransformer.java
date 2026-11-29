package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.Comment;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.AdfConverter;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

import static app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers.JsonUtil.*;

public final class CommentTransformer {
    private CommentTransformer() {}

    public static Comment transform(JsonObject json) {
        if (json == null) return null;
        Comment c = new Comment();
        c.id = getStringOrNull(json, "id");
        c.authorAccountId = getNestedString(json, "author", "accountId");
        c.authorDisplayName = getNestedString(json, "author", "displayName");
        c.body = AdfConverter.toPlainText(getObjectOrNull(json, "body"));
        c.created = getEpochMillisOrNull(json, "created");
        c.updated = getEpochMillisOrNull(json, "updated");
        JsonObject visibility = getObjectOrNull(json, "visibility");
        c.visibilityRole = visibility == null ? null : getStringOrNull(visibility, "value");
        return c;
    }

    public static List<Comment> transformList(JsonArray array) {
        List<Comment> out = new ArrayList<>();
        if (array == null) return out;
        for (JsonElement el : array) {
            if (el.isJsonObject()) {
                Comment c = transform(el.getAsJsonObject());
                if (c != null) out.add(c);
            }
        }
        return out;
    }
}
