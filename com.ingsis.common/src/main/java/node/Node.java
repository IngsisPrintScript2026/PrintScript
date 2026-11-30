/*
 * My Project
 */

package node;

import java.util.List;
import position.Position;
import position.SourceRange;

public sealed interface Node permits ProgramNode, StatementNode {
    Integer line();

    Integer column();

    String symbol();

    List<? extends Node> children();

    default SourceRange range() {
        return SourceRange.at(new Position(line(), column()));
    }
}
