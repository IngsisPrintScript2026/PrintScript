/*
 * My Project
 */

package semantic;

import iterator.IterationStep;
import iterator.SafeIterator;
import iterator.StageErrors;
import java.util.function.Consumer;
import node.StatementNode;
import result.CorrectResult;
import result.IncorrectResult;
import result.Result;
import semantic.environment.SemanticEnvironment;

// Capa semántica lazy: pide un nodo a la capa de abajo, lo chequea contra su entorno y lo deja
// pasar junto con un iterador nuevo que lleva el entorno actualizado. onChecked avisa ese entorno
// a quien lo necesite (el SCA por sentencia, el REPL al final).
public final class SemanticIterator implements SafeIterator<StatementNode> {
    private final SafeIterator<StatementNode> upstream;
    private final SemanticChecker checker;
    private final SemanticEnvironment env;
    private final Consumer<SemanticEnvironment> onChecked;

    public SemanticIterator(
            SafeIterator<StatementNode> upstream,
            SemanticChecker checker,
            SemanticEnvironment env,
            Consumer<SemanticEnvironment> onChecked) {
        this.upstream = upstream;
        this.checker = checker;
        this.env = env;
        this.onChecked = onChecked;
    }

    public SemanticIterator(
            SafeIterator<StatementNode> upstream,
            SemanticChecker checker,
            SemanticEnvironment env) {
        this(upstream, checker, env, updated -> {});
    }

    public SemanticEnvironment environment() {
        return env;
    }

    @Override
    public Result<IterationStep<StatementNode>> next() {
        return switch (upstream.next()) {
            case IncorrectResult<IterationStep<StatementNode>>(String error) ->
                    Result.failure(error);
            case CorrectResult<IterationStep<StatementNode>>(var step) -> check(step);
        };
    }

    private Result<IterationStep<StatementNode>> check(IterationStep<StatementNode> step) {
        StatementNode statement = step.value();
        return switch (checker.checkNode(statement, env)) {
            case IncorrectResult<SemanticEnvironment>(String error) ->
                    Result.failure(
                            StageErrors.labelled("Semantic", error, statement.range().toString()));
            case CorrectResult<SemanticEnvironment>(SemanticEnvironment updated) -> {
                onChecked.accept(updated);
                yield Result.success(
                        new IterationStep<>(
                                statement,
                                new SemanticIterator(
                                        step.nextStream(), checker, updated, onChecked)));
            }
        };
    }
}
