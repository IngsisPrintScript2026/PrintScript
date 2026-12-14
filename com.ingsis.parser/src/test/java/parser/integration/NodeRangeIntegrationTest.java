/*
 * My Project
 */

package parser.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.List;
import node.AssignNode;
import node.CallFunctionNode;
import node.DeclarationKeywordNode;
import node.Node;
import node.StatementNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import parser.support.Sources;
import position.Position;
import position.SourceRange;
import result.CorrectResult;
import result.IncorrectResult;
import version.Version;

class NodeRangeIntegrationTest {

    private static SourceRange range(int startLine, int startCol, int endLine, int endCol) {
        return new SourceRange(new Position(startLine, startCol), new Position(endLine, endCol));
    }

    private static StatementNode firstStatement(String source) {
        return switch (Sources.statements(Version.V_1_2, Sources.tokens(source))) {
            case CorrectResult<List<StatementNode>>(List<StatementNode> statements) ->
                    statements.get(0);
            case IncorrectResult<List<StatementNode>>(String error) ->
                    fail("Parsing failed: " + error);
        };
    }

    @Test
    @DisplayName(
            "Given: 'let x: number = 5;' | When: parsing it | Then: the declaration goes from"
                    + " 'let' to the semicolon")
    void declaration_whenParsed_thenSpansFromKeywordToSemicolon() {
        // Given
        String source = "let x: number = 5;";

        // When
        Node decl = firstStatement(source);

        // Then
        assertEquals(range(1, 1, 1, 18), decl.range());
    }

    @Test
    @DisplayName(
            "Given: 'x = 1 + 23;' | When: parsing it | Then: the assignment covers the whole"
                    + " statement and the operator covers both operands")
    void assignment_whenParsed_thenAssignmentAndOperatorHaveTheirSpans() {
        // Given
        String source = "x = 1 + 23;";

        // When
        AssignNode assign = (AssignNode) firstStatement(source);

        // Then
        assertEquals(range(1, 1, 1, 11), assign.range());
        assertEquals(range(1, 5, 1, 10), assign.expressionNode().range());
    }

    @Test
    @DisplayName(
            "Given: 'println(1 + 2);' | When: parsing it | Then: the call statement goes from"
                    + " the function name to the semicolon, like any other statement")
    void callStatement_whenParsed_thenSpansFromNameToSemicolon() {
        // Given
        String source = "println(1 + 2);";

        // When
        CallFunctionNode call = (CallFunctionNode) firstStatement(source);

        // Then
        assertEquals(range(1, 1, 1, 15), call.range());
    }

    @Test
    @DisplayName(
            "Given: a call nested in a declaration | When: parsing it | Then: the nested call"
                    + " goes from the function name to the closing parenthesis")
    void nestedCall_whenParsed_thenSpansFromNameToClosingParenthesis() {
        // Given
        String source = "let x: string = readInput(\"a\");";

        // When
        DeclarationKeywordNode declaration = (DeclarationKeywordNode) firstStatement(source);

        // Then
        assertEquals(range(1, 17, 1, 30), declaration.expressionNode().range());
    }

    @Test
    @DisplayName(
            "Given: an if/else over several lines | When: parsing it | Then: the if goes from"
                    + " 'if' to the closing brace of the else block")
    void ifElse_whenParsed_thenSpansUntilTheElseClosingBrace() {
        // Given
        String source = "if (true) {\n  x = 1;\n} else {\n  x = 2;\n}";

        // When
        Node ifNode = firstStatement(source);

        // Then
        assertEquals(range(1, 1, 5, 1), ifNode.range());
    }

    @Test
    @DisplayName(
            "Given: an if without else | When: parsing it | Then: the if goes from 'if' to the"
                    + " closing brace of its block")
    void ifWithoutElse_whenParsed_thenSpansUntilItsClosingBrace() {
        // Given
        String source = "if (true) {\n  x = 1;\n}\nx = 2;";

        // When
        Node ifNode = firstStatement(source);

        // Then
        assertEquals(range(1, 1, 3, 1), ifNode.range());
    }

    @Test
    @DisplayName(
            "Given: a while loop over several lines | When: parsing it | Then: the while goes"
                    + " from 'while' to the closing brace")
    void while_whenParsed_thenSpansUntilTheClosingBrace() {
        // Given
        String source = "while (true) {\n  x = 1;\n}";

        // When
        Node whileNode = firstStatement(source);

        // Then
        assertEquals(range(1, 1, 3, 1), whileNode.range());
    }
}
