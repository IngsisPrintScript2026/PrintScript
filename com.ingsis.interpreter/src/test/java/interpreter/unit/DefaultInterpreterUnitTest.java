/*
 * My Project
 */

package interpreter.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import environment.Environment;
import executor.DefaultStatementExecutor;
import interpreter.DefaultInterpreter;
import interpreter.fake.FakeEnvProvider;
import interpreter.fake.FakeInputProvider;
import interpreter.fake.FakeStatementExecutor;
import interpreter.fake.FakeStatementIterator;
import interpreter.fake.SpyOutput;
import interpreter.fake.StubExpressionEvaluator;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import node.CallFunctionNode;
import node.DeclarationKeywordNode;
import node.ExpressionNode;
import node.IdentifierNode;
import node.ProgramNode;
import node.StatementNode;
import node.StringLiteralNode;
import node.expression.literal.DataType;
import node.keyword.declaration.DeclarationType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import position.SourceRange;
import result.IncorrectResult;
import result.Result;

class DefaultInterpreterUnitTest {

    private static CallFunctionNode println(ExpressionNode argument) {
        return new CallFunctionNode(
                new IdentifierNode("println", SourceRange.at(1, 1)),
                List.of(argument),
                SourceRange.at(1, 1));
    }

    private static CallFunctionNode println(String text) {
        return println(new StringLiteralNode(text, SourceRange.at(1, 1)));
    }

    private static ProgramNode program(StatementNode... statements) {
        return new ProgramNode(List.of(statements), SourceRange.at(1, 1));
    }

    private static <T> String errorOf(Result<T> result) {
        assertFalse(result.isCorrect(), () -> "expected failure but was " + result);
        return ((IncorrectResult<T>) result).error();
    }

    @Test
    @DisplayName(
            "Given: a program with two statements | When: interpreting it | Then: both are"
                    + " executed in order")
    void interpreter_whenInterpretingProgram_thenExecutesEveryStatementInOrder() {
        // Given
        FakeStatementExecutor executor = FakeStatementExecutor.succeeding();
        StatementNode first = println("a");
        StatementNode second = println("b");

        // When
        Result<Void> result = new DefaultInterpreter(executor).interpret(program(first, second));

        // Then
        assertTrue(result.isCorrect());
        assertEquals(List.of(first, second), executor.executed());
    }

    @Test
    @DisplayName(
            "Given: an executor that fails | When: interpreting a program | Then: the error is"
                    + " prefixed with 'Runtime error:'")
    void interpreter_whenProgramStatementFails_thenPrefixesRuntimeError() {
        // Given
        FakeStatementExecutor executor = FakeStatementExecutor.failingWith("Division by zero");

        // When
        Result<Void> result = new DefaultInterpreter(executor).interpret(program(println("x")));

        // Then
        assertEquals("Runtime error: Division by zero", errorOf(result));
    }

    @Test
    @DisplayName(
            "Given: an error already prefixed with 'Runtime error:' | When: interpreting | Then:"
                    + " the prefix is not duplicated")
    void interpreter_whenErrorAlreadyPrefixed_thenKeepsSinglePrefix() {
        // Given
        FakeStatementExecutor executor = FakeStatementExecutor.failingWith("Runtime error: oops");

        // When
        Result<Void> result = new DefaultInterpreter(executor).interpret(program(println("x")));

        // Then
        assertEquals("Runtime error: oops", errorOf(result));
    }

    @Test
    @DisplayName(
            "Given: the first statement fails | When: interpreting a program | Then: the next"
                    + " statements are not executed")
    void interpreter_whenStatementFails_thenStopsExecution() {
        // Given
        FakeStatementExecutor executor = FakeStatementExecutor.failingWith("bad");

        // When
        new DefaultInterpreter(executor).interpret(program(println("a"), println("b")));

        // Then
        assertEquals(1, executor.executed().size());
    }

    @Test
    @DisplayName(
            "Given: a global environment | When: interpreting a declaration | Then: the variable"
                    + " ends up in that environment")
    void interpreter_whenInterpretingWithEnvironment_thenUsesIt() {
        // Given
        Environment env = new Environment();
        DeclarationKeywordNode declaration =
                new DeclarationKeywordNode(
                        DeclarationType.LET,
                        new IdentifierNode("x", SourceRange.at(1, 1)),
                        new StringLiteralNode("v", SourceRange.at(1, 1)),
                        DataType.STRING,
                        SourceRange.at(1, 1));

        // When
        new DefaultInterpreter(new SpyOutput()).interpret(program(declaration), env);

        // Then
        assertEquals("v", env.get("x").value());
    }

