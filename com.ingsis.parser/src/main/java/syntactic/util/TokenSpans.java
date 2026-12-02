/*
 * My Project
 */

package syntactic.util;

import position.Position;
import position.SourceRange;
import result.CorrectResult;
import result.IncorrectResult;
import token.Token;
import tokenstream.TokenStream;

public final class TokenSpans {
    private TokenSpans() {}

    public static SourceRange from(Position start, TokenStream before, TokenStream after) {
        int consumed = after.pointer() - before.pointer();
        if (consumed <= 0) {
            return SourceRange.at(start);
        }
        return switch (before.peek(consumed - 1)) {
            case CorrectResult<Token>(Token last) -> new SourceRange(start, last.range().end());
            case IncorrectResult<Token> ignored -> SourceRange.at(start);
        };
    }
}
