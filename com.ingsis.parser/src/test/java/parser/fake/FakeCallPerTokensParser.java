/*
 * My Project
 */

package parser.fake;

import iterator.IterationStep;
import java.util.List;
import node.CallFunctionNode;
import node.IdentifierNode;
import node.StatementNode;
import position.SourceRange;
import result.CorrectResult;
import result.IncorrectResult;
import result.Result;
import syntactic.Parser;
import token.Token;
import tokenstream.TokenStream;

public final class FakeCallPerTokensParser implements Parser<StatementNode> {
    private final int tokensPerStatement;

    public FakeCallPerTokensParser(int tokensPerStatement) {
        this.tokensPerStatement = tokensPerStatement;
    }

    @Override
    public Result<IterationStep<StatementNode>> parse(TokenStream stream) {
        if (!(stream.peek(0) instanceof CorrectResult<Token>(Token first))) {
            return Result.failure("EOF");
        }
        TokenStream current = stream;
        for (int i = 0; i < tokensPerStatement; i++) {
            Result<IterationStep<Token>> consumed = current.consume();
            if (consumed instanceof IncorrectResult<IterationStep<Token>>(String err)) {
                return Result.failure(err);
            }
            current = (TokenStream) ((CorrectResult<IterationStep<Token>>) consumed).value().next();
        }
        return Result.success(new IterationStep<>(callNamed(first), current));
    }

    private static CallFunctionNode callNamed(Token token) {
        IdentifierNode id =
                new IdentifierNode(token.value(), SourceRange.at(token.line(), token.column()));
        return new CallFunctionNode(id, List.of(), SourceRange.at(token.line(), token.column()));
    }
}