    @Test
    @DisplayName(
            "Given: an iterator that ends right away | When: interpreting it | Then: succeeds"
                    + " without executing anything")
    void interpreter_whenIteratorIsEmpty_thenSucceeds() {
        // Given
        FakeStatementExecutor executor = FakeStatementExecutor.succeeding();

        // When
        Result<Void> result =
                new DefaultInterpreter(executor)
                        .interpret(FakeStatementIterator.of(), new Environment());

        // Then
        assertTrue(result.isCorrect());
        assertTrue(executor.executed().isEmpty());
    }

    @Test
    @DisplayName(
            "Given: an upstream layer that fails after one statement | When: interpreting | Then:"
                    + " the first statement runs and the upstream error is returned untouched")
    void interpreter_whenUpstreamFails_thenPropagatesErrorUntouched() {
        // Given
        FakeStatementExecutor executor = FakeStatementExecutor.succeeding();
        String upstreamError = "Semantic error: Type mismatch [from line 2, column 1]";

        // When
        Result<Void> result =
                new DefaultInterpreter(executor)
                        .interpret(
                                FakeStatementIterator.failingAfter(upstreamError, println("a")),
                                new Environment());

        // Then
        assertEquals(upstreamError, errorOf(result));
        assertEquals(1, executor.executed().size());
    }

    @Test
    @DisplayName(
            "Given: an executor that fails | When: interpreting an iterator | Then: reports a"
                    + " runtime error with the statement range and stops")
    void interpreter_whenExecutorFails_thenReportsRuntimeErrorWithRange() {
        // Given
        DefaultInterpreter interpreter =
                new DefaultInterpreter(FakeStatementExecutor.failingWith("Division by zero"));

        // When
        Result<Void> result =
                interpreter.interpret(
                        FakeStatementIterator.of(println("x"), println("y")), new Environment());

        // Then
        assertEquals(
                "Runtime error: Division by zero [from line 1, column 1 to line 1, column 1]",
                errorOf(result));
    }

    @Test
    @DisplayName(
            "Given: an iterator with two statements | When: interpreting | Then: each statement"
                    + " is executed in order against the runtime environment")
    void interpreter_whenIteratorHasStatements_thenExecutesEachOne() {
        // Given
        SpyOutput output = new SpyOutput();
        DefaultInterpreter interpreter =
                new DefaultInterpreter(new DefaultStatementExecutor(output));

        // When
        Result<Void> result =
                interpreter.interpret(
                        FakeStatementIterator.of(println("a"), println("b")), new Environment());

        // Then
        assertTrue(result.isCorrect());
        assertEquals(List.of("a", "b"), output.lines());
    }

    @Test
    @DisplayName(
            "Given: an interpreter built with a custom evaluator | When: printing | Then: prints"
                    + " the evaluator's value")
    void interpreter_whenBuiltWithEvaluator_thenUsesIt() {
        // Given
        SpyOutput output = new SpyOutput();
        StubExpressionEvaluator evaluator =
                new StubExpressionEvaluator(Result.success(new BigDecimal("7")));
        DefaultInterpreter interpreter = new DefaultInterpreter(evaluator, output);

        // When
        interpreter.interpret(program(println("ignored")));

        // Then
        assertEquals(List.of("7"), output.lines());
    }

    @Test
    @DisplayName(
            "Given: an interpreter built with input and env providers | When: declaring from"
                    + " readEnv | Then: the provider value is stored")
    void interpreter_whenBuiltWithProviders_thenUsesThem() {
        // Given
        Environment env = new Environment();
        DefaultInterpreter interpreter =
                new DefaultInterpreter(
                        new SpyOutput(),
                        new FakeInputProvider(),
                        new FakeEnvProvider(Map.of("HOME_DIR", "/tmp")));
        CallFunctionNode readEnv =
                new CallFunctionNode(
                        new IdentifierNode("readEnv", SourceRange.at(1, 1)),
                        List.of(new StringLiteralNode("HOME_DIR", SourceRange.at(1, 1))),
                        SourceRange.at(1, 1));
        DeclarationKeywordNode declaration =
                new DeclarationKeywordNode(
                        DeclarationType.LET,
                        new IdentifierNode("home", SourceRange.at(1, 1)),
                        readEnv,
                        DataType.STRING,
                        SourceRange.at(1, 1));

        // When
        interpreter.interpret(program(declaration), env);

        // Then
        assertEquals("/tmp", env.get("home").value());
    }

    @Test
    @DisplayName(
            "Given: the no-arg interpreter | When: interpreting an empty program | Then: succeeds")
    void interpreter_whenDefaultConstructed_thenInterpretsEmptyProgram() {
        // Given
        DefaultInterpreter interpreter = new DefaultInterpreter();

        // When
        Result<Void> result = interpreter.interpret(program());

        // Then
        assertTrue(result.isCorrect());
    }
}
