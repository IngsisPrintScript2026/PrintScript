/*
 * My Project
 */

package node;

import java.util.List;
import position.SourceRange;

public record AssignNode(
        IdentifierNode identifierNode, ExpressionNode expressionNode, SourceRange range)
        implements StatementNode {

    @Override
    public String symbol() {
        return "=";
    }

    @Override
    public List<Node> children() {
        return List.of(identifierNode, expressionNode);
    }
}
