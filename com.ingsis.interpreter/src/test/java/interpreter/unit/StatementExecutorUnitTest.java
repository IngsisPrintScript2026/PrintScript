/*
 * My Project
 */

package interpreter.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import builtin.PrintlnFunction;
import environment.Environment;
import evaluator.DefaultExpressionEvaluator;
import executor.DefaultStatementExecutor;
import interpreter.fake.FakeFunctionRegistry;
import interpreter.fake.SpyBuiltInFunction;
import interpreter.fake.SpyOutput;
import interpreter.fake.StubExpressionEvaluator;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import node.AssignNode;
import node.BooleanLiteralNode;
import node.CallFunctionNode;
import node.DeclarationKeywordNode;
import node.ExpressionNode;
import node.IdentifierNode;
import node.IfKeywordNode;
import node.NumberLiteralNode;
import node.StatementNode;
import node.StringLiteralNode;
import node.WhileKeywordNode;
import node.expression.literal.DataType;
import node.keyword.declaration.DeclarationType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import position.SourceRange;
import result.IncorrectResult;
import result.Result;

class StatementExecutorUnitTest {

    private static DeclarationKeywordNode declare(
            DeclarationType kind, String name, ExpressionNode value, DataType type) {
        return new DeclarationKeywordNode(
                kind,
                new IdentifierNode(name, SourceRange.at(1, 1)),
                value,
                type,
                SourceRange.at(1, 1));
    }

    private static AssignNode assign(String name, ExpressionNode value) {
        return new AssignNode(
                new IdentifierNode(name, SourceRange.at(1, 1)), value, SourceRange.at(1, 1));
    }

    private static CallFunctionNode call(String name, ExpressionNode... args) {
        return new CallFunctionNode(
                new IdentifierNode(name, SourceRange.at(1, 1)),
                List.of(args),
                SourceRange.at(1, 1));
    }

    private static CallFunctionNode println(String text) {
        return call("println", new StringLiteralNode(text, SourceRange.at(1, 1)));
    }

    private static IfKeywordNode ifNode(
            ExpressionNode condition, List<StatementNode> thenBody, List<StatementNode> elseBody) {
        return new IfKeywordNode(condition, thenBody, elseBody, SourceRange.at(1, 1));
    }

    private static WhileKeywordNode whileNode(ExpressionNode condition, List<StatementNode> body) {
        return new WhileKeywordNode(condition, body, SourceRange.at(1, 1));
    }

    private static NumberLiteralNode num(String value) {
        return new NumberLiteralNode(new BigDecimal(value), SourceRange.at(1, 1));
    }

    private static DefaultStatementExecutor stubbed(StubExpressionEvaluator evaluator) {
        return new DefaultStatementExecutor(evaluator, new FakeFunctionRegistry(), new SpyOutput());
    }

    private static DefaultStatementExecutor printing(SpyOutput output) {
        FakeFunctionRegistry registry = new FakeFunctionRegistry(new PrintlnFunction());
        return new DefaultStatementExecutor(
                new DefaultExpressionEvaluator(registry, output), registry, output);
    }

    private static String errorOf(Result<Void> result) {
        assertFalse(result.isCorrect(), () -> "expected failure but was " + result);
        return ((IncorrectResult<Void>) result).error();
    }

    @Test
    @DisplayName(
            "Given: let x: number = <expr evaluating to 5> | When: executing | Then: x holds 5")
    void executor_whenExecutingDeclaration_thenStoresEvaluatedValue() {
        StubExpressionEvaluator evaluator =
                new StubExpressionEvaluator(Result.success(new BigDecimal("5")));
        Environment env = new Environment();

        stubbed(evaluator)
                .execute(declare(DeclarationType.LET, "x", num("0"), DataType.NUMBER), env);

        assertEquals(new BigDecimal("5"), env.get("x").value());
    }

    @Test
    @DisplayName(
            "Given: a number declaration | When: executing | Then: the initializer is evaluated"
                    + " with number as target type")
    void executor_whenExecutingDeclaration_thenUsesDeclaredTypeAsTarget() {
        StubExpressionEvaluator evaluator = new StubExpressionEvaluator(Result.success("41"));

        stubbed(evaluator)
                .execute(
                        declare(DeclarationType.LET, "x", num("0"), DataType.NUMBER),
                        new Environment());

        assertEquals(List.of(DataType.NUMBER), evaluator.targetTypes());
    }

    @Test
    @DisplayName(
            "Given: const c: string = \"v\" | When: executing | Then: c is stored as an immutable"
                    + " string")
    void executor_whenExecutingConstDeclaration_thenStoresTypeAndImmutability() {
        StubExpressionEvaluator evaluator = new StubExpressionEvaluator(Result.success("v"));
        Environment env = new Environment();

        stubbed(evaluator)
                .execute(
                        declare(
                                DeclarationType.CONST,
                                "c",
                                new StringLiteralNode("v", SourceRange.at(1, 1)),
                                DataType.STRING),
                        env);

        assertEquals(DataType.STRING, env.get("c").type());
        assertFalse(env.get("c").isMutable());
    }

