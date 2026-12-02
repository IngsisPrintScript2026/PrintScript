/*
 * My Project
 */

package node;

import java.util.List;
import position.SourceRange;

public record ProgramNode(List<StatementNode> statements, SourceRange range) implements Node {

    public ProgramNode {
        statements = List.copyOf(statements);
    }

    @Override
    public String symbol() {
        return "PROGRAM";
    }

    @Override
    public List<StatementNode> children() {
        return statements;
    }
}
