/*
 * My Project
 */

package common.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import position.Position;
import position.SourceRange;
import token.Token;
import token.TokenType;

class TokenRangeUnitTest {

    @Test
    @DisplayName(
            "Given: a token with start 1:8 and end 1:13 | When: asking its range | Then: the range"
                    + " spans from start to end")
    void token_whenEndPositionKnown_thenRangeSpansStartToEnd() {
        Token token =
                new Token(TokenType.NUMBER, "number", new Position(1, 8), new Position(1, 13));

        SourceRange range = token.range();

        assertEquals(new Position(1, 8), range.start());
        assertEquals(new Position(1, 13), range.end());
    }

    @Test
    @DisplayName(
            "Given: a token built without end position | When: asking its range | Then: the end"
                    + " falls back to the start position")
    void token_whenEndPositionMissing_thenRangeEndFallsBackToStart() {
        Token token = new Token(TokenType.SEMICOLON, ";", new Position(3, 5));

        SourceRange range = token.range();

        assertEquals(new Position(3, 5), range.end());
        assertEquals("from line 3, column 5 to line 3, column 5", range.toString());
    }

    @Test
    @DisplayName(
            "Given: a token without any position | When: asking line, column and range | Then:"
                    + " line and column are -1 and the range is unknown")
    void token_whenNoPositions_thenLineColumnAreMinusOneAndRangeUnknown() {
        Token token = new Token(TokenType.IDENTIFIER, "x", null, null);

        String rangeText = token.range().toString();

        assertEquals(-1, token.line());
        assertEquals(-1, token.column());
        assertEquals("at an unknown position", rangeText);
    }
}