    @Test
    @DisplayName(
            "Given: a declaration without initializer | When: executing | Then: the variable"
                    + " holds null and nothing is evaluated")
    void executor_whenDeclarationHasNoInitializer_thenStoresNull() {
        StubExpressionEvaluator evaluator = new StubExpressionEvaluator(Result.success("unused"));
        Environment env = new Environment();

        Result<Void> result =
                stubbed(evaluator)
                        .execute(declare(DeclarationType.LET, "x", null, DataType.NUMBER), env);

        assertTrue(result.isCorrect());
        assertNull(env.get("x").value());
        assertTrue(evaluator.targetTypes().isEmpty());
    }

    @Test
    @DisplayName(
            "Given: an initializer that fails | When: executing the declaration | Then: the"
                    + " evaluation error is returned")
    void executor_whenDeclarationInitializerFails_thenReturnsError() {
        StubExpressionEvaluator evaluator = new StubExpressionEvaluator(Result.failure("boom"));

        Result<Void> result =
                stubbed(evaluator)
                        .execute(
                                declare(DeclarationType.LET, "x", num("1"), DataType.NUMBER),
                                new Environment());

        assertEquals("boom", errorOf(result));
    }

    @Test
    @DisplayName(
            "Given: x already declared | When: declaring x again | Then: fails with 'Declaration"
                    + " error'")
    void executor_whenRedeclaringVariable_thenFails() {
        Environment env = new Environment();
        env.declare("x", BigDecimal.ONE, DataType.NUMBER, true);
        StubExpressionEvaluator evaluator = new StubExpressionEvaluator(Result.success("v"));

        Result<Void> result =
                stubbed(evaluator)
                        .execute(declare(DeclarationType.LET, "x", num("2"), DataType.NUMBER), env);

        assertTrue(errorOf(result).contains("Declaration error"));
    }

    @Test
    @DisplayName("Given: let x = 1 | When: executing x = <expr evaluating to 9> | Then: x holds 9")
    void executor_whenExecutingAssignment_thenUpdatesValue() {
        Environment env = new Environment();
        env.declare("x", BigDecimal.ONE, DataType.NUMBER, true);
        StubExpressionEvaluator evaluator =
                new StubExpressionEvaluator(Result.success(new BigDecimal("9")));

        stubbed(evaluator).execute(assign("x", num("9")), env);

        assertEquals(new BigDecimal("9"), env.get("x").value());
    }

    @Test
    @DisplayName(
            "Given: a boolean variable | When: assigning to it | Then: the expression is evaluated"
                    + " with boolean as target type")
    void executor_whenExecutingAssignment_thenUsesVariableTypeAsTarget() {
        Environment env = new Environment();
        env.declare("b", Boolean.FALSE, DataType.BOOLEAN, true);
        StubExpressionEvaluator evaluator = new StubExpressionEvaluator(Result.success(true));

        stubbed(evaluator)
                .execute(assign("b", new BooleanLiteralNode(true, SourceRange.at(1, 1))), env);

        assertEquals(List.of(DataType.BOOLEAN), evaluator.targetTypes());
    }

    @Test
    @DisplayName(
            "Given: no variable y | When: assigning y | Then: fails with 'Assignment error' and"
                    + " no target type")
    void executor_whenAssigningUndeclaredVariable_thenFails() {
        StubExpressionEvaluator evaluator = new StubExpressionEvaluator(Result.success("v"));

        Result<Void> result = stubbed(evaluator).execute(assign("y", num("1")), new Environment());

        assertTrue(errorOf(result).contains("Assignment error"));
        assertEquals(Arrays.asList((DataType) null), evaluator.targetTypes());
    }

    @Test
    @DisplayName(
            "Given: a const variable | When: assigning it | Then: fails with 'Cannot reassign"
                    + " constant'")
    void executor_whenAssigningConstant_thenFails() {
        Environment env = new Environment();
        env.declare("c", BigDecimal.ONE, DataType.NUMBER, false);
        StubExpressionEvaluator evaluator =
                new StubExpressionEvaluator(Result.success(BigDecimal.TEN));

        Result<Void> result = stubbed(evaluator).execute(assign("c", num("10")), env);

        assertTrue(errorOf(result).contains("Cannot reassign constant variable 'c'"));
    }

