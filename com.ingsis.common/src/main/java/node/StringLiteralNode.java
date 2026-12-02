/*
 * My Project
 */

package node;

import java.util.Collections;
import java.util.List;
import position.SourceRange;
import result.Result;

public record StringLiteralNode(String rawValue, SourceRange range) implements LiteralNode<String> {
    @Override
    public Result<String> value() {
        return Result.success(rawValue);
    }

    @Override
    public List<ExpressionNode> children() {
        return Collections.emptyList();
    }

    @Override
    public String symbol() {
        return rawValue;
    }
}
