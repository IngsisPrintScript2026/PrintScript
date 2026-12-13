/*
 * My Project
 */

package engine;

import java.io.InputStream;
import java.io.Writer;
import result.Result;
import service.ExecutionContext;
import version.Version;

public interface Engine {
    Result<String> validate(Version version, InputStream in);

    Result<String> interpret(
            Version version, OutputEmitter emitter, InputSupplier supplier, InputStream in);

    /**
     * Runs {@code ctx}. With {@code ctx.envs()} set, readEnv only sees those variables instead of
     * the process environment. Engines that do not isolate envs (e.g. the CLI) ignore them.
     */
    default Result<String> interpret(ExecutionContext ctx) {
        return interpret(ctx.version(), ctx.emitter(), ctx.supplier(), ctx.in());
    }

    Result<String> format(Version version, InputStream in, InputStream config, Writer writer);

    Result<String> analyze(Version version, InputStream in, InputStream config);
}
