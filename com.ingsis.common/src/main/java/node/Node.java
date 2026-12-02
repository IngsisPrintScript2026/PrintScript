/*
 * My Project
 */

package node;

import java.util.List;
import position.Position;
import position.SourceRange;

public sealed interface Node permits ProgramNode, StatementNode {
    SourceRange range();

    String symbol();

    List<? extends Node> children();

    default Integer line() {
        Position start = range().start();
        return start != null ? start.line() : -1;
    }

    default Integer column() {
        Position start = range().start();
        return start != null ? start.column() : -1;
    }
}
