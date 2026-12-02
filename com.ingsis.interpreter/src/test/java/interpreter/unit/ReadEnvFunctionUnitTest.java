/*
 * My Project
 */

package interpreter.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import builtin.ReadEnvFunction;
import interpreter.fake.FakeEnvProvider;
import interpreter.fake.SpyOutput;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import node.expression.literal.DataType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ReadEnvFunctionUnitTest {
    private static final String UNSET = "PRINTSCRIPT_TEST_SURELY_UNSET_VARIABLE";

    private static Object readEnv(String value, DataType target) {
        return new ReadEnvFunction(new FakeEnvProvider(Map.of("VAR", value)))
                .evaluate(List.of("VAR"), target);
    }

    private static String failureReading(String value, DataType target) {
        return assertThrows(RuntimeException.class, () -> readEnv(value, target)).getMessage();
    }

    @Test
    @DisplayName("Given: ReadEnvFunction | When: asking its name | Then: is readEnv")
    void readEnv_whenAskingName_thenIsReadEnv() {
        ReadEnvFunction readEnv = new ReadEnvFunction();

        String name = readEnv.name();

        assertEquals("readEnv", name);
    }

    @Test
    @DisplayName("Given: VAR=hello | When: evaluating as string | Then: returns \"hello\"")
    void readEnv_whenTargetIsString_thenReturnsRawValue() {
        Object value = readEnv("hello", DataType.STRING);

        assertEquals("hello", value);
    }

    @Test
    @DisplayName("Given: VAR=hello | When: evaluating without target | Then: returns \"hello\"")
    void readEnv_whenTargetIsNull_thenReturnsRawValue() {
        Object value = readEnv("hello", null);

        assertEquals("hello", value);
    }

    @Test
    @DisplayName("Given: VAR=8080 | When: evaluating as number | Then: returns 8080")
    void readEnv_whenTargetIsNumber_thenParsesValue() {
        Object value = readEnv("8080", DataType.NUMBER);

        assertEquals(new BigDecimal("8080"), value);
    }

    @Test
    @DisplayName(
            "Given: VAR=abc | When: evaluating as number | Then: fails with 'Cannot parse env var"
                    + " value'")
    void readEnv_whenNumberIsInvalid_thenThrows() {
        String message = failureReading("abc", DataType.NUMBER);

        assertTrue(message.contains("Cannot parse env var value 'abc' as number"));
    }

    @Test
    @DisplayName("Given: VAR=True | When: evaluating as boolean | Then: returns true")
    void readEnv_whenBooleanTrue_thenReturnsTrue() {
        Object value = readEnv("True", DataType.BOOLEAN);

        assertEquals(Boolean.TRUE, value);
    }

    @Test
    @DisplayName("Given: VAR=false | When: evaluating as boolean | Then: returns false")
    void readEnv_whenBooleanFalse_thenReturnsFalse() {
        Object value = readEnv("false", DataType.BOOLEAN);

        assertEquals(Boolean.FALSE, value);
    }

    @Test
    @DisplayName("Given: VAR=maybe | When: evaluating as boolean | Then: fails with 'as boolean'")
    void readEnv_whenBooleanIsInvalid_thenThrows() {
        String message = failureReading("maybe", DataType.BOOLEAN);

        assertTrue(message.contains("Cannot parse env var value 'maybe' as boolean"));
    }

    @Test
    @DisplayName("Given: an unset variable | When: evaluating | Then: fails with 'is not set'")
    void readEnv_whenVariableIsMissing_thenThrows() {
        ReadEnvFunction readEnv = new ReadEnvFunction(new FakeEnvProvider());

        RuntimeException error =
                assertThrows(
                        RuntimeException.class,
                        () -> readEnv.evaluate(List.of("MISSING"), DataType.STRING));

        assertTrue(error.getMessage().contains("Environment variable 'MISSING' is not set"));
    }

    @Test
    @DisplayName("Given: no arguments | When: evaluating | Then: fails with 'requires 1 argument'")
    void readEnv_whenNoArguments_thenThrows() {
        ReadEnvFunction readEnv = new ReadEnvFunction(new FakeEnvProvider());

        RuntimeException error =
                assertThrows(
                        RuntimeException.class, () -> readEnv.evaluate(List.of(), DataType.STRING));

        assertTrue(error.getMessage().contains("requires 1 argument"));
    }

    @Test
    @DisplayName(
            "Given: no provider | When: evaluating an unset variable | Then: falls back to the"
                    + " process environment and fails with 'is not set'")
    void readEnv_whenProviderIsNull_thenUsesProcessEnvironment() {
        ReadEnvFunction readEnv = new ReadEnvFunction(null);

        RuntimeException error =
                assertThrows(
                        RuntimeException.class,
                        () -> readEnv.evaluate(List.of(UNSET), DataType.STRING));

        assertTrue(error.getMessage().contains(UNSET));
    }

    @Test
    @DisplayName("Given: readEnv used as a statement | When: executing | Then: emits nothing")
    void readEnv_whenExecutedAsStatement_thenEmitsNothing() {
        SpyOutput output = new SpyOutput();

        new ReadEnvFunction(new FakeEnvProvider()).execute(List.of("VAR"), output);

        assertTrue(output.lines().isEmpty());
    }
}
