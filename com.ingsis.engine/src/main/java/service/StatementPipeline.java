/*
 * My Project
 */

package service;

import charstream.CharReader;
import charstream.CharStream;
import charstream.StreamCharReader;
import iterator.IterationStep;
import iterator.SafeIterator;
import iterator.StageErrors;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;
import java.util.function.Function;
import lexer.Lexer;
import node.StatementNode;
import progress.ProgressCharReader;
import progress.ProgressListener;
import result.CorrectResult;
import result.IncorrectResult;
import result.Result;
import semantic.SemanticChecker;
import semantic.SemanticIterator;
import semantic.environment.SemanticEnvironment;
import syntactic.SyntacticIterator;
import syntactic.parser.ParserFactory;
import token.Token;
import tokenstream.LazyTokenStream;
import version.Version;

// Arma las capas de abajo hacia arriba. Cada una es un SafeIterator lazy: en cada next() le pide a
// la de abajo solo lo que necesita y devuelve un iterador nuevo parado sobre el resto.
//   statements(): Semantic(Syntactic(Lexer(CharStream)))
// Quien consume los nodos (Interpreter, SCA o validación) decide qué hacer con cada uno.
final class StatementPipeline {
    private final Version version;
    private final ProgressListener progress;

    StatementPipeline(Version version, ProgressListener progress) {
        this.version = version;
        this.progress = progress;
    }

    static SafeIterator<Token> lexer(InputStream in, ProgressListener progress) {
        return new Lexer(new CharStream(reader(in, progress)));
    }

    SafeIterator<StatementNode> statements(
            InputStream in, SemanticEnvironment env, Consumer<SemanticEnvironment> onChecked) {
        return new SemanticIterator(
                new SyntacticIterator(
                        new LazyTokenStream(lexer(in, progress)),
                        ParserFactory.createParser(version)),
                new SemanticChecker(version),
                env,
                onChecked);
    }

    // Consumidor para SCA y validación; el Interpreter tiene el suyo (ejecuta cada nodo).
    static Result<Void> forEach(
            SafeIterator<StatementNode> statements, Function<StatementNode, Result<Void>> action) {
        SafeIterator<StatementNode> current = statements;
        statements = null; // no retener la cabeza: lo ya procesado queda libre para el GC
        while (true) {
            Result<IterationStep<StatementNode>> pulled = current.next();
            if (pulled instanceof IncorrectResult<IterationStep<StatementNode>>(String error)) {
                return StageErrors.isEndOfInput(error)
                        ? Result.success(null)
                        : Result.failure(error);
            }
            var step = ((CorrectResult<IterationStep<StatementNode>>) pulled).value();
            Result<Void> applied = action.apply(step.value());
            if (applied instanceof IncorrectResult<Void>(String error)) {
                return Result.failure(
                        StageErrors.labelled("Runtime", error, step.value().range().toString()));
            }
            current = step.nextStream();
        }
    }

    private static CharReader reader(InputStream in, ProgressListener progress) {
        CharReader reader = new StreamCharReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        return progress != ProgressListener.NONE
                ? new ProgressCharReader(reader, progress)
                : reader;
    }
}
