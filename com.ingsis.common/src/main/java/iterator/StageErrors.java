/*
 * My Project
 */

package iterator;

import java.util.Locale;
import position.Position;

// Convenciones compartidas por todas las capas (CharStream, Lexer, sintáctica, semántica,
// intérprete): un "EOF" marca el fin normal del stream, y los errores se etiquetan
// "<Tipo> error: <mensaje> [<ubicación>]" sin duplicar el prefijo.
public final class StageErrors {
    public static final String END_OF_INPUT = "EOF";

    private StageErrors() {}

    public static boolean isEndOfInput(String error) {
        return error.toUpperCase(Locale.ROOT).startsWith(END_OF_INPUT);
    }

    public static String labelled(String kind, String error, String location) {
        String prefix = kind + " error";
        String message = error.startsWith(prefix) ? error : prefix + ": " + error;
        return message + " [" + location + "]";
    }

    public static String describe(Position position) {
        return position != null ? position.describe() : "an unknown position";
    }
}
