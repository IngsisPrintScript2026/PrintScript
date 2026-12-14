/*
 * My Project
 */

package syntactic.util;

import iterator.IterationStep;
import result.CorrectResult;
import result.IncorrectResult;
import result.Result;
import token.SymbolType;
import token.Token;
import tokenstream.TokenStream;

// Operaciones sobre un símbolo de puntuación que comparten los parsers de bloques y de listas.
final class SymbolStreams {
    private SymbolStreams() {}

    // Consume el símbolo y devuelve el stream que sigue, o el error del stream.
    static Result<TokenStream> consume(TokenStream stream, SymbolType symbol) {
        return switch (stream.consume(symbol.tokenType())) {
            case CorrectResult<IterationStep<Token>>(IterationStep<Token> step) ->
                    Result.success(step.nextStream());
            case IncorrectResult<IterationStep<Token>>(String error) -> Result.failure(error);
        };
    }

    // Si el próximo token es el símbolo, sin consumirlo.
    static boolean isNext(TokenStream stream, SymbolType symbol) {
        return stream.peek(0) instanceof CorrectResult<Token>(Token token)
                && SymbolType.isSymbol(token, symbol);
    }
}
