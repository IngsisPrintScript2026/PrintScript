/*
 * My Project
 */

package node;

import java.util.Collections;
import java.util.List;
import position.SourceRange;

public record IdentifierNode(String name, SourceRange range) implements ExpressionNode {

    @Override
    public List<ExpressionNode> children() {
        return Collections.emptyList();
    }

    @Override
    public String symbol() {
        return name;
    }
}
