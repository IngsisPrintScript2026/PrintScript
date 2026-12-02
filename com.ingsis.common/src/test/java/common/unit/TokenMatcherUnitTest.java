/*
 * My Project
 */

package common.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import result.CorrectResult;
import result.IncorrectResult;
import result.Result;
import token.TokenType;
import token.matcher.TokenTypeMatcher;
import token.matcher.chain.ChainTokenTypeMatcher;

class TokenMatcherUnitTest {
    private static final TokenTypeMatcher CHAIN = ChainTokenTypeMatcher.defaultChain();

    @Test
    @DisplayName(
            "Given: the default matcher chain | When: matching keywords | Then: returns correct"
                    + " TokenType")
    void tokenMatcher_whenMatchingKeywords_thenReturnsExpectedTokenType() {
        // Given: keyword strings
        // When & Then: matching keywords
        assertSuccess(TokenType.LET, CHAIN.match("let"));
        assertSuccess(TokenType.NUMBER, CHAIN.match("number"));
        assertSuccess(TokenType.PRINTLN, CHAIN.match("println"));
    }

    @Test
    @DisplayName(
            "Given: the default matcher chain | When: matching symbols and operators | Then:"
                    + " returns correct TokenType")
    void tokenMatcher_whenMatchingSymbols_thenReturnsExpectedTokenType() {
        // Given: symbol strings
        // When & Then: matching punctuation and operators
        assertSuccess(TokenType.PLUS, CHAIN.match("+"));
        assertSuccess(TokenType.COLON, CHAIN.match(":"));
        assertSuccess(TokenType.SEMICOLON, CHAIN.match(";"));
    }

    @Test
    @DisplayName(
            "Given: the default matcher chain | When: matching literals | Then: returns correct"
                    + " literal TokenType")
    void tokenMatcher_whenMatchingLiterals_thenReturnsExpectedTokenType() {
        // Given: literal representations
        // When & Then: matching numbers, strings, and booleans
        assertSuccess(TokenType.NUMBER_LITERAL, CHAIN.match("123"));
        assertSuccess(TokenType.NUMBER_LITERAL, CHAIN.match("3.14"));

        assertSuccess(TokenType.STRING_LITERAL, CHAIN.match("\"hello\""));
        assertSuccess(TokenType.STRING_LITERAL, CHAIN.match("'world'"));

        assertSuccess(TokenType.BOOLEAN_LITERAL, CHAIN.match("true"));
        assertSuccess(TokenType.BOOLEAN_LITERAL, CHAIN.match("false"));
    }

    @Test
    @DisplayName(
            "Given: the default matcher chain | When: matching identifiers | Then: returns"
                    + " TokenType.IDENTIFIER")
    void tokenMatcher_whenMatchingIdentifiers_thenReturnsIdentifierTokenType() {
        // Given: identifier string "myVariable"
        // When & Then: matching identifier
        assertSuccess(TokenType.IDENTIFIER, CHAIN.match("myVariable"));
    }

    @Test
    @DisplayName(
            "Given: the default matcher chain | When: matching invalid or empty input | Then:"
                    + " returns failure result")
    void tokenMatcher_whenMatchingInvalidOrEmptyInput_thenReturnsFailureResult() {
        // Given: invalid string and null/empty inputs
        // When & Then: assert failures with appropriate error descriptions
        assertFailure(CHAIN.match("123abcinvalid!!!"));
        assertNullOrEmptyFailure(CHAIN.match(null));
        assertNullOrEmptyFailure(CHAIN.match(""));
    }

    private void assertNullOrEmptyFailure(Result<TokenType> result) {
        switch (result) {
            case CorrectResult<TokenType> success ->
                    fail("Expected failure but got success: " + success.value());
            case IncorrectResult<TokenType> failure ->
                    assertTrue(failure.error().contains("Entrada vacía"));
        }
    }

    private void assertSuccess(TokenType expectedType, Result<TokenType> result) {
        switch (result) {
            case CorrectResult<TokenType>(var type) -> assertEquals(expectedType, type);
            case IncorrectResult<TokenType> failure ->
                    fail("Expected success but failed: " + failure.error());
        }
    }

    private void assertFailure(Result<TokenType> result) {
        switch (result) {
            case CorrectResult<TokenType> success ->
                    fail("Expected failure but got success: " + success.value());
            case IncorrectResult<TokenType> failure ->
                    assertTrue(failure.error().contains("Sin coincidencia"));
        }
    }
}
