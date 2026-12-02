/*
 * My Project
 */

package syntactic.parser.root;

import iterator.IterationStep;
import java.util.List;
import node.CallFunctionNode;
import node.ExpressionNode;
import node.IdentifierNode;
import node.factory.NodeFactory;
import position.SourceRange;
import result.CorrectResult;
import result.IncorrectResult;
import result.Result;
import syntactic.Parser;
import syntactic.util.ArgumentsParserUtils;
import syntactic.util.TokenSpans;
import token.SymbolType;
import tokenstream.TokenStream;

public class FunctionParser implements Parser<CallFunctionNode> {
    private final Parser<IdentifierNode> identifierParser;
    private final Parser<ExpressionNode> expressionParser;

    public FunctionParser(
            Parser<IdentifierNode> identifierParser, Parser<ExpressionNode> expressionParser) {
        this.identifierParser = identifierParser;
        this.expressionParser = expressionParser;
    }

    @Override
    public Result<IterationStep<CallFunctionNode>> parse(TokenStream stream) {
        Result<IterationStep<IdentifierNode>> idResult = identifierParser.parse(stream);
        if (!idResult.isCorrect()) {
            return Result.failure(
                    ((IncorrectResult<IterationStep<IdentifierNode>>) idResult).error());
        }
        IterationStep<IdentifierNode> idStep =
                ((CorrectResult<IterationStep<IdentifierNode>>) idResult).value();
        return parseArguments(idStep.value(), (TokenStream) idStep.next());
    }

    private Result<IterationStep<CallFunctionNode>> parseArguments(
            IdentifierNode idNode, TokenStream stream) {
        Result<IterationStep<List<ExpressionNode>>> argsResult =
                ArgumentsParserUtils.parseSeparatedList(
                        stream,
                        expressionParser,
                        new ArgumentsParserUtils.Delimiters(
                                SymbolType.LPAREN, SymbolType.RPAREN, SymbolType.COMMA));

        if (!argsResult.isCorrect()) {
            return Result.failure(
                    ((IncorrectResult<IterationStep<List<ExpressionNode>>>) argsResult).error());
        }

        IterationStep<List<ExpressionNode>> argsStep =
                ((CorrectResult<IterationStep<List<ExpressionNode>>>) argsResult).value();
        return createCallNode(idNode, argsStep.value(), stream, (TokenStream) argsStep.next());
    }

    private Result<IterationStep<CallFunctionNode>> createCallNode(
            IdentifierNode idNode,
            List<ExpressionNode> args,
            TokenStream beforeArgs,
            TokenStream afterArgs) {
        SourceRange range = TokenSpans.from(idNode.range().start(), beforeArgs, afterArgs);
        CallFunctionNode callNode = NodeFactory.createCall(idNode, args, range);
        return Result.success(new IterationStep<>(callNode, afterArgs));
    }
}
