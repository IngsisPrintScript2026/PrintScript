/*
 * My Project
 */

package node;

import java.util.List;
import node.expression.operator.OperatorType;
import position.SourceRange;

public record OperatorNode(
        OperatorType operatorType, ExpressionNode left, ExpressionNode right, SourceRange range)
        implements ExpressionNode {
    @Override
    public String symbol() {
        return operatorType.symbol();
    }

    @Override
    public List<ExpressionNode> children() {
        return List.of(left, right);
    }
}
