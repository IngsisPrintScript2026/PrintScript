/*
 * My Project
 */

package syntactic.parser.root;

import iterator.IterationStep;
import java.util.List;
import node.ExpressionNode;
import node.IfKeywordNode;
import node.StatementNode;
import node.factory.NodeFactory;
import position.SourceRange;
import result.CorrectResult;
import result.IncorrectResult;
import result.Result;
import syntactic.Parser;
import syntactic.util.BlockParserUtils;
import syntactic.util.TokenSpans;
import token.SymbolType;
import token.Token;
import token.TokenType;
import tokenstream.TokenStream;
import tokenstream.rules.TokenMatchers;

public class ConditionalParser implements StatementParser<IfKeywordNode> {
    private final Parser<ExpressionNode> conditionParser;
    private final Parser<StatementNode> statementParser;

    public ConditionalParser(
            Parser<ExpressionNode> conditionParser, Parser<StatementNode> statementParser) {
        this.conditionParser = conditionParser;
        this.statementParser = statementParser;
    }

    @Override
    public boolean canStart(TokenStream stream) {
        return StatementParser.peekMatches(stream, 0, TokenMatchers.isType(TokenType.IF));
    }

    @Override
    public Result<IterationStep<IfKeywordNode>> parse(TokenStream stream) {
        Result<IterationStep<Token>> ifResult = stream.consume(TokenType.IF);
        if (!ifResult.isCorrect()) {
            return Result.failure(((IncorrectResult<IterationStep<Token>>) ifResult).error());
        }

        IterationStep<Token> ifStep = ((CorrectResult<IterationStep<Token>>) ifResult).value();
        TokenStream postIfStream = (TokenStream) ifStep.next();

        Result<IterationStep<Token>> lParenResult = postIfStream.consume(TokenType.LPAREN);
        if (!lParenResult.isCorrect()) {
            return Result.failure(((IncorrectResult<IterationStep<Token>>) lParenResult).error());
        }

        IterationStep<Token> lParenStep =
                ((CorrectResult<IterationStep<Token>>) lParenResult).value();
        return parseCondition(ifStep.value(), (TokenStream) lParenStep.next());
    }

    private Result<IterationStep<IfKeywordNode>> parseCondition(Token ifToken, TokenStream stream) {
        Result<IterationStep<ExpressionNode>> condResult = conditionParser.parse(stream);
        if (!condResult.isCorrect()) {
            return Result.failure(
                    ((IncorrectResult<IterationStep<ExpressionNode>>) condResult).error());
        }

        IterationStep<ExpressionNode> condStep =
                ((CorrectResult<IterationStep<ExpressionNode>>) condResult).value();
        TokenStream postCondStream = (TokenStream) condStep.next();

        Result<IterationStep<Token>> rParenResult = postCondStream.consume(TokenType.RPAREN);
        if (!rParenResult.isCorrect()) {
            return Result.failure(((IncorrectResult<IterationStep<Token>>) rParenResult).error());
        }

        IterationStep<Token> rParenStep =
                ((CorrectResult<IterationStep<Token>>) rParenResult).value();
        return parseThenBody(ifToken, condStep.value(), (TokenStream) rParenStep.next());
    }

    private Result<IterationStep<IfKeywordNode>> parseThenBody(
            Token ifToken, ExpressionNode condition, TokenStream stream) {
        return switch (parseBlock(stream)) {
            case CorrectResult<IterationStep<List<StatementNode>>>(var thenStep) ->
                    parseElse(ifToken, condition, stream, thenStep);
            case IncorrectResult<IterationStep<List<StatementNode>>>(String err) ->
                    Result.failure(err);
        };
    }

    private Result<IterationStep<IfKeywordNode>> parseElse(
            Token ifToken,
            ExpressionNode condition,
            TokenStream beforeThen,
            IterationStep<List<StatementNode>> thenStep) {
        return switch (parseOptionalElse((TokenStream) thenStep.next())) {
            case CorrectResult<IterationStep<List<StatementNode>>>(var elseStep) -> {
                TokenStream afterIf = (TokenStream) elseStep.next();
                SourceRange range = TokenSpans.from(ifToken.startPosition(), beforeThen, afterIf);
                IfKeywordNode ifNode =
                        NodeFactory.createIf(condition, thenStep.value(), elseStep.value(), range);
                yield Result.success(new IterationStep<>(ifNode, afterIf));
            }
            case IncorrectResult<IterationStep<List<StatementNode>>>(String err) ->
                    Result.failure(err);
        };
    }

    private Result<IterationStep<List<StatementNode>>> parseOptionalElse(TokenStream stream) {
        return switch (stream.consume(TokenType.ELSE)) {
            case CorrectResult<IterationStep<Token>>(var elseStep) ->
                    parseBlock((TokenStream) elseStep.next());
            case IncorrectResult<IterationStep<Token>> noElse ->
                    Result.success(new IterationStep<>(List.of(), stream));
        };
    }

    private Result<IterationStep<List<StatementNode>>> parseBlock(TokenStream stream) {
        return BlockParserUtils.parseBlock(
                stream, statementParser, SymbolType.LBRACE, SymbolType.RBRACE);
    }
}
