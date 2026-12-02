/*
 * My Project
 */

package sca.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import result.CorrectResult;
import result.IncorrectResult;
import result.Result;

class ScaRegressionIntegrationTest {
    private static final String READ_INPUT_RULE_ONLY =
            "mandatory-variable-or-literal-in-readInput: true\n";

    private static List<String> violations(Result<List<String>> result) {
        return switch (result) {
            case CorrectResult<List<String>>(List<String> value) -> value;
            case IncorrectResult<List<String>>(String error) ->
                    fail("Expected a successful lint result but got: " + error);
        };
    }

    @Test
    @DisplayName(
            "Given: the readInput rule on | When: an assignment receives readInput of an"
                    + " expression | Then: the violation is reported, as it is for declarations")
    void astSca_whenAssigningReadInputOfExpression_thenReportsViolation() {
        // Given
        String source = "let n: string = \"x\";\nn = readInput(\"a\" + \"b\");\n";

        // When
        List<String> found = violations(LintRunner.lint(source, READ_INPUT_RULE_ONLY));

        // Then
        assertEquals(1, found.size(), found.toString());
        assertTrue(
                found.get(0).contains("Function 'readInput'") && found.get(0).contains("line 2"));
    }

    @Test
    @DisplayName(
            "Given: only the readInput rule on | When: println receives an expression | Then:"
                    + " nothing is reported, println is not readInput")
    void astSca_whenOnlyReadInputRule_thenIgnoresPrintln() {
        // Given
        String source = "println(1 + 2);\n";

        // When
        List<String> found = violations(LintRunner.lint(source, READ_INPUT_RULE_ONLY));

        // Then
        assertTrue(found.isEmpty(), found.toString());
    }
}
