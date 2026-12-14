/*
 * My Project
 */

package parser.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import iterator.IterationStep;
import java.math.BigDecimal;
import java.util.List;
import node.AssignNode;
import node.CallFunctionNode;
import node.DeclarationKeywordNode;
import node.ExpressionNode;
import node.NumberLiteralNode;
import node.StatementNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import parser.support.Sources;
import position.Position;
import result.CorrectResult;
import result.IncorrectResult;
import result.Result;
import syntactic.Parser;
import syntactic.parser.ParserFactory;
import syntactic.parser.literal.IdentifierParser;
import syntactic.parser.literal.NumberLiteralParser;
import syntactic.parser.literal.StringLiteralParser;
import syntactic.parser.root.AssignParser;
import syntactic.parser.root.FunctionParser;
import token.Token;
import token.TokenType;
import tokenstream.TokenStreamAdapter;
import version.Version;

class StatementParserIntegrationTest {

    private final Position pos = new Position(1, 1);

    private static <T extends ExpressionNode> Parser<ExpressionNode> asExprParser(
            Parser<T> parser) {
        return stream -> {
            Result<IterationStep<T>> res = parser.parse(stream);
            if (res.isCorrect()) {
                IterationStep<T> step = ((CorrectResult<IterationStep<T>>) res).value();
                return Result.success(new IterationStep<>(step.value(), step.next()));
            }
            return Result.failure(((IncorrectResult<IterationStep<T>>) res).error());
        };
    }

    @Test
    @DisplayName(
            "Given: the statement parser | When: parsing let declaration | Then: emits a"
                    + " DeclarationKeywordNode")
    void statementParser_whenParsingLetDeclaration_thenEmitsDeclaration() {
        // Given: tokens for "let x: number = 42;"
        List<Token> tokens =
                List.of(
                        new Token(TokenType.LET, "let", pos, pos),
                        new Token(TokenType.IDENTIFIER, "x", pos, pos),
                        new Token(TokenType.COLON, ":", pos, pos),
                        new Token(TokenType.NUMBER, "number", pos, pos),
                        new Token(TokenType.EQUAL, "=", pos, pos),
                        new Token(TokenType.NUMBER_LITERAL, "42", pos, pos),
                        new Token(TokenType.SEMICOLON, ";", pos, pos));

        TokenStreamAdapter tokenStream = new TokenStreamAdapter(tokens, 0);
        Parser<StatementNode> parser = ParserFactory.createParser(Version.V_1_0);

        // When: parsing token stream
        Result<IterationStep<StatementNode>> result = parser.parse(tokenStream);

        // Then: a declaration statement with identifier "x" and value 42
        assertTrue(result.isCorrect());
        StatementNode statement =
                ((CorrectResult<IterationStep<StatementNode>>) result).value().value();

        assertTrue(statement instanceof DeclarationKeywordNode);
        DeclarationKeywordNode decl = (DeclarationKeywordNode) statement;
        assertEquals("x", decl.identifierNode().name());
        assertTrue(decl.expressionNode() instanceof NumberLiteralNode);
        assertEquals(new BigDecimal("42"), ((NumberLiteralNode) decl.expressionNode()).rawValue());
    }

    @Test
    @DisplayName(
            "Given: the syntactic layer | When: parsing a whole token stream | Then: emits every"
                    + " statement")
    void syntacticLayer_whenParsingWholeStream_thenEmitsEveryStatement() {
        // Given: tokens for "let x: number = 42;"
        List<Token> tokens =
                List.of(
                        new Token(TokenType.LET, "let", pos, pos),
                        new Token(TokenType.IDENTIFIER, "x", pos, pos),
                        new Token(TokenType.COLON, ":", pos, pos),
                        new Token(TokenType.NUMBER, "number", pos, pos),
                        new Token(TokenType.EQUAL, "=", pos, pos),
                        new Token(TokenType.NUMBER_LITERAL, "42", pos, pos),
                        new Token(TokenType.SEMICOLON, ";", pos, pos));

        TokenStreamAdapter tokenStream = new TokenStreamAdapter(tokens, 0);

        // When: parsing every statement
        Result<List<StatementNode>> result = Sources.statements(Version.V_1_0, tokenStream);

        // Then: returns the single statement
        assertTrue(result.isCorrect());
        assertEquals(1, ((CorrectResult<List<StatementNode>>) result).value().size());
    }

