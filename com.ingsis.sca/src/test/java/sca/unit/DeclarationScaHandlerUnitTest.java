/*
 * My Project
 */

package sca.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static sca.fake.ScaNodes.call;
import static sca.fake.ScaNodes.declare;
import static sca.fake.ScaNodes.let;
import static sca.fake.ScaNodes.sumAt;
import static sca.fake.ScaNodes.text;

import java.util.List;
import node.DeclarationKeywordNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import sca.ASTSca;
import sca.ScaContext;
import sca.handler.DeclarationScaHandler;
import semantic.environment.SemanticEnvironment;

class DeclarationScaHandlerUnitTest {

    private static List<String> check(DeclarationKeywordNode decl, ScaContext context) {
        return new DeclarationScaHandler()
                .check(decl, new SemanticEnvironment(), context, new ASTSca(context));
    }

    private static ScaContext naming(String format) {
        return new ScaContext(format, false, false);
    }

    @Test
    @DisplayName(
            "Given: camel case convention | When: declaring 'myVariable2' | Then: reports no"
                    + " violation")
    void declarationHandler_whenCamelCaseNameUnderCamelCase_thenNoViolation() {
        DeclarationKeywordNode decl = let("myVariable2", 1, 5);

        List<String> violations = check(decl, naming("camel case"));

        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName(
            "Given: camel case convention | When: declaring 'my_variable' at line 3, column 5 |"
                    + " Then: reports the name, the convention and the position")
    void declarationHandler_whenSnakeCaseNameUnderCamelCase_thenReportsViolationWithPosition() {
        DeclarationKeywordNode decl = let("my_variable", 3, 5);

        List<String> violations = check(decl, naming("camel case"));

        assertEquals(1, violations.size());
        String violation = violations.get(0);
        assertTrue(violation.contains("'my_variable'"));
        assertTrue(violation.contains("camel case"));
        assertTrue(violation.contains("line 3, column 5"));
    }

    @Test
    @DisplayName(
            "Given: camel case convention | When: declaring a name starting with uppercase | Then:"
                    + " reports a violation")
    void declarationHandler_whenPascalCaseNameUnderCamelCase_thenReportsViolation() {
        DeclarationKeywordNode decl = let("MyVariable", 1, 5);

        List<String> violations = check(decl, naming("camel case"));

        assertEquals(1, violations.size());
    }

    @Test
    @DisplayName(
            "Given: snake case convention | When: declaring 'my_variable_2' | Then: reports no"
                    + " violation")
    void declarationHandler_whenSnakeCaseNameUnderSnakeCase_thenNoViolation() {
        DeclarationKeywordNode decl = let("my_variable_2", 1, 5);

        List<String> violations = check(decl, naming("snake case"));

        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName(
            "Given: snake case convention | When: declaring 'myVariable' at line 2, column 7 |"
                    + " Then: reports the name, the convention and the position")
    void declarationHandler_whenCamelCaseNameUnderSnakeCase_thenReportsViolationWithPosition() {
        DeclarationKeywordNode decl = let("myVariable", 2, 7);

        List<String> violations = check(decl, naming("snake case"));

        assertEquals(1, violations.size());
        String violation = violations.get(0);
        assertTrue(violation.contains("'myVariable'"));
        assertTrue(violation.contains("snake case"));
        assertTrue(violation.contains("line 2, column 7"));
    }

    @Test
    @DisplayName(
            "Given: the compact spellings 'camelcase' and 'snake_case' | When: checking a"
                    + " violating name | Then: both are recognised as conventions")
    void declarationHandler_whenCompactConventionSpellings_thenAreRecognised() {
        DeclarationKeywordNode decl = let("bad_Name", 1, 5);

        List<String> camel = check(decl, naming("camelcase"));
        List<String> snake = check(decl, naming("snake_case"));

        assertEquals(1, camel.size());
        assertEquals(1, snake.size());
    }

    @Test
    @DisplayName(
            "Given: a convention written with uppercase and surrounding spaces | When: checking a"
                    + " violating name | Then: it is still applied")
    void declarationHandler_whenConventionHasCaseAndSpaces_thenIsNormalised() {
        DeclarationKeywordNode decl = let("my_variable", 1, 5);

        List<String> violations = check(decl, naming("  Camel Case "));

        assertEquals(1, violations.size());
    }

    @Test
    @DisplayName(
            "Given: an unknown naming convention | When: declaring any name | Then: reports no"
                    + " violation")
    void declarationHandler_whenConventionIsUnknown_thenAcceptsEverything() {
        DeclarationKeywordNode decl = let("Whatever_Name", 1, 5);

        List<String> violations = check(decl, naming("kebab case"));

        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName(
            "Given: no or blank naming convention | When: declaring any name | Then: reports no"
                    + " violation")
    void declarationHandler_whenConventionIsMissing_thenAcceptsEverything() {
        DeclarationKeywordNode decl = let("Whatever_Name", 1, 5);

        List<String> withNull = check(decl, naming(null));
        List<String> withBlank = check(decl, naming("   "));

        assertTrue(withNull.isEmpty());
        assertTrue(withBlank.isEmpty());
    }

    @Test
    @DisplayName(
            "Given: readInput rule enabled | When: a declaration is initialised with readInput of"
                    + " an expression | Then: reports the readInput argument violation")
    void declarationHandler_whenInitializerIsReadInputWithExpression_thenReportsViolation() {
        DeclarationKeywordNode decl = declare("name", call("readInput", sumAt(1, 30)));
        ScaContext context = new ScaContext(null, false, true);

        List<String> violations = check(decl, context);

        assertEquals(1, violations.size());
        assertTrue(violations.get(0).contains("'readInput'"));
    }

    @Test
    @DisplayName(
            "Given: readInput rule disabled | When: a declaration is initialised with readInput of"
                    + " an expression | Then: reports no violation")
    void declarationHandler_whenReadInputRuleDisabled_thenNoViolationForInitializer() {
        DeclarationKeywordNode decl = declare("name", call("readInput", sumAt(1, 30)));

        List<String> violations = check(decl, new ScaContext());

        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName(
            "Given: both argument rules enabled | When: a declaration is initialised with a plain"
                    + " expression | Then: reports no violation")
    void declarationHandler_whenInitializerIsPlainExpression_thenNoViolation() {
        DeclarationKeywordNode decl = declare("total", sumAt(1, 15));
        ScaContext context = new ScaContext(null, true, true);

        List<String> violations = check(decl, context);

        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName(
            "Given: a declaration without initializer | When: checking it | Then: only the name is"
                    + " validated")
    void declarationHandler_whenNoInitializer_thenOnlyNameIsChecked() {
        DeclarationKeywordNode decl = declare("ok_name", null);

        List<String> violations = check(decl, naming("snake case"));

        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName(
            "Given: a readInput initializer with a literal argument | When: readInput rule is"
                    + " enabled | Then: reports no violation")
    void declarationHandler_whenReadInputArgumentIsLiteral_thenNoViolation() {
        DeclarationKeywordNode decl = declare("name", call("readInput", text("Name:")));

        List<String> violations = check(decl, new ScaContext(null, false, true));

        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName(
            "Given: DeclarationScaHandler | When: asking its node type | Then: it handles"
                    + " declarations")
    void declarationHandler_whenAskingNodeType_thenIsDeclaration() {
        DeclarationScaHandler handler = new DeclarationScaHandler();

        Class<DeclarationKeywordNode> type = handler.nodeType();

        assertEquals(DeclarationKeywordNode.class, type);
    }
}
