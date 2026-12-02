/*
 * My Project
 */

package syntactic.parser.root;

import iterator.IterationStep;
import java.util.function.Predicate;
import node.DeclarationKeywordNode;
import node.ExpressionNode;
import node.IdentifierNode;
import node.NilExpressionNode;
import node.expression.literal.DataType;
import node.factory.NodeFactory;
import node.keyword.declaration.DeclarationInfo;
import node.keyword.declaration.DeclarationType;
import result.CorrectResult;
import result.IncorrectResult;
import result.Result;
import syntactic.Parser;
import token.Token;
import token.TokenType;
import tokenstream.TokenStream;

public class DeclarationParser implements StatementParser<DeclarationKeywordNode> {
    private final Parser<IdentifierNode> identifierParser;
    private final Parser<ExpressionNode> expressionParser;
    private final Predicate<Token> declarationKeywordMatcher;
    private final Predicate<Token> literalMatcher;

    public DeclarationParser(
            Parser<IdentifierNode> identifierParser,
            Parser<ExpressionNode> expressionParser,
            Predicate<Token> declarationKeywordMatcher,
            Predicate<Token> literalMatcher) {
        this.identifierParser = identifierParser;
        this.expressionParser = expressionParser;
        this.declarationKeywordMatcher = declarationKeywordMatcher;
        this.literalMatcher = literalMatcher;
    }

    public DeclarationParser(
            Parser<IdentifierNode> identifierParser, Parser<ExpressionNode> expressionParser) {
        this(identifierParser, expressionParser, DeclarationType::exists, DataType::exists);
    }

    @Override
    public boolean canStart(TokenStream stream) {
        return StatementParser.peekMatches(stream, 0, declarationKeywordMatcher);
    }

    @Override
    public Result<IterationStep<DeclarationKeywordNode>> parse(TokenStream stream) {
        Result<IterationStep<Token>> declResult = stream.consume(declarationKeywordMatcher);
        if (!declResult.isCorrect()) {
            return Result.failure(((IncorrectResult<IterationStep<Token>>) declResult).error());
        }
        IterationStep<Token> step = ((CorrectResult<IterationStep<Token>>) declResult).value();
        Token keywordToken = step.value();
        DeclarationType declType = DeclarationType.fromToken(keywordToken).orElseThrow();
        return parseIdentifier(keywordToken, declType, (TokenStream) step.next());
    }

    private Result<IterationStep<DeclarationKeywordNode>> parseIdentifier(
            Token keywordToken, DeclarationType declType, TokenStream stream) {
        return switch (identifierParser.parse(stream)) {
            case CorrectResult<IterationStep<IdentifierNode>>(
                            IterationStep<IdentifierNode> idStep) ->
                    parseColon(keywordToken, declType, idStep.value(), (TokenStream) idStep.next());
            case IncorrectResult<IterationStep<IdentifierNode>>(String err) -> Result.failure(err);
        };
    }

    private Result<IterationStep<DeclarationKeywordNode>> parseColon(
            Token keywordToken,
            DeclarationType declType,
            IdentifierNode identifier,
            TokenStream stream) {
        return switch (stream.consume(TokenType.COLON)) {
            case CorrectResult<IterationStep<Token>>(IterationStep<Token> colonStep) ->
                    parseType(keywordToken, declType, identifier, (TokenStream) colonStep.next());
            case IncorrectResult<IterationStep<Token>>(String err) -> Result.failure(err);
        };
    }

    private Result<IterationStep<DeclarationKeywordNode>> parseType(
            Token keywordToken,
            DeclarationType declType,
            IdentifierNode identifier,
            TokenStream stream) {
        Result<IterationStep<Token>> typeResult = stream.consume(literalMatcher);

        return switch (typeResult) {
            case CorrectResult<IterationStep<Token>>(IterationStep<Token> typeStep) -> {
                DataType declaredType =
                        DataType.fromTokenType(typeStep.value().type())
                                .or(() -> DataType.fromKeyword(typeStep.value().value()))
                                .orElse(null);
                DeclarationInfo info = new DeclarationInfo(declType, declaredType, keywordToken);
                yield parseEnding(info, identifier, (TokenStream) typeStep.next());
            }
            case IncorrectResult<IterationStep<Token>>(String err) -> Result.failure(err);
        };
    }

    private Result<IterationStep<DeclarationKeywordNode>> parseEnding(
            DeclarationInfo info, IdentifierNode identifier, TokenStream stream) {
        return switch (parseInitializer(stream)) {
            case CorrectResult<IterationStep<ExpressionNode>>(var initializer) ->
                    expectSemicolon(info, identifier, initializer);
            case IncorrectResult<IterationStep<ExpressionNode>>(String err) -> Result.failure(err);
        };
    }

    private Result<IterationStep<ExpressionNode>> parseInitializer(TokenStream stream) {
        return switch (stream.consume(TokenType.EQUAL)) {
            case CorrectResult<IterationStep<Token>>(var equalStep) ->
                    expressionParser.parse((TokenStream) equalStep.next());
            case IncorrectResult<IterationStep<Token>> noEqual ->
                    Result.success(new IterationStep<>(new NilExpressionNode(), stream));
        };
    }

    private Result<IterationStep<DeclarationKeywordNode>> expectSemicolon(
            DeclarationInfo info,
            IdentifierNode identifier,
            IterationStep<ExpressionNode> initializer) {
        TokenStream afterInitializer = (TokenStream) initializer.next();
        return switch (afterInitializer.consume(TokenType.SEMICOLON)) {
            case CorrectResult<IterationStep<Token>>(var semiStep) ->
                    Result.success(
                            new IterationStep<>(
                                    NodeFactory.createDeclaration(
                                            info,
                                            identifier,
                                            initializer.value(),
                                            semiStep.value()),
                                    (TokenStream) semiStep.next()));
            case IncorrectResult<IterationStep<Token>>(String err) -> Result.failure(err);
        };
    }
}
