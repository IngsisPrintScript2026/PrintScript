/*
 * My Project
 */

package syntactic.util;

import iterator.IterationStep;
import java.util.ArrayList;
import java.util.List;
import node.Node;
import result.CorrectResult;
import result.IncorrectResult;
import result.Result;
import syntactic.Parser;
import token.SymbolType;
import tokenstream.TokenStream;

public final class ArgumentsParserUtils {
    private ArgumentsParserUtils() {}

    public record Delimiters(
            SymbolType openSymbol, SymbolType closeSymbol, SymbolType separatorSymbol) {}

    public static <T extends Node> Result<IterationStep<List<T>>> parseSeparatedList(
            TokenStream stream, Parser<T> itemParser, Delimiters delimiters) {
        Result<TokenStream> openRes = SymbolStreams.consume(stream, delimiters.openSymbol());
        if (!openRes.isCorrect()) {
            return Result.failure(((IncorrectResult<TokenStream>) openRes).error());
        }
        TokenStream currentStream = ((CorrectResult<TokenStream>) openRes).value();
        if (SymbolStreams.isNext(currentStream, delimiters.closeSymbol())) {
            return consumeClose(currentStream, delimiters.closeSymbol(), new ArrayList<>());
        }
        return parseItems(currentStream, itemParser, delimiters, new ArrayList<>());
    }

    private static <T extends Node> Result<IterationStep<List<T>>> parseItems(
            TokenStream stream, Parser<T> parser, Delimiters delims, List<T> items) {
        Result<IterationStep<T>> itemRes = parser.parse(stream);
        if (!itemRes.isCorrect()) {
            return Result.failure(((IncorrectResult<IterationStep<T>>) itemRes).error());
        }
        IterationStep<T> step = ((CorrectResult<IterationStep<T>>) itemRes).value();
        items.add(step.value());
        TokenStream nextStream = (TokenStream) step.next();
        if (SymbolStreams.isNext(nextStream, delims.closeSymbol())) {
            return consumeClose(nextStream, delims.closeSymbol(), items);
        }
        if (SymbolStreams.isNext(nextStream, delims.separatorSymbol())) {
            return parseItems(
                    advanceAfterSeparator(nextStream, delims.separatorSymbol()),
                    parser,
                    delims,
                    items);
        }
        return Result.failure("Expected ',' or ')' in argument list");
    }

    private static <T extends Node> Result<IterationStep<List<T>>> consumeClose(
            TokenStream stream, SymbolType closeSymbol, List<T> items) {
        Result<TokenStream> closeRes = SymbolStreams.consume(stream, closeSymbol);
        if (!closeRes.isCorrect())
            return Result.failure(((IncorrectResult<TokenStream>) closeRes).error());
        return Result.success(
                new IterationStep<>(items, ((CorrectResult<TokenStream>) closeRes).value()));
    }

    private static TokenStream advanceAfterSeparator(TokenStream stream, SymbolType sep) {
        // El separador ya se verificó con isNext, así que el consumo no puede fallar.
        return ((CorrectResult<TokenStream>) SymbolStreams.consume(stream, sep)).value();
    }
}
