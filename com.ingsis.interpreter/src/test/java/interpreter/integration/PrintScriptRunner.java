/*
 * My Project
 */

package interpreter.integration;

import builtin.DefaultFunctionRegistry;
import builtin.provider.EnvProvider;
import builtin.provider.InputProvider;
import charstream.CharStream;
import charstream.StreamCharReader;
import environment.Environment;
import interpreter.DefaultInterpreter;
import iterator.SafeIterator;
import java.io.StringReader;
import java.util.function.Consumer;
import lexer.Lexer;
import node.StatementNode;
import result.CorrectResult;
import result.IncorrectResult;
import result.Result;
import semantic.SemanticChecker;
import semantic.SemanticIterator;
import semantic.environment.SemanticEnvironment;
import syntactic.SyntacticIterator;
import syntactic.parser.ParserFactory;
import tokenstream.LazyTokenStream;
import tokenstream.TokenStream;
import version.Version;

final class PrintScriptRunner {
    private final Version version;
    private final InputProvider input;
    private final EnvProvider env;

    PrintScriptRunner(Version version, InputProvider input, EnvProvider env) {
        this.version = version;
        this.input = input;
        this.env = env;
    }

    // Arma Semantic(Syntactic(Lexer(CharStream))) como lo hace el engine y se lo da al intérprete.
    Result<SemanticEnvironment> run(String source, Consumer<String> output) {
        SemanticEnvironment[] last = new SemanticEnvironment[] {new SemanticEnvironment()};
        Result<Void> result =
                new DefaultInterpreter(output, new DefaultFunctionRegistry(input, env))
                        .interpret(statements(source, last), new Environment());
        return switch (result) {
            case CorrectResult<Void> ok -> Result.success(last[0]);
            case IncorrectResult<Void>(String error) -> Result.failure(error);
        };
    }

    private SafeIterator<StatementNode> statements(String source, SemanticEnvironment[] last) {
        return new SemanticIterator(
                new SyntacticIterator(tokens(source), ParserFactory.createParser(version)),
                new SemanticChecker(version),
                last[0],
                updated -> last[0] = updated);
    }

    static TokenStream tokens(String source) {
        StreamCharReader reader = new StreamCharReader(new StringReader(source));
        return new LazyTokenStream(new Lexer(new CharStream(reader)));
    }
}
