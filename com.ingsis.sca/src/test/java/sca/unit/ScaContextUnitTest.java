/*
 * My Project
 */

package sca.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import sca.ScaContext;

class ScaContextUnitTest {

    @Test
    @DisplayName(
            "Given: no configuration | When: creating the default ScaContext | Then: no naming"
                    + " convention is enforced")
    void scaContext_whenCreatedWithDefaults_thenHasNoIdentifierFormat() {
        ScaContext context = new ScaContext();

        assertNull(context.identifierFormat());
    }

    @Test
    @DisplayName(
            "Given: no configuration | When: creating the default ScaContext | Then: the println"
                    + " and readInput argument rules are disabled")
    void scaContext_whenCreatedWithDefaults_thenArgumentRulesAreDisabled() {
        ScaContext context = new ScaContext();

        assertFalse(context.mandatoryLiteralOrIdentifierInPrintln());
        assertFalse(context.mandatoryLiteralOrIdentifierInReadInput());
    }

    @Test
    @DisplayName(
            "Given: explicit rule values | When: creating the ScaContext | Then: exposes exactly"
                    + " those values")
    void scaContext_whenCreatedWithExplicitRules_thenExposesThem() {
        String format = "snake case";

        ScaContext context = new ScaContext(format, true, true);

        assertEquals("snake case", context.identifierFormat());
        assertTrue(context.mandatoryLiteralOrIdentifierInPrintln());
        assertTrue(context.mandatoryLiteralOrIdentifierInReadInput());
    }
}
