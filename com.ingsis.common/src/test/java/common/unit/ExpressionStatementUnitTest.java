/*
 * My Project
 */

package common.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Stream;
import node.BooleanLiteralNode;
import node.CallFunctionNode;
import node.ExpressionNode;
import node.IdentifierNode;
import node.NilExpressionNode;
import node.NumberLiteralNode;
import node.OperatorNode;
import node.StringLiteralNode;
import node.expression.operator.OperatorType;
import node.factory.NodeFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import position.Position;
import position.SourceRange;
import token.Token;
import token.TokenType;

class ExpressionStatementUnitTest {
    private static final SourceRange EXPR = new SourceRange(new Position(1, 1), new Position(1, 9));
    private static final Token SEMICOLON = new Token(TokenType.SEMICOLON, ";", new Position(1, 10));

    static Stream<ExpressionNode> expressions() {
        IdentifierNode id = new IdentifierNode("x", EXPR);
        return Stream.of(
                new CallFunctionNode(new IdentifierNode("println", EXPR), List.of(id), EXPR),
                new OperatorNode(OperatorType.PLUS, id, id, EXPR),
                id,
                new NumberLiteralNode(BigDecimal.ONE, EXPR),
                new StringLiteralNode("a", EXPR),
                new BooleanLiteralNode(true, EXPR));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("expressions")
    @DisplayName(
            "Given: an expression used as a statement | When: creating the statement | Then: it"
                    + " keeps its content and its range covers the ';'")
    void createExpressionStatement_whenExpression_thenRangeCoversSemicolon(ExpressionNode expr) {
        // When
        ExpressionNode statement = NodeFactory.createExpressionStatement(expr, SEMICOLON);

        // Then
        assertEquals(expr.getClass(), statement.getClass());
        assertEquals(expr.symbol(), statement.symbol());
        assertEquals(new SourceRange(new Position(1, 1), new Position(1, 10)), statement.range());
    }

    @Test
    @DisplayName(
            "Given: a nil expression | When: creating the statement | Then: it is returned as is")
    void createExpressionStatement_whenNil_thenReturnsSameNode() {
        NilExpressionNode nil = new NilExpressionNode();
        assertSame(nil, NodeFactory.createExpressionStatement(nil, SEMICOLON));
    }
}
