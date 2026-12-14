/*
 * My Project
 */

package builtin;

import builtin.provider.EnvProvider;
import java.util.List;
import java.util.function.Consumer;
import node.expression.literal.DataType;

public class ReadEnvFunction implements BuiltInFunction {
    private final EnvProvider envProvider;

    public ReadEnvFunction(EnvProvider envProvider) {
        this.envProvider = envProvider;
    }

    public ReadEnvFunction() {
        this(System::getenv);
    }

    @Override
    public String name() {
        return "readEnv";
    }

    @Override
    public void execute(List<Object> arguments, Consumer<String> outputEmitter) {
        // Builtin function evaluation handles return values
    }

    public Object evaluate(List<Object> arguments, DataType targetType) {
        if (arguments.isEmpty()) {
            throw new RuntimeException("readEnv requires 1 argument (env var name)");
        }
        String varName = String.valueOf(arguments.get(0));
        String envValue =
                (envProvider != null) ? envProvider.getEnv(varName) : System.getenv(varName);

        if (envValue == null) {
            throw new RuntimeException("Environment variable '" + varName + "' is not set");
        }

        return ValueCoercion.coerce(envValue, targetType, "env var value");
    }
}
