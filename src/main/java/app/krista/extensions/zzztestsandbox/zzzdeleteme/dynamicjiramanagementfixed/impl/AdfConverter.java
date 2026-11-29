package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

/**
 * Converts between plain/rich text and the Atlassian Document Format (ADF) Jira REST API v3 uses for
 * issue descriptions and comment bodies. Only a minimal, lossless-for-plain-text subset is implemented
 * (a document of paragraph nodes, splitting on blank lines) — ADF's full node grammar (tables, panels,
 * mentions, ...) is out of scope; reading back renders every text node's content, so round-tripping a
 * Jira-authored rich document still produces readable plain text even though formatting is dropped.
 */
public final class AdfConverter {

    private AdfConverter() {}

    /** Wraps plain text into a minimal ADF document: one paragraph node per blank-line-separated block. */
    public static JsonObject toAdf(String text) {
        JsonObject doc = new JsonObject();
        doc.addProperty("type", "doc");
        doc.addProperty("version", 1);
        JsonArray content = new JsonArray();
        if (text != null && !text.isBlank()) {
            for (String block : text.split("\\n\\s*\\n")) {
                content.add(paragraph(block.trim()));
            }
        } else {
            content.add(paragraph(""));
        }
        doc.add("content", content);
        return doc;
    }

    private static JsonObject paragraph(String text) {
        JsonObject paragraph = new JsonObject();
        paragraph.addProperty("type", "paragraph");
        JsonArray paragraphContent = new JsonArray();
        if (!text.isEmpty()) {
            JsonObject textNode = new JsonObject();
            textNode.addProperty("type", "text");
            textNode.addProperty("text", text);
            paragraphContent.add(textNode);
        }
        paragraph.add("content", paragraphContent);
        return paragraph;
    }

    /** Renders an ADF document (or any ADF node) to plain text by concatenating every text node. */
    public static String toPlainText(JsonObject adf) {
        if (adf == null) return null;
        StringBuilder sb = new StringBuilder();
        appendText(adf, sb);
        return sb.toString().strip();
    }

    private static void appendText(JsonObject node, StringBuilder sb) {
        if (node == null) return;
        if (node.has("type") && "text".equals(node.get("type").getAsString()) && node.has("text")) {
            sb.append(node.get("text").getAsString());
        }
        if (node.has("content") && node.get("content").isJsonArray()) {
            JsonArray children = node.getAsJsonArray("content");
            boolean isBlock = node.has("type") && isBlockType(node.get("type").getAsString());
            for (int i = 0; i < children.size(); i++) {
                if (children.get(i).isJsonObject()) {
                    appendText(children.get(i).getAsJsonObject(), sb);
                }
            }
            if (isBlock && sb.length() > 0 && sb.charAt(sb.length() - 1) != '\n') {
                sb.append('\n');
            }
        }
    }

    private static boolean isBlockType(String type) {
        return "paragraph".equals(type) || "heading".equals(type) || "listItem".equals(type)
                || "blockquote".equals(type) || "codeBlock".equals(type);
    }
}
