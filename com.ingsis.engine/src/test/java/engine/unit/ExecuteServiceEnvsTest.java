/*
 * My Project
 */

package engine.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import engine.Engine;
import engine.InputSupplier;
import engine.OutputEmitter;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import result.Result;
import service.ExecuteService;
import service.ExecutionContext;
import version.Version;

/** readEnv sees only the envs given to interpret, never the host's environment. */
class ExecuteServiceEnvsTest {

    private static Result<String> run(String code, Map<String, String> envs, List<String> out) {
        return new ExecuteService()
                .interpret(
                        new ExecutionContext(
                                Version.V_1_1,
                                out::add,
                                prompt -> "",
                                new ByteArrayInputStream(code.getBytes(StandardCharsets.UTF_8)),
                                envs == null ? Map.of() : envs));
    }

    @Test
    void readEnvReadsTheGivenEnvs() {
        List<String> out = new ArrayList<>();
        Result<String> result =
                run(
                        "const name: string = readEnv(\"NAME\");\nprintln(name);\n",
                        Map.of("NAME", "Ana"),
                        out);

        assertTrue(result.isCorrect());
        assertEquals(List.of("Ana"), out);
    }

    @Test
    void theHostEnvironmentIsNotVisible() {
        String hostPath = System.getenv("PATH");
        List<String> out = new ArrayList<>();
        run("const p: string = readEnv(\"PATH\");\nprintln(p);\n", null, out);

        assertFalse(hostPath != null && out.contains(hostPath));
    }

    @Test
    void enginesThatDoNotIsolateEnvsRunTheContextAsBefore() {
        List<Version> seen = new ArrayList<>();
        Engine plain =
                new Engine() {
                    @Override
                    public Result<String> validate(Version version, InputStream in) {
                        return Result.success("ok");
                    }

                    @Override
                    public Result<String> interpret(
                            Version version,
                            OutputEmitter emitter,
                            InputSupplier supplier,
                            InputStream in) {
                        seen.add(version);
                        emitter.emit(supplier.readInput("?"));
                        return Result.success("ran");
                    }

                    @Override
                    public Result<String> format(
                            Version version, InputStream in, InputStream config, Writer writer) {
                        return Result.success("");
                    }

                    @Override
                    public Result<String> analyze(
                            Version version, InputStream in, InputStream config) {
                        return Result.success("");
                    }
                };
        List<String> out = new ArrayList<>();

        Result<String> result =
                plain.interpret(
                        new ExecutionContext(
                                Version.V_1_0,
                                out::add,
                                prompt -> "typed",
                                new ByteArrayInputStream(new byte[0]),
                                Map.of("IGNORED", "x")));

        assertTrue(result.isCorrect());
        assertEquals(List.of(Version.V_1_0), seen);
        assertEquals(List.of("typed"), out);
    }
}
