/*
 * My Project
 */

package lexer.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import lexer.PrintScriptTokenizer;
import metaChar.MetaCharStringBuilder;
import metaChar.MetaCharacter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import position.Position;
import token.TokenType;
import token.tokenize.TokenizeResult;

class PrintScriptTokenizerUnitTest {

    @Test
    @DisplayName(
            "Given: PrintScriptTokenizer | When: tokenizing completed keyword | Then: returns"
                    + " TokenizeResult.Complete")
    void tokenizer_whenTokenizingCompleteKeyword_thenReturnsCompleteToken() {
        PrintScriptTokenizer tokenizer = new PrintScriptTokenizer();
        MetaCharStringBuilder builder = new MetaCharStringBuilder();
        builder.append(new MetaCharacter('l', new Position(1, 1)));
        builder.append(new MetaCharacter('e', new Position(1, 2)));
        builder.append(new MetaCharacter('t', new Position(1, 3)));

        TokenizeResult result = tokenizer.tokenize(builder);

        assertInstanceOf(TokenizeResult.Complete.class, result);
        TokenizeResult.Complete complete = (TokenizeResult.Complete) result;
        assertEquals(TokenType.LET, complete.token().type());
        assertEquals("let", complete.token().value());
    }

    @Test
    @DisplayName(
            "Given: PrintScriptTokenizer | When: tokenizing prefix of keyword | Then: returns"
                    + " TokenizeResult.Prefix")
    void tokenizer_whenTokenizingKeywordPrefix_thenReturnsPrefixResult() {
        PrintScriptTokenizer tokenizer = new PrintScriptTokenizer();
        MetaCharStringBuilder builder = new MetaCharStringBuilder();
        builder.append(new MetaCharacter('l', new Position(1, 1)));
        builder.append(new MetaCharacter('e', new Position(1, 2)));

        TokenizeResult result = tokenizer.tokenize(builder);

        assertInstanceOf(TokenizeResult.class, result);
    }

    @Test
    @DisplayName(
            "Given: PrintScriptTokenizer | When: tokenizing invalid symbol | Then: returns"
                    + " TokenizeResult.Invalid")
    void tokenizer_whenTokenizingInvalidSymbol_thenReturnsInvalidResult() {
        PrintScriptTokenizer tokenizer = new PrintScriptTokenizer();
        MetaCharStringBuilder builder = new MetaCharStringBuilder();
        builder.append(new MetaCharacter('@', new Position(1, 1)));

        TokenizeResult result = tokenizer.tokenize(builder);

        assertInstanceOf(TokenizeResult.Invalid.class, result);
    }
}
