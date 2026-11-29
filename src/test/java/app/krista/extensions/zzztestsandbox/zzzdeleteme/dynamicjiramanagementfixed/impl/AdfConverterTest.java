package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.impl;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AdfConverterTest {

    @Test
    void toAdf_wrapsPlainTextInADocNode() {
        JsonObject doc = AdfConverter.toAdf("Hello world");
        assertEquals("doc", doc.get("type").getAsString());
        assertEquals(1, doc.get("version").getAsInt());
        assertTrue(doc.has("content"));
        assertEquals(1, doc.getAsJsonArray("content").size());
    }

    @Test
    void toAdf_splitsBlankLinesIntoSeparateParagraphs() {
        JsonObject doc = AdfConverter.toAdf("First paragraph\n\nSecond paragraph");
        assertEquals(2, doc.getAsJsonArray("content").size());
    }

    @Test
    void toAdf_handlesNullAndBlankText() {
        assertEquals(1, AdfConverter.toAdf(null).getAsJsonArray("content").size());
        assertEquals(1, AdfConverter.toAdf("").getAsJsonArray("content").size());
    }

    @Test
    void toPlainText_rendersTextNodesFromParagraphs() {
        JsonObject doc = AdfConverter.toAdf("Hello world");
        String rendered = AdfConverter.toPlainText(doc);
        assertEquals("Hello world", rendered);
    }

    @Test
    void toPlainText_returnsNullForNullInput() {
        assertNull(AdfConverter.toPlainText(null));
    }

    @Test
    void roundTrip_preservesMultiParagraphText() {
        String original = "Para one\n\nPara two";
        JsonObject doc = AdfConverter.toAdf(original);
        String rendered = AdfConverter.toPlainText(doc);
        assertTrue(rendered.contains("Para one"));
        assertTrue(rendered.contains("Para two"));
    }
}
