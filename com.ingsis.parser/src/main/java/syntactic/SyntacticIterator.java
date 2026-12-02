/*
 * My Project
 */

package syntactic;

import iterator.IterationStep;
import iterator.SafeIterator;
import iterator.StageErrors;
import node.StatementNode;
import result.CorrectResult;
import result.IncorrectResult;
import result.Result;
import token.Token;
import tokenstream.TokenStream;

// Capa sintáctica lazy: cada next() consume del stream de tokens exactamente una sentencia y
// devuelve un iterador nuevo parado sobre el resto, igual que el Lexer con los caracteres.
public final class SyntacticIterator implements SafeIterator<StatementNode> {
    private final TokenStream tokens;
    private final Parser<StatementNode> parser;

    public SyntacticIterator(TokenStream tokens, Parser<StatementNode> parser) {
        this.tokens = tokens;
        this.parser = parser;
    }

    @Override
    public Result<IterationStep<StatementNode>> next() {
        if (tokens.isEmpty()) {
            return Result.failure(StageErrors.END_OF_INPUT);
        }
        return switch (parser.parse(tokens)) {
            case IncorrectResult<IterationStep<StatementNode>>(String error) ->
                    Result.failure(endOfInputOrSyntacticError(error));
            case CorrectResult<IterationStep<StatementNode>>(var step) ->
                    Result.success(
                            new IterationStep<>(
                                    step.value(),
                                    new SyntacticIterator(step.nextStream(), parser)));
        };
    }

    private String endOfInputOrSyntacticError(String error) {
        if (StageErrors.isEndOfInput(error)) {
            return StageErrors.END_OF_INPUT;
        }
        String location =
                switch (tokens.peek(0)) {
                    case CorrectResult<Token>(Token token) ->
                            "in statement starting at "
                                    + StageErrors.describe(token.startPosition());
                    case IncorrectResult<Token> ignored -> "at an unknown position";
                };
        String kind = error.startsWith("Lexical error") ? "Lexical" : "Syntactic";
        return StageErrors.labelled(kind, error, location);
    }
}
