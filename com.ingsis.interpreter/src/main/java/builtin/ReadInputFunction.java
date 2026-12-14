/*
 * My Project
 */

package builtin;

import builtin.provider.InputProvider;
import java.util.List;
import java.util.function.Consumer;
import node.expression.literal.DataType;

public class ReadInputFunction implements BuiltInFunction {
    private final InputProvider inputProvider;

    public ReadInputFunction(InputProvider inputProvider) {
        this.inputProvider = inputProvider;
    }

    public ReadInputFunction() {
        this(prompt -> "");
    }

    @Override
    public String name() {
        return "readInput";
    }

    @Override
    public void execute(List<Object> arguments, Consumer<String> outputEmitter) {
        String prompt = emitPrompt(arguments, outputEmitter);
        if (inputProvider != null) {
            inputProvider.readInput(prompt);
        }
    }

    public Object evaluate(
            List<Object> arguments, DataType targetType, Consumer<String> outputEmitter) {
        String prompt = emitPrompt(arguments, outputEmitter);
        String input = (inputProvider != null) ? inputProvider.readInput(prompt) : "";
        return coerce(input, targetType);
    }

    // Muestra el prompt (primer argumento) si hay uno, y lo devuelve.
    private static String emitPrompt(List<Object> arguments, Consumer<String> outputEmitter) {
        String prompt = arguments.isEmpty() ? "" : String.valueOf(arguments.get(0));
        if (outputEmitter != null && !prompt.isEmpty()) {
            outputEmitter.accept(prompt);
        }
        return prompt;
    }

    private Object coerce(String raw, DataType targetType) {
        if (raw == null) {
            throw new RuntimeException("Input is null");
        }
        return ValueCoercion.coerce(raw, targetType, "input");
    }
}
