/*
 * My Project
 */

package parser.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import parser.support.Sources;
import position.Position;
import position.SourceRange;
import syntactic.util.TokenSpans;
import token.Token;
import token.TokenType;
import tokenstream.TokenStreamAdapter;

class TokenSpansUnitTest {

    private static final Position START = new Position(1, 1);

    private final List<Token> tokens =
            List.of(
                    Sources.token(TokenType.IDENTIFIER, "x", 1),
                    Sources.token(TokenType.EQUAL, "=", 3),
                    Sources.token(TokenType.NUMBER_LITERAL, "42", 5));

    @Test
    @DisplayName(
            "Given: three consumed tokens | When: computing the span | Then: ends where the last"
                    + " consumed token ends")
    void from_whenTokensConsumed_thenEndsAtLastConsumedToken() {
        TokenStreamAdapter before = new TokenStreamAdapter(tokens, 0);
        TokenStreamAdapter after = new TokenStreamAdapter(tokens, 3);

        SourceRange span = TokenSpans.from(START, before, after);

        assertEquals(new SourceRange(START, new Position(1, 6)), span);
    }

    @Test
    @DisplayName(
            "Given: nothing consumed | When: computing the span | Then: falls back to the start"
                    + " position")
    void from_whenNothingConsumed_thenFallsBackToStart() {
        TokenStreamAdapter stream = new TokenStreamAdapter(tokens, 1);

        SourceRange span = TokenSpans.from(START, stream, stream);

        assertEquals(SourceRange.at(START), span);
    }

    @Test
    @DisplayName(
            "Given: a last token that cannot be peeked | When: computing the span | Then: falls"
                    + " back to the start position")
    void from_whenLastTokenUnavailable_thenFallsBackToStart() {
        TokenStreamAdapter before = new TokenStreamAdapter(tokens, 3);
        TokenStreamAdapter after = new TokenStreamAdapter(tokens, 5);

        SourceRange span = TokenSpans.from(START, before, after);

        assertEquals(SourceRange.at(START), span);
    }
}
