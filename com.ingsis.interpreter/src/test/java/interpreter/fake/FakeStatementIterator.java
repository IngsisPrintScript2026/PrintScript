/*
 * My Project
 */

package interpreter.fake;

import iterator.IterationStep;
import iterator.SafeIterator;
import iterator.StageErrors;
import java.util.List;
import node.StatementNode;
import result.Result;

// Iterador persistente sobre una lista de nodos; al agotarse devuelve "EOF" o el error indicado.
public final class FakeStatementIterator implements SafeIterator<StatementNode> {
    private final List<StatementNode> statements;
    private final int index;
    private final String endError;

    private FakeStatementIterator(List<StatementNode> statements, int index, String endError) {
        this.statements = statements;
        this.index = index;
        this.endError = endError;
    }

    public static FakeStatementIterator of(StatementNode... statements) {
        return new FakeStatementIterator(List.of(statements), 0, StageErrors.END_OF_INPUT);
    }

    public static FakeStatementIterator failingAfter(String error, StatementNode... statements) {
        return new FakeStatementIterator(List.of(statements), 0, error);
    }

    @Override
    public Result<IterationStep<StatementNode>> next() {
        if (index >= statements.size()) {
            return Result.failure(endError);
        }
        return Result.success(
                new IterationStep<>(
                        statements.get(index),
                        new FakeStatementIterator(statements, index + 1, endError)));
    }
}
