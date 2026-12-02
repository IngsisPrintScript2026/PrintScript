/*
 * My Project
 */

package cli.unit;

import static org.junit.jupiter.api.Assertions.assertTrue;

import cli.CliEngine;
import engine.Engine;
import java.io.ByteArrayInputStream;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import result.Result;
import version.Version;

class CliEngineFormatUnitTest {

    @Test
    @DisplayName(
            "Given: CliEngine format method | When: formatting code | Then: formats output to"
                    + " writer")
    void cliEngine_whenInvokingFormatMethod_thenFormatsSuccessfully() {
        // Given: unformatted source code
        String inputCode = "let x: string = \"hello\";\nprintln(x);\n";
        Engine engine = new CliEngine();
        ByteArrayInputStream in =
                new ByteArrayInputStream(inputCode.getBytes(StandardCharsets.UTF_8));
        StringWriter writer = new StringWriter();

        // When: formatting with CliEngine
        Result<String> result = engine.format(Version.V_1_0, in, null, writer);

        // Then: format succeeds
        assertTrue(result.isCorrect());
        String formatted = writer.toString();
        assertTrue(formatted.contains("let x: string = \"hello\";"));
        assertTrue(formatted.contains("println(x);"));
    }
}