    @Test
    @DisplayName(
            "Given: AssignParser | When: parsing valid assignment and invalid assignment | Then:"
                    + " emits AssignNode or fails")
    void assignParser_whenParsingAssignment_thenEmitsAssignNodeOrFails() {
        // Given: AssignParser and tokens for "x = 10;"
        AssignParser assignParser =
                new AssignParser(new IdentifierParser(), asExprParser(new NumberLiteralParser()));

        List<Token> tokens =
                List.of(
                        new Token(TokenType.IDENTIFIER, "x", pos, pos),
                        new Token(TokenType.EQUAL, "=", pos, pos),
                        new Token(TokenType.NUMBER_LITERAL, "10", pos, pos),
                        new Token(TokenType.SEMICOLON, ";", pos, pos));
        TokenStreamAdapter stream = new TokenStreamAdapter(tokens, 0);

        // When: parsing valid assignment
        Result<IterationStep<AssignNode>> result = assignParser.parse(stream);

        // Then: emits AssignNode with name "x"
        assertTrue(result.isCorrect());
        AssignNode node = ((CorrectResult<IterationStep<AssignNode>>) result).value().value();
        assertEquals("x", node.identifierNode().name());

        // When & Then: invalid assignment without equal fails
        List<Token> badTokens =
                List.of(
                        new Token(TokenType.IDENTIFIER, "x", pos, pos),
                        new Token(TokenType.SEMICOLON, ";", pos, pos));
        assertFalse(assignParser.parse(new TokenStreamAdapter(badTokens, 0)).isCorrect());
    }

    @Test
    @DisplayName(
            "Given: FunctionParser | When: parsing println call | Then: emits CallFunctionNode or"
                    + " fails on syntax error")
    void functionParser_whenParsingPrintlnCall_thenEmitsCallFunctionNodeOrFails() {
        // Given: FunctionParser and tokens for println("hello");
        FunctionParser functionParser =
                new FunctionParser(new IdentifierParser(), asExprParser(new StringLiteralParser()));

        List<Token> tokens =
                List.of(
                        new Token(TokenType.PRINTLN, "println", pos, pos),
                        new Token(TokenType.LPAREN, "(", pos, pos),
                        new Token(TokenType.STRING_LITERAL, "\"hello\"", pos, pos),
                        new Token(TokenType.RPAREN, ")", pos, pos),
                        new Token(TokenType.SEMICOLON, ";", pos, pos));
        TokenStreamAdapter stream = new TokenStreamAdapter(tokens, 0);

        // When: parsing valid function call
        Result<IterationStep<CallFunctionNode>> result = functionParser.parse(stream);

        // Then: emits CallFunctionNode with name "println"
        assertTrue(result.isCorrect());
        CallFunctionNode node =
                ((CorrectResult<IterationStep<CallFunctionNode>>) result).value().value();
        assertEquals("println", node.identifierNode().name());

        // When & Then: missing right parenthesis fails
        List<Token> badTokens =
                List.of(
                        new Token(TokenType.PRINTLN, "println", pos, pos),
                        new Token(TokenType.LPAREN, "(", pos, pos),
                        new Token(TokenType.STRING_LITERAL, "\"hello\"", pos, pos),
                        new Token(TokenType.SEMICOLON, ";", pos, pos));
        assertFalse(functionParser.parse(new TokenStreamAdapter(badTokens, 0)).isCorrect());
    }

    @Test
    @DisplayName(
            "Given: statement parser error handling | When: stream is null, empty, or contains"
                    + " invalid syntax | Then: fails with syntactic error")
    void statementParser_whenStreamIsInvalidOrEmpty_thenFailsGracefully() {
        // Given: the statement parser
        Parser<StatementNode> parser = ParserFactory.createParser(Version.V_1_0);

        // When & Then: null and empty stream fail
        assertFalse(parser.parse(null).isCorrect());
        assertFalse(parser.parse(new TokenStreamAdapter(List.of(), 0)).isCorrect());

        // When & Then: invalid consecutive semicolons fail
        List<Token> invalidTokens =
                List.of(
                        new Token(TokenType.SEMICOLON, ";", pos, pos),
                        new Token(TokenType.SEMICOLON, ";", pos, pos));
        assertFalse(
                Sources.statements(Version.V_1_0, new TokenStreamAdapter(invalidTokens, 0))
                        .isCorrect());
        assertFalse(parser.parse(new TokenStreamAdapter(invalidTokens, 0)).isCorrect());
    }
}
