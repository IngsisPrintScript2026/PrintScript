/*
 * My Project
 */

package interpreter.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.math.MathContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import value.PrintScriptValues;

class PrintScriptValuesUnitTest {

    @Test
    @DisplayName(
            "Given: the number 3.0 | When: normalizing | Then: insignificant zeros are dropped")
    void normalize_whenNumberHasTrailingZeros_thenStripsThem() {
        BigDecimal number = new BigDecimal("3.0");

        BigDecimal normalized = PrintScriptValues.normalize(number);

        assertEquals("3", normalized.toPlainString());
        assertEquals(0, normalized.scale());
    }

    @Test
    @DisplayName(
            "Given: the number 1E+2 | When: normalizing | Then: becomes 100 with scale 0 (no"
                    + " exponent)")
    void normalize_whenNumberHasNegativeScale_thenReturnsScaleZero() {
        BigDecimal number = new BigDecimal("1E+2");

        BigDecimal normalized = PrintScriptValues.normalize(number);

        assertEquals(new BigDecimal("100"), normalized);
        assertEquals(0, normalized.scale());
    }

    @Test
    @DisplayName("Given: the number 2.50 | When: normalizing | Then: keeps significant decimals")
    void normalize_whenNumberHasSignificantDecimals_thenKeepsThem() {
        BigDecimal number = new BigDecimal("2.50");

        BigDecimal normalized = PrintScriptValues.normalize(number);

        assertEquals("2.5", normalized.toPlainString());
    }

    @Test
    @DisplayName("Given: a number with exponent | When: displaying | Then: uses plain notation")
    void display_whenNumberHasExponent_thenPrintsPlainString() {
        BigDecimal number = new BigDecimal("1E+2");

        String shown = PrintScriptValues.display(number);

        assertEquals("100", shown);
    }

    @Test
    @DisplayName("Given: the number 3.000 | When: displaying | Then: prints 3")
    void display_whenNumberHasTrailingZeros_thenPrintsWithoutThem() {
        BigDecimal number = new BigDecimal("3.000");

        String shown = PrintScriptValues.display(number);

        assertEquals("3", shown);
    }

    @Test
    @DisplayName("Given: a string value | When: displaying | Then: prints it unchanged")
    void display_whenValueIsString_thenPrintsItUnchanged() {
        String text = "Hello 1.0";

        String shown = PrintScriptValues.display(text);

        assertEquals("Hello 1.0", shown);
    }

    @Test
    @DisplayName("Given: a boolean value | When: displaying | Then: prints true/false")
    void display_whenValueIsBoolean_thenPrintsLiteral() {
        Boolean flag = Boolean.TRUE;

        String shown = PrintScriptValues.display(flag);

        assertEquals("true", shown);
    }

    @Test
    @DisplayName("Given: a null value | When: displaying | Then: prints null")
    void display_whenValueIsNull_thenPrintsNull() {
        Object nothing = null;

        String shown = PrintScriptValues.display(nothing);

        assertEquals("null", shown);
    }

    @Test
    @DisplayName(
            "Given: the division context | When: inspecting it | Then: it is DECIMAL64 (16 digits)")
    void divisionContext_whenInspected_thenIsDecimal64() {
        MathContext expected = MathContext.DECIMAL64;

        MathContext actual = PrintScriptValues.DIVISION_CONTEXT;

        assertEquals(expected, actual);
    }
}