    @Test
    @DisplayName(
            "Given: an assigned expression that fails | When: executing | Then: the evaluation"
                    + " error is returned and the value is kept")
    void executor_whenAssignedExpressionFails_thenReturnsError() {
        Environment env = new Environment();
        env.declare("x", BigDecimal.ONE, DataType.NUMBER, true);
        StubExpressionEvaluator evaluator = new StubExpressionEvaluator(Result.failure("bad"));

        Result<Void> result = stubbed(evaluator).execute(assign("x", num("2")), env);

        assertEquals("bad", errorOf(result));
        assertEquals(BigDecimal.ONE, env.get("x").value());
    }

    @Test
    @DisplayName(
            "Given: if (true) with then and else bodies | When: executing | Then: only the then"
                    + " body runs")
    void executor_whenConditionIsTrue_thenRunsThenBody() {
        SpyOutput output = new SpyOutput();
        IfKeywordNode statement =
                ifNode(
                        new BooleanLiteralNode(true, SourceRange.at(1, 1)),
                        List.of(println("then")),
                        List.of(println("else")));

        printing(output).execute(statement, new Environment());

        assertEquals(List.of("then"), output.lines());
    }

    @Test
    @DisplayName(
            "Given: if (false) with then and else bodies | When: executing | Then: only the else"
                    + " body runs")
    void executor_whenConditionIsFalse_thenRunsElseBody() {
        SpyOutput output = new SpyOutput();
        IfKeywordNode statement =
                ifNode(
                        new BooleanLiteralNode(false, SourceRange.at(1, 1)),
                        List.of(println("then")),
                        List.of(println("else")));

        printing(output).execute(statement, new Environment());

        assertEquals(List.of("else"), output.lines());
    }

    @Test
    @DisplayName(
            "Given: if with a number condition | When: executing | Then: fails because the"
                    + " condition must be boolean")
    void executor_whenConditionIsNotBoolean_thenFails() {
        IfKeywordNode statement = ifNode(num("1"), List.of(), List.of());

        Result<Void> result = printing(new SpyOutput()).execute(statement, new Environment());

        assertTrue(errorOf(result).contains("must evaluate to a boolean"));
    }

    @Test
    @DisplayName(
            "Given: if whose condition cannot be evaluated | When: executing | Then: the"
                    + " evaluation error is returned")
    void executor_whenConditionFails_thenReturnsError() {
        StubExpressionEvaluator evaluator = new StubExpressionEvaluator(Result.failure("cond"));
        IfKeywordNode statement = ifNode(num("1"), List.of(), List.of());

        Result<Void> result = stubbed(evaluator).execute(statement, new Environment());

        assertEquals("cond", errorOf(result));
    }

    @Test
    @DisplayName(
            "Given: a declaration inside an if body | When: executing | Then: the variable does"
                    + " not leak to the outer scope")
    void executor_whenDeclaringInsideIf_thenVariableIsScopedToBlock() {
        Environment env = new Environment();
        IfKeywordNode statement =
                ifNode(
                        new BooleanLiteralNode(true, SourceRange.at(1, 1)),
                        List.of(declare(DeclarationType.LET, "inner", num("1"), DataType.NUMBER)),
                        List.of());

        printing(new SpyOutput()).execute(statement, env);

        assertFalse(env.find("inner").isPresent());
    }

    @Test
    @DisplayName(
            "Given: an if body whose first statement fails | When: executing | Then: the error is"
                    + " returned and later statements do not run")
    void executor_whenStatementInsideIfFails_thenStopsAndReturnsError() {
        SpyOutput output = new SpyOutput();
        IfKeywordNode statement =
                ifNode(
                        new BooleanLiteralNode(true, SourceRange.at(1, 1)),
                        List.of(assign("ghost", num("1")), println("after")),
                        List.of());

        Result<Void> result = printing(output).execute(statement, new Environment());

        assertTrue(errorOf(result).contains("ghost"));
        assertTrue(output.lines().isEmpty());
    }

    @Test
    @DisplayName("Given: while (false) | When: executing | Then: body does not run")
    void executor_whenWhileConditionFalse_thenBodyDoesNotRun() {
        SpyOutput output = new SpyOutput();
        WhileKeywordNode statement =
                whileNode(
                        new BooleanLiteralNode(false, SourceRange.at(1, 1)),
                        List.of(println("never")));
        Result<Void> result = printing(output).execute(statement, new Environment());
        assertTrue(result.isCorrect());
        assertTrue(output.lines().isEmpty());
    }

    @Test
    @DisplayName(
            "Given: while loop with variable condition | When: variable updated | Then: terminates")
    void executor_whenWhileConditionUpdates_thenLoopTerminates() {
        SpyOutput output = new SpyOutput();
        Environment env = new Environment();
        env.declare("running", true, DataType.BOOLEAN, true);
        WhileKeywordNode statement =
                whileNode(
                        new IdentifierNode("running", SourceRange.at(1, 1)),
                        List.of(
                                println("looped"),
                                assign(
                                        "running",
                                        new BooleanLiteralNode(false, SourceRange.at(1, 1)))));
        Result<Void> result = printing(output).execute(statement, env);
        assertTrue(result.isCorrect());
        assertEquals(List.of("looped"), output.lines());
    }

