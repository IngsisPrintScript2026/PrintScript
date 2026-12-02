/*
 * My Project
 */

package lexer.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import charstream.CharStream;
import charstream.StreamCharReader;
import iterator.IterationStep;
import java.io.StringReader;
import lexer.Lexer;
import metaChar.MetaCharStringBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import result.CorrectResult;
import result.IncorrectResult;
import result.Result;
import token.Token;
import token.TokenType;
import token.tokenize.TokenizeResult;
import token.tokenizer.Tokenizer;

class LexerUnitTest {

    private static class FakeTokenizer implements Tokenizer {
        private final TokenizeResult fixedResult;

        FakeTokenizer(TokenizeResult fixedResult) {
            this.fixedResult = fixedResult;
        }

        @Override
        public TokenizeResult tokenize(MetaCharStringBuilder input) {
            return fixedResult;
        }
    }

    @Test
    @DisplayName(
            "Given: Lexer | When: stream contains single identifier with whitespace | Then: skips"
                    + " whitespace and produces token")
    void lexer_whenStreamContainsWhitespaceAndToken_thenSkipsWhitespaceAndEmitsToken() {
        StreamCharReader reader = new StreamCharReader(new StringReader("   let"));
        CharStream charStream = new CharStream(reader);
        Lexer lexer = new Lexer(charStream);

        Result<IterationStep<Token>> res = lexer.next();

        assertTrue(res.isCorrect());
        IterationStep<Token> step = ((CorrectResult<IterationStep<Token>>) res).value();
        assertEquals(TokenType.NUMBER, step.value().type());
        assertEquals("let", step.value().value());
    }

    @Test
    @DisplayName("Given: Lexer | When: stream is empty | Then: returns failure result with EOF")
    void lexer_whenStreamIsEmpty_thenReturnsFailureWithEof() {
        StreamCharReader reader = new StreamCharReader(new StringReader(""));
        CharStream charStream = new CharStream(reader);
        Lexer lexer = new Lexer(charStream);

        Result<IterationStep<Token>> res = lexer.next();

        assertFalse(res.isCorrect());
        assertEquals("EOF", ((IncorrectResult<IterationStep<Token>>) res).error());
    }

    @Test
    @DisplayName(
            "Given: Lexer with FakeTokenizer | When: fake tokenizer returns Invalid | Then: returns"
                    + " lexical error failure")
    void lexer_whenFakeTokenizerReturnsInvalid_thenReturnsLexicalErrorFailure() {
        StreamCharReader reader = new StreamCharReader(new StringReader("x"));
        CharStream charStream = new CharStream(reader);
        FakeTokenizer fakeTokenizer =
                new FakeTokenizer(new TokenizeResult.Invalid("Unrecognized character"));
        Lexer lexer = new Lexer(charStream, fakeTokenizer);

        Result<IterationStep<Token>> res = lexer.next();

        assertFalse(res.isCorrect());
        String error = ((IncorrectResult<IterationStep<Token>>) res).error();
        assertTrue(error.startsWith("Lexical error"));
        assertTrue(error.contains("'x'"));
        assertTrue(error.contains("line 1, column 1"));
    }
}
