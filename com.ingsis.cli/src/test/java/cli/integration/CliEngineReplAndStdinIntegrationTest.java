/*
 * My Project
 */

package cli.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;

import cli.CliEngine;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;

class CliEngineReplAndStdinIntegrationTest {

    @Test
    @DisplayName(
            "Given: CliEngine REPL and STDIN | When: feeding input through System.in | Then:"
                    + " processes lines, REPL loop, and commands correctly")
    void cliEngine_whenFeedingSystemIn_thenProcessesReplAndCommandsCorrectly() throws Exception {
        InputStream origIn = System.in;
        try {
            String replInput = "let a: number = 10;\n\nlet b number = 20;\n\nexit\n";
            InputStream replStream =
                    new InputStream() {
                        private final ByteArrayInputStream inner =
                                new ByteArrayInputStream(
                                        replInput.getBytes(StandardCharsets.UTF_8));

                        @Override
                        public int read() {
                            return inner.read();
                        }

                        @Override
                        public int available() {
                            return 0;
                        }
                    };
            System.setIn(replStream);
            CliEngine cli = new CliEngine();
            int exitCode = cli.call();

            assertEquals(0, exitCode);

            String code = "let x: number = 42;\nprintln(x);\n";
            System.setIn(new ByteArrayInputStream(code.getBytes(StandardCharsets.UTF_8)));
            CommandLine cmd = new CommandLine(new CliEngine());
            int exitCodeStdin = cmd.execute("Execution", "-v", "1.0");

            assertEquals(0, exitCodeStdin);
        } finally {
            System.setIn(origIn);
        }
    }
}
