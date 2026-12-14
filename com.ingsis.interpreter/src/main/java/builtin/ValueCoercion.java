/*
 * My Project
 */

package builtin;

import java.math.BigDecimal;
import java.util.Locale;
import node.expression.literal.DataType;

// Convierte el texto que devuelven readInput y readEnv al tipo de la variable que lo recibe.
final class ValueCoercion {
    private ValueCoercion() {}

    // source nombra el origen en los mensajes de error ("input", "env var value").
    static Object coerce(String raw, DataType targetType, String source) {
        DataType type = (targetType == null) ? DataType.STRING : targetType;
        return switch (type) {
            case STRING -> raw;
            case NUMBER -> parseNumber(raw, source);
            case BOOLEAN -> parseBoolean(raw, source);
        };
    }

    private static BigDecimal parseNumber(String raw, String source) {
        try {
            return new BigDecimal(raw.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(cannotParse(raw, source, "number"), e);
        }
    }

    private static Boolean parseBoolean(String raw, String source) {
        String clean = raw.trim().toLowerCase(Locale.ROOT);
        if (clean.equals("true")) {
            return Boolean.TRUE;
        }
        if (clean.equals("false")) {
            return Boolean.FALSE;
        }
        throw new IllegalArgumentException(cannotParse(raw, source, "boolean"));
    }

    private static String cannotParse(String raw, String source, String type) {
        return "Cannot parse " + source + " '" + raw + "' as " + type;
    }
}
