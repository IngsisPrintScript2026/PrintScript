/*
 * My Project
 */

package tokenstream;

import iterator.IterationStep;
import iterator.SafeIterator;
import java.util.function.Predicate;
import result.CorrectResult;
import result.IncorrectResult;
import result.Result;
import token.Token;
import token.TokenType;

public interface TokenStream extends SafeIterator<Token> {
    Result<IterationStep<Token>> consume();

    @Override
    default Result<IterationStep<Token>> next() {
        return consume();
    }

    default Result<IterationStep<Token>> consume(TokenType expectedType) {
        return consume(token -> token != null && token.type() == expectedType);
    }

    default Result<IterationStep<Token>> consume(Predicate<Token> matcher) {
        return switch (peek(0)) {
            case IncorrectResult<Token>(String err) ->
                    Result.failure(
                            err.startsWith("Lexical error") ? err : "Unexpected end of file");
            case CorrectResult<Token>(Token token) ->
                    matcher.test(token)
                            ? consume()
                            : Result.failure(
                                    "Unexpected token '" + token.value() + "' " + token.range());
        };
    }

    Result<Token> peek(int offset);

    boolean isEmpty();

    int pointer();
}
