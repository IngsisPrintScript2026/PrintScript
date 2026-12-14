/*
 * My Project
 */

package parser.support;

import charstream.CharStream;
import charstream.StreamCharReader;
import iterator.IterationStep;
import iterator.SafeIterator;
import iterator.StageErrors;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import lexer.Lexer;
import node.StatementNode;
import position.Position;
import result.CorrectResult;
import result.IncorrectResult;
import result.Result;
import syntactic.SyntacticIterator;
import syntactic.parser.ParserFactory;
import token.Token;
import token.TokenType;
import tokenstream.LazyTokenStream;
import tokenstream.TokenStream;
import version.Version;

public final class Sources {
    private Sources() {}

    public static TokenStream tokens(String source) {
        return new LazyTokenStream(
                new Lexer(new CharStream(new StreamCharReader(new StringReader(source)))));
    }

    public static Token token(TokenType type, String value, int column) {
        return new Token(
                type, value, new Position(1, column), new Position(1, column + value.length() - 1));
    }

    // Todas las sentencias del stream, parseadas con la capa sintáctica lazy de producción.
    public static Result<List<StatementNode>> statements(Version version, TokenStream tokens) {
        SafeIterator<StatementNode> current =
                new SyntacticIterator(tokens, ParserFactory.createParser(version));
        List<StatementNode> statements = new ArrayList<>();
        while (true) {
            switch (current.next()) {
                case CorrectResult<IterationStep<StatementNode>>(var step) -> {
                    statements.add(step.value());
                    current = step.nextStream();
                }
                case IncorrectResult<IterationStep<StatementNode>>(String error) -> {
                    return StageErrors.isEndOfInput(error)
                            ? Result.success(statements)
                            : Result.failure(error);
                }
            }
        }
    }
}
