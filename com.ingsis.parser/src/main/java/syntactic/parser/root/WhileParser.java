/*
 * My Project
 */

package syntactic.parser.root;

import iterator.IterationStep;
import java.util.List;
import node.ExpressionNode;
import node.StatementNode;
import node.WhileKeywordNode;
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

public class WhileParser implements StatementParser<WhileKeywordNode> {
    private final Parser<ExpressionNode> conditionParser;
    private final Parser<StatementNode> statementParser;

    public WhileParser(
            Parser<ExpressionNode> conditionParser, Parser<StatementNode> statementParser) {
        this.conditionParser = conditionParser;
        this.statementParser = statementParser;
    }

    @Override
    public boolean canStart(TokenStream stream) {
        return StatementParser.peekMatches(stream, 0, TokenMatchers.isType(TokenType.WHILE));
    }

    @Override
    public Result<IterationStep<WhileKeywordNode>> parse(TokenStream stream) {
        Result<IterationStep<Token>> whileRes = stream.consume(TokenType.WHILE);
        if (!(whileRes instanceof CorrectResult<IterationStep<Token>>(var whileStep))) {
            return failure(whileRes);
        }
        TokenStream afterWhile = (TokenStream) whileStep.next();
        Result<IterationStep<Token>> openRes = afterWhile.consume(TokenType.LPAREN);
        if (!(openRes instanceof CorrectResult<IterationStep<Token>>(var openStep))) {
            return failure(openRes);
        }
        return parseCondition(whileStep.value(), (TokenStream) openStep.next());
    }

    private Result<IterationStep<WhileKeywordNode>> parseCondition(
            Token whileToken, TokenStream stream) {
        Result<IterationStep<ExpressionNode>> condRes = conditionParser.parse(stream);
        if (!(condRes instanceof CorrectResult<IterationStep<ExpressionNode>>(var condStep))) {
            return failure(condRes);
        }
        TokenStream afterCondition = (TokenStream) condStep.next();
        Result<IterationStep<Token>> closeRes = afterCondition.consume(TokenType.RPAREN);
        if (!(closeRes instanceof CorrectResult<IterationStep<Token>>(var closeStep))) {
            return failure(closeRes);
        }
        return parseBody(whileToken, condStep.value(), (TokenStream) closeStep.next());
    }

    private Result<IterationStep<WhileKeywordNode>> parseBody(
            Token whileToken, ExpressionNode condition, TokenStream stream) {
        Result<IterationStep<List<StatementNode>>> blockRes =
                BlockParserUtils.parseBlock(
                        stream, statementParser, SymbolType.LBRACE, SymbolType.RBRACE);
        if (!(blockRes
                instanceof CorrectResult<IterationStep<List<StatementNode>>>(var blockStep))) {
            return failure(blockRes);
        }
        TokenStream afterBody = (TokenStream) blockStep.next();
        SourceRange range = TokenSpans.from(whileToken.startPosition(), stream, afterBody);
        WhileKeywordNode node = NodeFactory.createWhile(condition, blockStep.value(), range);
        return Result.success(new IterationStep<>(node, afterBody));
    }

    private static <T> Result<IterationStep<WhileKeywordNode>> failure(Result<T> result) {
        return Result.failure(((IncorrectResult<T>) result).error());
    }
}
