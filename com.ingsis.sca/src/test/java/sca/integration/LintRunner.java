/*
 * My Project
 */

package sca.integration;

import charstream.CharStream;
import charstream.StreamCharReader;
import iterator.IterationStep;
import iterator.SafeIterator;
import iterator.StageErrors;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import lexer.Lexer;
import node.Node;
import node.ProgramNode;
import node.StatementNode;
import position.SourceRange;
import result.CorrectResult;
import result.IncorrectResult;
import result.Result;
import sca.ASTSca;
import sca.Sca;
import semantic.SemanticChecker;
import semantic.SemanticIterator;
import semantic.environment.SemanticEnvironment;
import syntactic.SyntacticIterator;
import syntactic.parser.ParserFactory;
import tokenstream.LazyTokenStream;
import tokenstream.TokenStream;
import version.Version;

final class LintRunner {
    private LintRunner() {}

    static InputStream stream(String text) {
        return new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
    }

    static TokenStream tokens(String source) {
        return new LazyTokenStream(
                new Lexer(new CharStream(new StreamCharReader(new StringReader(source)))));
    }

    static Result<List<String>> lint(String source, String yamlConfig) {
        Sca sca = ASTSca.fromYamlConfig(stream(yamlConfig));
        List<String> violations = new ArrayList<>();
        Result<SemanticEnvironment> run =
                run(source, (statement, env) -> collect(sca, statement, env, violations));
        if (run instanceof IncorrectResult<SemanticEnvironment>(String error)) {
            return Result.failure(error);
        }
        return Result.success(violations);
    }

    static ProgramNode parseProgram(String source) {
        List<StatementNode> statements = new ArrayList<>();
        run(
                source,
                (statement, env) -> {
                    statements.add(statement);
                    return Result.success(null);
                });
        return new ProgramNode(statements, SourceRange.at(1, 1));
    }

    private static Result<SemanticEnvironment> run(
            String source, BiFunction<StatementNode, SemanticEnvironment, Result<Void>> action) {
        SemanticEnvironment[] env = new SemanticEnvironment[] {new SemanticEnvironment()};
        SafeIterator<StatementNode> current = statements(source, env);
        while (true) {
            Result<IterationStep<StatementNode>> pulled = current.next();
            if (pulled instanceof IncorrectResult<IterationStep<StatementNode>>(String error)) {
                return StageErrors.isEndOfInput(error)
                        ? Result.success(env[0])
                        : Result.failure(error);
            }
            var step = ((CorrectResult<IterationStep<StatementNode>>) pulled).value();
            if (action.apply(step.value(), env[0]) instanceof IncorrectResult<Void>(String e)) {
                return Result.failure(e);
            }
            current = step.nextStream();
        }
    }

    private static SafeIterator<StatementNode> statements(
            String source, SemanticEnvironment[] env) {
        return new SemanticIterator(
                new SyntacticIterator(tokens(source), ParserFactory.createParser(Version.V_1_1)),
                new SemanticChecker(Version.V_1_1),
                env[0],
                updated -> env[0] = updated);
    }

    private static Result<Void> collect(
            Sca sca, Node statement, SemanticEnvironment env, List<String> violations) {
        Result<List<String>> found = sca.analyzeNode(statement, env);
        if (found instanceof CorrectResult<List<String>>(List<String> list)) {
            violations.addAll(list);
            return Result.success(null);
        }
        return Result.failure(((IncorrectResult<List<String>>) found).error());
    }
}
