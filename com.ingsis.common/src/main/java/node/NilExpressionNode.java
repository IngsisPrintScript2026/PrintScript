/*
 * My Project
 */

package node;

import java.util.Collections;
import java.util.List;
import position.SourceRange;

public record NilExpressionNode() implements ExpressionNode {
    private static final SourceRange UNKNOWN = new SourceRange(null, null);

    @Override
    public List<ExpressionNode> children() {
        return Collections.emptyList();
    }

    @Override
    public String symbol() {
        return "NIL";
    }

    @Override
    public SourceRange range() {
        return UNKNOWN;
    }
}
