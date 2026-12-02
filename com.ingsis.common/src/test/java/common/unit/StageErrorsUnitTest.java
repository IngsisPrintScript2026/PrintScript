/*
 * My Project
 */

package common.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import iterator.StageErrors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import position.Position;

class StageErrorsUnitTest {

    @Test
    @DisplayName(
            "Given: EOF-like and regular errors | When: checking end of input | Then: only the"
                    + " ones starting with EOF (any case) are the end")
    void isEndOfInput_whenErrorStartsWithEof_thenIsEnd() {
        assertTrue(StageErrors.isEndOfInput(StageErrors.END_OF_INPUT));
        assertTrue(StageErrors.isEndOfInput("eof: no more tokens"));
        assertFalse(StageErrors.isEndOfInput("Unexpected token ';'"));
    }

    @Test
    @DisplayName(
            "Given: a plain and an already labelled error | When: labelling | Then: adds the"
                    + " prefix only once and appends the location")
    void labelled_whenPrefixMissingOrPresent_thenAddsItOnce() {
        assertEquals("Runtime error: boom [here]", StageErrors.labelled("Runtime", "boom", "here"));
        assertEquals(
                "Runtime error: boom [here]",
                StageErrors.labelled("Runtime", "Runtime error: boom", "here"));
    }

    @Test
    @DisplayName(
            "Given: a known and an unknown position | When: describing | Then: uses the position"
                    + " or a placeholder")
    void describe_whenPositionKnownOrNull_thenDescribesIt() {
        assertEquals(new Position(2, 3).describe(), StageErrors.describe(new Position(2, 3)));
        assertEquals("an unknown position", StageErrors.describe(null));
    }
}
