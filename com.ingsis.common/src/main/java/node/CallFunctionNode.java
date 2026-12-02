/*
 * My Project
 */

package node;

import java.util.ArrayList;
import java.util.List;
import position.SourceRange;

public record CallFunctionNode(
        IdentifierNode identifierNode, List<ExpressionNode> argumentNodes, SourceRange range)
        implements ExpressionNode {

    public CallFunctionNode {
        argumentNodes = List.copyOf(argumentNodes);
    }

    @Override
    public List<ExpressionNode> children() {
        List<ExpressionNode> children = new ArrayList<>();
        children.add(identifierNode);
        children.addAll(argumentNodes);
        return children;
    }

    @Override
    public String symbol() {
        return identifierNode.name();
    }
}
