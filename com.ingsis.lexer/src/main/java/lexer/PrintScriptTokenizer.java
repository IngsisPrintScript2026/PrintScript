/*
 * My Project
 */

package lexer;

import metaChar.MetaCharStringBuilder;
import result.CorrectResult;
import result.IncorrectResult;
import result.Result;
import token.Token;
import token.TokenType;
import token.matcher.TokenTypeMatcher;
import token.matcher.chain.ChainTokenTypeMatcher;
import token.tokenize.TokenizeResult;
import token.tokenizer.Tokenizer;

public class PrintScriptTokenizer implements Tokenizer {
    private final TokenTypeMatcher tokenMatcher;

    public PrintScriptTokenizer(TokenTypeMatcher tokenMatcher) {
        this.tokenMatcher = tokenMatcher;
    }

    public PrintScriptTokenizer() {
        this(ChainTokenTypeMatcher.defaultChain());
    }

    @Override
    public TokenizeResult tokenize(MetaCharStringBuilder sb) {
        String text = sb.buildString();
        if (text.isEmpty()) {
            return new TokenizeResult.Invalid("Texto vacío");
        }
        return evaluateMatch(tokenMatcher.match(text), text, sb);
    }

    private TokenizeResult evaluateMatch(
            Result<TokenType> matchResult, String text, MetaCharStringBuilder sb) {

        return switch (matchResult) {
            case CorrectResult<TokenType>(TokenType value) -> {
                Token token = new Token(value, text, sb.getStartPosition(), sb.getEndPosition());
                yield new TokenizeResult.Complete(token);
            }
            case IncorrectResult<TokenType> failure -> evaluateFailure(text, failure.error());
        };
    }

    private TokenizeResult evaluateFailure(String text, String error) {
        if (isPrefix(text)) {
            return new TokenizeResult.Prefix();
        }
        return new TokenizeResult.Invalid(error);
    }

    private boolean isPrefix(String text) {
        char first = text.charAt(0);
        if (first == '"' || first == '\'') {
            if (text.length() == 1) {
                return true;
            }
            boolean closed = text.endsWith(String.valueOf(first));
            boolean escaped = text.endsWith("\\" + first);
            return !closed || escaped;
        }
        int length = text.length();
        if (length < 2) {
            return false;
        }
        if (text.charAt(length - 1) != '.') {
            return false;
        }
        for (int i = 0; i < length - 1; i++) {
            char c = text.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }
}
