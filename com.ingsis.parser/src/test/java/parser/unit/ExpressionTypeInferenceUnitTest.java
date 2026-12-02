/*
 * My Project
 */

package parser.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.BigDecimal;
import java.util.List;
import node.BooleanLiteralNode;
import node.CallFunctionNode;
import node.IdentifierNode;
import node.NilExpressionNode;
import node.NumberLiteralNode;
import node.OperatorNode;
import node.StringLiteralNode;
import node.expression.literal.DataType;
import node.expression.operator.OperatorType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import position.SourceRange;
import result.CorrectResult;
import semantic.environment.SemanticEnvironment;
import semantic.evaluator.ExpressionTypeInference;

class ExpressionTypeInferenceUnitTest {

    @Test
    @DisplayName(
            "Given: ExpressionTypeInference | When: inferring literals, operators, and functions |"
                    + " Then: resolves correct DataType or fails appropriately")
    void typeInference_whenInferringExpressions_thenResolvesExpectedDataTypes() {
        // Given: ExpressionTypeInference and SemanticEnvironment with typed variables
        ExpressionTypeInference inferencer = new ExpressionTypeInference();
        SemanticEnvironment env = new SemanticEnvironment();
        env = env.define("numVar", DataType.NUMBER, true, true);
        env = env.define("strVar", DataType.STRING, true, true);
        env = env.define("boolVar", DataType.BOOLEAN, true, true);

        // When & Then: inferring literal types
        assertEquals(
                DataType.NUMBER,
                ((CorrectResult<DataType>)
                                inferencer.inferType(
                                        new NumberLiteralNode(BigDecimal.TEN, SourceRange.at(1, 1)),
                                        env))
                        .value());
        assertEquals(
                DataType.STRING,
                ((CorrectResult<DataType>)
                                inferencer.inferType(
                                        new StringLiteralNode("s", SourceRange.at(1, 1)), env))
                        .value());
        assertEquals(
                DataType.BOOLEAN,
                ((CorrectResult<DataType>)
                                inferencer.inferType(
                                        new BooleanLiteralNode(true, SourceRange.at(1, 1)), env))
                        .value());
        assertFalse(inferencer.inferType(new NilExpressionNode(), env).isCorrect());

        // When & Then: inferring identifier types
        assertEquals(
                DataType.NUMBER,
                ((CorrectResult<DataType>)
                                inferencer.inferType(
                                        new IdentifierNode("numVar", SourceRange.at(1, 1)), env))
                        .value());
        assertFalse(
                inferencer
                        .inferType(new IdentifierNode("unknown", SourceRange.at(1, 1)), env)
                        .isCorrect());

        // When & Then: PLUS operator with string concatenation and numeric addition
        OperatorNode strPlusNum =
                new OperatorNode(
                        OperatorType.PLUS,
                        new StringLiteralNode("a", SourceRange.at(1, 1)),
                        new NumberLiteralNode(BigDecimal.ONE, SourceRange.at(1, 1)),
                        SourceRange.at(1, 1));
        assertEquals(
                DataType.STRING,
                ((CorrectResult<DataType>) inferencer.inferType(strPlusNum, env)).value());

        OperatorNode numPlusNum =
                new OperatorNode(
                        OperatorType.PLUS,
                        new NumberLiteralNode(BigDecimal.ONE, SourceRange.at(1, 1)),
                        new NumberLiteralNode(BigDecimal.TEN, SourceRange.at(1, 1)),
                        SourceRange.at(1, 1));
        assertEquals(
                DataType.NUMBER,
                ((CorrectResult<DataType>) inferencer.inferType(numPlusNum, env)).value());

        // Incompatible operands
        OperatorNode badPlus =
                new OperatorNode(
                        OperatorType.PLUS,
                        new BooleanLiteralNode(true, SourceRange.at(1, 1)),
                        new NumberLiteralNode(BigDecimal.TEN, SourceRange.at(1, 1)),
                        SourceRange.at(1, 1));
        assertFalse(inferencer.inferType(badPlus, env).isCorrect());

        // Numeric minus
        OperatorNode minus =
                new OperatorNode(
                        OperatorType.MINUS,
                        new NumberLiteralNode(BigDecimal.TEN, SourceRange.at(1, 1)),
                        new NumberLiteralNode(BigDecimal.ONE, SourceRange.at(1, 1)),
                        SourceRange.at(1, 1));
        assertEquals(
                DataType.NUMBER,
                ((CorrectResult<DataType>) inferencer.inferType(minus, env)).value());

        OperatorNode badMinus =
                new OperatorNode(
                        OperatorType.MINUS,
                        new StringLiteralNode("a", SourceRange.at(1, 1)),
                        new NumberLiteralNode(BigDecimal.ONE, SourceRange.at(1, 1)),
                        SourceRange.at(1, 1));
        assertFalse(inferencer.inferType(badMinus, env).isCorrect());

        // Function calls
        CallFunctionNode readInput =
                new CallFunctionNode(
                        new IdentifierNode("readInput", SourceRange.at(1, 1)),
                        List.of(),
                        SourceRange.at(1, 1));
        assertNull(((CorrectResult<DataType>) inferencer.inferType(readInput, env)).value());

        CallFunctionNode customFn =
                new CallFunctionNode(
                        new IdentifierNode("println", SourceRange.at(1, 1)),
                        List.of(),
                        SourceRange.at(1, 1));
        assertEquals(
                DataType.STRING,
                ((CorrectResult<DataType>) inferencer.inferType(customFn, env)).value());
    }
}
