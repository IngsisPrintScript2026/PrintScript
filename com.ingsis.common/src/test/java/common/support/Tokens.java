/*
 * My Project
 */

package common.support;

import position.Position;
import token.Token;
import token.TokenType;

public final class Tokens {
    private Tokens() {}

    public static Token token(TokenType type, String value, int column) {
        return new Token(
                type, value, new Position(1, column), new Position(1, column + value.length() - 1));
    }
}
