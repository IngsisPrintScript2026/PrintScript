/*
 * My Project
 */

package common.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;
import node.AssignNode;
import node.DeclarationKeywordNode;
import node.IdentifierNode;
import node.NilExpressionNode;
import node.NumberLiteralNode;
import node.OperatorNode;
import node.ProgramNode;
import node.expression.literal.DataType;
import node.expression.operator.OperatorType;
import node.factory.NodeFactory;
import node.keyword.declaration.DeclarationInfo;
import node.keyword.declaration.DeclarationType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import position.Position;
import position.SourceRange;
import token.Token;
import token.TokenType;

class NodeRangeUnitTest {

    private static SourceRange range(int startLine, int startCol, int endLine, int endCol) {
        return new SourceRange(new Position(startLine, startCol), new Position(endLine, endCol));
    }

    private static Token token(TokenType type, String value, int line, int column) {
        return new Token(
                type,
                value,
                new Position(line, column),
                new Position(line, column + value.length() - 1));
    }

    @Test
    @DisplayName(
            "Given: two ranges | When: covering them | Then: goes from the start of the first to"
                    + " the end of the last")
    void covering_whenTwoRanges_thenSpansFromFirstStartToLastEnd() {
        // Given
        SourceRange first = range(1, 3, 1, 5);
        SourceRange last = range(2, 1, 2, 8);

        // When
        SourceRange covered = SourceRange.covering(first, last);

        // Then
        assertEquals(range(1, 3, 2, 8), covered);
    }

    @Test
    @DisplayName(
            "Given: identifier token 'my_name' at 2:5 | When: creating its node | Then: the node"
                    + " keeps the token range, 2:5 to 2:11")
    void identifier_whenCreatedFromToken_thenKeepsTheTokenRange() {
        // Given
        Token name = token(TokenType.IDENTIFIER, "my_name", 2, 5);

        // When
        IdentifierNode id = NodeFactory.createIdentifier(name);

        // Then
        assertEquals(range(2, 5, 2, 11), id.range());
        assertEquals(2, id.line());
        assertEquals(5, id.column());
    }

    @Test
    @DisplayName(
            "Given: a + 10 with 'a' at 1:9 | When: creating the operator | Then: goes from the"
                    + " left operand start to the right operand end")
    void operator_whenCreated_thenSpansBothOperands() {
        // Given
        IdentifierNode left = NodeFactory.createIdentifier(token(TokenType.IDENTIFIER, "a", 1, 9));
        NumberLiteralNode right = new NumberLiteralNode(BigDecimal.TEN, range(1, 13, 1, 14));

        // When
        OperatorNode sum = NodeFactory.createOperator(OperatorType.PLUS, left, right);

        // Then
        assertEquals(range(1, 9, 1, 14), sum.range());
    }

    @Test
    @DisplayName(
            "Given: 'let x: number = 5;' | When: creating the declaration | Then: goes from the"
                    + " keyword to the semicolon")
    void declaration_whenCreated_thenSpansFromKeywordToSemicolon() {
        // Given
        Token let = token(TokenType.LET, "let", 1, 1);
        IdentifierNode id = NodeFactory.createIdentifier(token(TokenType.IDENTIFIER, "x", 1, 5));
        NumberLiteralNode five = new NumberLiteralNode(new BigDecimal("5"), range(1, 17, 1, 17));
        Token semicolon = token(TokenType.SEMICOLON, ";", 1, 18);

        // When
        DeclarationKeywordNode decl =
                NodeFactory.createDeclaration(
                        new DeclarationInfo(DeclarationType.LET, DataType.NUMBER, let),
                        id,
                        five,
                        semicolon);

        // Then
        assertEquals(range(1, 1, 1, 18), decl.range());
    }

    @Test
    @DisplayName(
            "Given: 'x = 5;' | When: creating the assignment | Then: goes from the identifier to"
                    + " the semicolon")
    void assign_whenCreated_thenSpansFromIdentifierToSemicolon() {
        // Given
        IdentifierNode id = NodeFactory.createIdentifier(token(TokenType.IDENTIFIER, "x", 3, 1));
        NumberLiteralNode five = new NumberLiteralNode(new BigDecimal("5"), range(3, 5, 3, 5));
        Token semicolon = token(TokenType.SEMICOLON, ";", 3, 6);

        // When
        AssignNode assign = NodeFactory.createAssign(id, five, semicolon);

        // Then
        assertEquals(range(3, 1, 3, 6), assign.range());
    }

    @Test
    @DisplayName(
            "Given: a program with statements and an empty one | When: creating them | Then: the"
                    + " first covers all statements and the empty one sits at 1:1")
    void program_whenCreated_thenCoversItsStatements() {
        // Given
        IdentifierNode first = NodeFactory.createIdentifier(token(TokenType.IDENTIFIER, "a", 1, 1));
        IdentifierNode last = NodeFactory.createIdentifier(token(TokenType.IDENTIFIER, "bc", 4, 2));

        // When
        ProgramNode program = NodeFactory.createProgram(List.of(first, last));
        ProgramNode empty = NodeFactory.createProgram(List.of());

        // Then
        assertEquals(range(1, 1, 4, 3), program.range());
        assertEquals(SourceRange.at(1, 1), empty.range());
    }

    @Test
    @DisplayName(
            "Given: a nil expression | When: asking its position | Then: it is unknown and line"
                    + " and column fall back to -1")
    void nil_whenAskedForPosition_thenIsUnknown() {
        // Given
        NilExpressionNode nil = new NilExpressionNode();

        // When / Then
        assertEquals("at an unknown position", nil.range().toString());
        assertEquals(-1, nil.line());
        assertEquals(-1, nil.column());
    }
}
