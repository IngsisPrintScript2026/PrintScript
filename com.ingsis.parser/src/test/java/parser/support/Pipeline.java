/*
 * My Project
 */

package parser.support;

import iterator.IterationStep;
import iterator.SafeIterator;
import iterator.StageErrors;
import node.StatementNode;
import result.CorrectResult;
import result.IncorrectResult;
import result.Result;
import semantic.SemanticChecker;
import semantic.SemanticIterator;
import semantic.environment.SemanticEnvironment;
import syntactic.Parser;
import syntactic.SyntacticIterator;
import syntactic.parser.ParserFactory;
import tokenstream.TokenStream;
import version.Version;

// Semantic(Syntactic(tokens)) consumido de a un nodo, como lo hacen el engine y el intérprete.
public record Pipeline(Parser<StatementNode> parser, SemanticChecker checker) {
    public Pipeline(Version version) {
        this(ParserFactory.createParser(version), new SemanticChecker(version));
    }

    public Result<SemanticEnvironment> run(
            TokenStream tokens, SemanticEnvironment env, StatementAction action) {
        SemanticEnvironment[] last = new SemanticEnvironment[] {env};
        SafeIterator<StatementNode> current = statements(tokens, last);
        while (true) {
            Result<IterationStep<StatementNode>> pulled = current.next();
            if (pulled instanceof IncorrectResult<IterationStep<StatementNode>>(String error)) {
                return StageErrors.isEndOfInput(error)
                        ? Result.success(last[0])
                        : Result.failure(error);
            }
            var step = ((CorrectResult<IterationStep<StatementNode>>) pulled).value();
            if (action.apply(step.value(), last[0]) instanceof IncorrectResult<Void>(String e)) {
                return Result.failure(e);
            }
            current = step.nextStream();
        }
    }

    private SafeIterator<StatementNode> statements(TokenStream tokens, SemanticEnvironment[] last) {
        return new SemanticIterator(
                new SyntacticIterator(tokens, parser), checker, last[0], env -> last[0] = env);
    }
}
