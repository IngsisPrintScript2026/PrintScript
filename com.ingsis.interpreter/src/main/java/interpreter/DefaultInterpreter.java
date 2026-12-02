/*
 * My Project
 */

package interpreter;

import builtin.DefaultFunctionRegistry;
import builtin.FunctionRegistry;
import builtin.provider.EnvProvider;
import builtin.provider.InputProvider;
import environment.Environment;
import evaluator.ExpressionEvaluator;
import executor.DefaultStatementExecutor;
import executor.StatementExecutor;
import iterator.IterationStep;
import iterator.SafeIterator;
import iterator.StageErrors;
import java.util.function.Consumer;
import node.ProgramNode;
import node.StatementNode;
import result.CorrectResult;
import result.IncorrectResult;
import result.Result;

// Última capa: no sabe de tokens, parser ni chequeo semántico. Recibe los nodos ya chequeados de
// forma lazy (quien la usa arma las capas de abajo) y ejecuta cada uno contra el entorno.
public class DefaultInterpreter implements Interpreter {
    private final StatementExecutor statementExecutor;

    public DefaultInterpreter(StatementExecutor statementExecutor) {
        this.statementExecutor = statementExecutor;
    }

    public DefaultInterpreter(Consumer<String> outputEmitter, FunctionRegistry functionRegistry) {
        this(new DefaultStatementExecutor(outputEmitter, functionRegistry));
    }

    public DefaultInterpreter(
            Consumer<String> outputEmitter, InputProvider inputProvider, EnvProvider envProvider) {
        this(outputEmitter, new DefaultFunctionRegistry(inputProvider, envProvider));
    }

    public DefaultInterpreter(ExpressionEvaluator expressionEvaluator, Consumer<String> output) {
        this(
                new DefaultStatementExecutor(
                        expressionEvaluator, new DefaultFunctionRegistry(), output));
    }

    public DefaultInterpreter(Consumer<String> outputEmitter) {
        this(outputEmitter, prompt -> "", System::getenv);
    }

    public DefaultInterpreter() {
        this(System.out::println);
    }

    // Consume los nodos de a uno: pide el siguiente recién después de ejecutar el anterior.
    @Override
    public Result<Void> interpret(SafeIterator<StatementNode> statements, Environment runtimeEnv) {
        SafeIterator<StatementNode> current = statements;
        statements = null; // no retener la cabeza: lo ya ejecutado queda libre para el GC
        while (true) {
            Result<IterationStep<StatementNode>> pulled = current.next();
            if (pulled instanceof IncorrectResult<IterationStep<StatementNode>>(String error)) {
                return StageErrors.isEndOfInput(error)
                        ? Result.success(null)
                        : Result.failure(error);
            }
            var step = ((CorrectResult<IterationStep<StatementNode>>) pulled).value();
            Result<Void> executed = statementExecutor.execute(step.value(), runtimeEnv);
            if (executed instanceof IncorrectResult<Void>(String error)) {
                return Result.failure(
                        StageErrors.labelled("Runtime", error, step.value().range().toString()));
            }
            current = step.nextStream();
        }
    }

    @Override
    public Result<Void> interpret(ProgramNode program) {
        return interpret(program, new Environment());
    }

    @Override
    public Result<Void> interpret(ProgramNode program, Environment globalEnv) {
        for (StatementNode statement : program.statements()) {
            Result<Void> execRes = statementExecutor.execute(statement, globalEnv);
            if (!execRes.isCorrect()) {
                String err = ((IncorrectResult<Void>) execRes).error();
                return Result.failure(
                        err.startsWith("Runtime error:") ? err : "Runtime error: " + err);
            }
        }
        return Result.success(null);
    }
}
