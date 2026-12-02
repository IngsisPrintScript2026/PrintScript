/*
 * My Project
 */

package interpreter.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import builtin.ReadInputFunction;
import interpreter.fake.FakeInputProvider;
import interpreter.fake.SpyOutput;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import node.expression.literal.DataType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ReadInputFunctionUnitTest {

    private static Object read(String input, DataType target) {
        return new ReadInputFunction(new FakeInputProvider(input))
                .evaluate(List.of("prompt"), target, new SpyOutput());
    }

    private static String failureReading(String input, DataType target) {
        return assertThrows(RuntimeException.class, () -> read(input, target)).getMessage();
    }

    @Test
    @DisplayName("Given: ReadInputFunction | When: asking its name | Then: is readInput")
    void readInput_whenAskingName_thenIsReadInput() {
        ReadInputFunction readInput = new ReadInputFunction();

        String name = readInput.name();

        assertEquals("readInput", name);
    }

    @Test
    @DisplayName(
            "Given: a prompt and an input line | When: evaluating | Then: the prompt is emitted"
                    + " before the input is read")
    void readInput_whenEvaluating_thenEmitsPromptBeforeReading() {
        List<String> events = new ArrayList<>();
        ReadInputFunction readInput =
                new ReadInputFunction(
                        prompt -> {
                            events.add("read");
                            return "Joe";
                        });

        readInput.evaluate(List.of("Name:"), DataType.STRING, line -> events.add("out:" + line));

        assertEquals(List.of("out:Name:", "read"), events);
    }

    @Test
    @DisplayName("Given: an empty prompt | When: evaluating | Then: nothing is emitted")
    void readInput_whenPromptIsEmpty_thenEmitsNothing() {
        SpyOutput output = new SpyOutput();
        ReadInputFunction readInput = new ReadInputFunction(new FakeInputProvider("x"));

        readInput.evaluate(List.of(""), DataType.STRING, output);

        assertTrue(output.lines().isEmpty());
    }

    @Test
    @DisplayName(
            "Given: no arguments | When: evaluating | Then: reads with an empty prompt and emits"
                    + " nothing")
    void readInput_whenNoArguments_thenUsesEmptyPrompt() {
        FakeInputProvider input = new FakeInputProvider("x");
        SpyOutput output = new SpyOutput();

        new ReadInputFunction(input).evaluate(List.of(), DataType.STRING, output);

        assertEquals(List.of(""), input.prompts());
        assertTrue(output.lines().isEmpty());
    }

    @Test
    @DisplayName("Given: input \"Hola\" | When: evaluating as string | Then: returns \"Hola\"")
    void readInput_whenTargetIsString_thenReturnsRawInput() {
        Object value = read("Hola", DataType.STRING);

        assertEquals("Hola", value);
    }

    @Test
    @DisplayName("Given: input \"Hola\" | When: evaluating without target | Then: returns text")
    void readInput_whenTargetIsNull_thenReturnsRawInput() {
        Object value = read("Hola", null);

        assertEquals("Hola", value);
    }

    @Test
    @DisplayName("Given: input \" 41 \" | When: evaluating as number | Then: returns 41")
    void readInput_whenTargetIsNumber_thenParsesTrimmedInput() {
        Object value = read(" 41 ", DataType.NUMBER);

        assertEquals(new BigDecimal("41"), value);
    }

    @Test
    @DisplayName(
            "Given: input \"abc\" | When: evaluating as number | Then: fails with 'Cannot parse"
                    + " input'")
    void readInput_whenNumberIsInvalid_thenThrows() {
        String message = failureReading("abc", DataType.NUMBER);

        assertTrue(message.contains("Cannot parse input 'abc' as number"));
    }

    @Test
    @DisplayName("Given: input \"TRUE\" | When: evaluating as boolean | Then: returns true")
    void readInput_whenBooleanTrueInAnyCase_thenReturnsTrue() {
        Object value = read("TRUE", DataType.BOOLEAN);

        assertEquals(Boolean.TRUE, value);
    }

    @Test
    @DisplayName("Given: input \"false\" | When: evaluating as boolean | Then: returns false")
    void readInput_whenBooleanFalse_thenReturnsFalse() {
        Object value = read("false", DataType.BOOLEAN);

        assertEquals(Boolean.FALSE, value);
    }

    @Test
    @DisplayName(
            "Given: input \"Hola\" | When: evaluating as boolean | Then: fails with 'Cannot parse"
                    + " input 'Hola' as boolean'")
    void readInput_whenBooleanIsInvalid_thenThrows() {
        String message = failureReading("Hola", DataType.BOOLEAN);

        assertTrue(message.contains("Cannot parse input 'Hola' as boolean"));
    }

    @Test
    @DisplayName("Given: no more input lines | When: evaluating | Then: fails with 'Input is null'")
    void readInput_whenInputIsExhausted_thenThrows() {
        ReadInputFunction readInput = new ReadInputFunction(new FakeInputProvider());

        RuntimeException error =
                assertThrows(
                        RuntimeException.class,
                        () -> readInput.evaluate(List.of("p"), DataType.STRING, null));

        assertTrue(error.getMessage().contains("Input is null"));
    }

    @Test
    @DisplayName("Given: no input provider | When: evaluating as string | Then: returns empty text")
    void readInput_whenProviderIsNull_thenReturnsEmptyString() {
        ReadInputFunction readInput = new ReadInputFunction(null);

        Object value = readInput.evaluate(List.of("p"), DataType.STRING, null);

        assertEquals("", value);
    }

    @Test
    @DisplayName(
            "Given: the default ReadInputFunction | When: evaluating as string | Then: returns"
                    + " empty text")
    void readInput_whenDefaultConstructed_thenReadsEmptyString() {
        ReadInputFunction readInput = new ReadInputFunction();

        Object value = readInput.evaluate(List.of(), DataType.STRING, null);

        assertEquals("", value);
    }

    @Test
    @DisplayName(
            "Given: readInput used as a statement | When: executing | Then: emits the prompt and"
                    + " consumes one input line")
    void readInput_whenExecutedAsStatement_thenEmitsPromptAndReads() {
        FakeInputProvider input = new FakeInputProvider("ignored");
        SpyOutput output = new SpyOutput();

        new ReadInputFunction(input).execute(List.of("Press enter"), output);

        assertEquals(List.of("Press enter"), output.lines());
        assertEquals(List.of("Press enter"), input.prompts());
    }

    @Test
    @DisplayName(
            "Given: readInput as a statement without provider or prompt | When: executing | Then:"
                    + " emits nothing")
    void readInput_whenExecutedWithoutProviderOrPrompt_thenEmitsNothing() {
        SpyOutput output = new SpyOutput();

        new ReadInputFunction(null).execute(List.of(), output);

        assertTrue(output.lines().isEmpty());
    }
}
