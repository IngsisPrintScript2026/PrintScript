/*
 * My Project
 */

package formatter.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import formatter.FormatContext;
import formatter.support.FormatContextBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class FormatContextUnitTest {

    @Test
    @DisplayName(
            "Given: the default FormatContext | When: reading its options | Then: uses the"
                    + " documented defaults")
    void formatContext_whenDefault_thenUsesDocumentedDefaults() {
        // Given
        FormatContext ctx = new FormatContext();

        // When
        int indent = ctx.getIndentSpaces();

        // Then
        assertEquals(4, indent);
        assertFalse(ctx.spaceBeforeColon());
        assertTrue(ctx.spaceAfterColon() && ctx.spaceAroundEquals());
        assertTrue(ctx.ifBraceSameLine() && ctx.spaceAfterComma());
        assertEquals(1, ctx.lineBreaksAfterPrintln());
        assertNull(ctx.lineBreaksBeforePrintln());
    }

    @Test
    @DisplayName(
            "Given: a FormatContext with indent spaces unset | When: reading the indent spaces |"
                    + " Then: falls back to 4")
    void formatContext_whenIndentSpacesUnset_thenFallsBackToFour() {
        // Given
        FormatContext ctx = FormatContextBuilder.unset().build();

        // When
        int indent = ctx.getIndentSpaces();

        // Then
        assertEquals(4, indent);
    }

    @Test
    @DisplayName(
            "Given: a FormatContext with explicit options | When: reading them | Then: returns the"
                    + " configured values")
    void formatContext_whenOptionsSet_thenReturnsThem() {
        // Given
        FormatContext ctx =
                new FormatContext(
                        0, 2, true, false, false, false, true, 3, true, false, true, false, 2);

        // When
        int indent = ctx.getIndentSpaces();

        // Then
        assertEquals(2, indent);
        assertTrue(ctx.spaceBeforeColon());
        assertFalse(ctx.spaceAfterColon() || ctx.spaceAroundEquals());
        assertFalse(ctx.spaceAroundOperators() || ctx.ifBraceSameLine());
        assertFalse(ctx.spaceAfterComma());
        assertEquals(3, ctx.lineBreaksAfterPrintln());
        assertEquals(2, ctx.lineBreaksBeforePrintln());
    }

    @Test
    @DisplayName(
            "Given: the 12-argument constructor | When: building a context | Then: lines before"
                    + " println stays unset")
    void formatContext_whenTwelveArgConstructor_thenLinesBeforePrintlnIsNull() {
        // Given
        Boolean spaceAfterComma = false;

        // When
        FormatContext ctx =
                new FormatContext(
                        0,
                        4,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        spaceAfterComma);

        // Then
        assertNull(ctx.lineBreaksBeforePrintln());
        assertEquals(false, ctx.spaceAfterComma());
    }

    @Test
    @DisplayName(
            "Given: the 11-argument constructor | When: building a context | Then: space after"
                    + " comma defaults to true and lines before println stays unset")
    void formatContext_whenElevenArgConstructor_thenSpaceAfterCommaIsTrue() {
        // Given
        Integer indentSpaces = 3;

        // When
        FormatContext ctx =
                new FormatContext(
                        0, indentSpaces, null, null, null, null, null, null, null, null, null);

        // Then
        assertEquals(true, ctx.spaceAfterComma());
        assertNull(ctx.lineBreaksBeforePrintln());
        assertEquals(3, ctx.getIndentSpaces());
    }
}
