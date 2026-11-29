package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.entities.ChangelogEntry;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

import static app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl.transformers.JsonUtil.*;

/**
 * Flattens Jira's changelog shape — one history record nesting multiple field-change "items" — into
 * one ChangelogEntry per field change (an @Entity's own fields can never nest another list of entities).
 */
public final class ChangelogEntryTransformer {
    private ChangelogEntryTransformer() {}

    public static List<ChangelogEntry> transformHistoryRecord(JsonObject history) {
        List<ChangelogEntry> out = new ArrayList<>();
        if (history == null) return out;
        String historyId = getStringOrNull(history, "id");
        String authorAccountId = getNestedString(history, "author", "accountId");
        String authorDisplayName = getNestedString(history, "author", "displayName");
        Long created = getEpochMillisOrNull(history, "created");
        JsonArray items = getArrayOrNull(history, "items");
        if (items == null) return out;
        int index = 0;
        for (JsonElement el : items) {
            if (!el.isJsonObject()) continue;
            JsonObject item = el.getAsJsonObject();
            ChangelogEntry e = new ChangelogEntry();
            e.id = historyId + "-" + index;
            e.authorAccountId = authorAccountId;
            e.authorDisplayName = authorDisplayName;
            e.created = created;
            e.field = getStringOrNull(item, "field");
            e.fieldType = getStringOrNull(item, "fieldtype");
            e.fromValue = getStringOrNull(item, "from");
            e.fromDisplayValue = getStringOrNull(item, "fromString");
            e.toValue = getStringOrNull(item, "to");
            e.toDisplayValue = getStringOrNull(item, "toString");
            out.add(e);
            index++;
        }
        return out;
    }

    public static List<ChangelogEntry> transformList(JsonArray histories) {
        List<ChangelogEntry> out = new ArrayList<>();
        if (histories == null) return out;
        for (JsonElement el : histories) {
            if (el.isJsonObject()) {
                out.addAll(transformHistoryRecord(el.getAsJsonObject()));
            }
        }
        return out;
    }
}