    @Test
    @DisplayName("Given: while with non-boolean condition | When: executing | Then: fails")
    void executor_whenWhileConditionNotBoolean_thenFails() {
        WhileKeywordNode statement = whileNode(num("1"), List.of());
        Result<Void> result = printing(new SpyOutput()).execute(statement, new Environment());
        assertTrue(errorOf(result).contains("must evaluate to a boolean"));
    }

    @Test
    @DisplayName("Given: while whose condition fails | When: executing | Then: returns error")
    void executor_whenWhileConditionFails_thenReturnsError() {
        StubExpressionEvaluator evaluator = new StubExpressionEvaluator(Result.failure("cond"));
        WhileKeywordNode statement = whileNode(num("1"), List.of());
        Result<Void> result = stubbed(evaluator).execute(statement, new Environment());
        assertEquals("cond", errorOf(result));
    }

    @Test
    @DisplayName("Given: while whose body fails | When: executing | Then: returns error")
    void executor_whenWhileBodyFails_thenReturnsError() {
        SpyOutput output = new SpyOutput();
        WhileKeywordNode statement =
                whileNode(
                        new BooleanLiteralNode(true, SourceRange.at(1, 1)),
                        List.of(assign("ghost", num("1"))));
        Result<Void> result = printing(output).execute(statement, new Environment());
        assertTrue(errorOf(result).contains("ghost"));
    }

    @Test
    @DisplayName(
            "Given: a registered function | When: executing a call statement | Then: it receives"
                    + " the evaluated arguments")
    void executor_whenExecutingCall_thenPassesEvaluatedArguments() {
        SpyBuiltInFunction shout = new SpyBuiltInFunction("shout");
        FakeFunctionRegistry registry = new FakeFunctionRegistry(shout);
        DefaultStatementExecutor executor =
                new DefaultStatementExecutor(
                        new DefaultExpressionEvaluator(registry, null), registry, null);

        executor.execute(call("shout", num("1"), num("2")), new Environment());

        assertEquals(List.of(List.of(BigDecimal.ONE, new BigDecimal("2"))), shout.calls());
    }

    @Test
    @DisplayName(
            "Given: no function 'foo' | When: executing foo() | Then: fails with 'Undefined"
                    + " function'")
    void executor_whenCallingUndefinedFunction_thenFails() {
        DefaultStatementExecutor executor = printing(new SpyOutput());

        Result<Void> result = executor.execute(call("foo"), new Environment());

        assertTrue(errorOf(result).contains("Undefined function: foo"));
    }

    @Test
    @DisplayName(
            "Given: a call whose argument fails | When: executing | Then: the argument error is"
                    + " returned and the function is not run")
    void executor_whenCallArgumentFails_thenReturnsError() {
        SpyOutput output = new SpyOutput();

        Result<Void> result =
                printing(output)
                        .execute(
                                call("println", new IdentifierNode("ghost", SourceRange.at(1, 1))),
                                new Environment());

        assertTrue(errorOf(result).contains("ghost"));
        assertTrue(output.lines().isEmpty());
    }

    @Test
    @DisplayName(
            "Given: a function that throws | When: executing its call | Then: fails with"
                    + " 'Function execution error'")
    void executor_whenFunctionThrows_thenFails() {
        FakeFunctionRegistry registry =
                new FakeFunctionRegistry(new SpyBuiltInFunction("explode", "kaboom"));
        DefaultStatementExecutor executor =
                new DefaultStatementExecutor(
                        new DefaultExpressionEvaluator(registry, null), registry, null);

        Result<Void> result = executor.execute(call("explode"), new Environment());

        String error = errorOf(result);
        assertTrue(error.contains("Function execution error"));
        assertTrue(error.contains("kaboom"));
    }

    @Test
    @DisplayName(
            "Given: a bare expression as statement | When: executing | Then: fails with"
                    + " 'Unsupported statement node'")
    void executor_whenStatementIsUnsupported_thenFails() {
        DefaultStatementExecutor executor = printing(new SpyOutput());

        Result<Void> result =
                executor.execute(new IdentifierNode("x", SourceRange.at(1, 1)), new Environment());

        assertTrue(errorOf(result).contains("Unsupported statement node"));
    }

    @Test
    @DisplayName(
            "Given: an executor built only from an output emitter | When: executing println |"
                    + " Then: the default registry prints the line")
    void executor_whenBuiltWithDefaultRegistry_thenPrints() {
        SpyOutput output = new SpyOutput();
        DefaultStatementExecutor executor = new DefaultStatementExecutor(output);

        executor.execute(println("hi"), new Environment());

        assertEquals(List.of("hi"), output.lines());
    }
}
