/*
 * My Project
 */

package interpreter.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import builtin.DefaultFunctionRegistry;
import interpreter.fake.FakeEnvProvider;
import interpreter.fake.FakeInputProvider;
import interpreter.fake.SpyBuiltInFunction;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DefaultFunctionRegistryUnitTest {

    private static DefaultFunctionRegistry builtIns() {
        return new DefaultFunctionRegistry(new FakeInputProvider(), new FakeEnvProvider());
    }

    @Test
    @DisplayName(
            "Given: the built-in registry | When: asking for println, readInput and readEnv |"
                    + " Then: all are registered")
    void registry_whenAskingForBuiltIns_thenAllAreRegistered() {
        DefaultFunctionRegistry registry = builtIns();

        assertTrue(registry.contains("println"));
        assertTrue(registry.contains("readInput"));
        assertTrue(registry.contains("readEnv"));
    }

    @Test
    @DisplayName(
            "Given: the built-in registry | When: looking up READINPUT | Then: lookup ignores case")
    void registry_whenLookingUpWithOtherCase_thenFindsFunction() {
        DefaultFunctionRegistry registry = builtIns();

        String name = registry.get("READINPUT").name();

        assertEquals("readInput", name);
    }

    @Test
    @DisplayName("Given: the built-in registry | When: looking up 'foo' | Then: it is absent")
    void registry_whenLookingUpUnknownFunction_thenIsAbsent() {
        DefaultFunctionRegistry registry = builtIns();

        assertFalse(registry.contains("foo"));
        assertNull(registry.get("foo"));
    }

    @Test
    @DisplayName("Given: the built-in registry | When: looking up null | Then: it is absent")
    void registry_whenLookingUpNull_thenIsAbsent() {
        DefaultFunctionRegistry registry = builtIns();

        assertFalse(registry.contains(null));
        assertNull(registry.get(null));
    }

    @Test
    @DisplayName(
            "Given: a registry built from a custom list | When: looking it up | Then: returns that"
                    + " function")
    void registry_whenBuiltFromList_thenRegistersEachFunction() {
        SpyBuiltInFunction custom = new SpyBuiltInFunction("shout");

        DefaultFunctionRegistry registry = new DefaultFunctionRegistry(List.of(custom));

        assertSame(custom, registry.get("shout"));
    }

    @Test
    @DisplayName("Given: the default registry | When: asking for println | Then: it is registered")
    void registry_whenDefaultConstructed_thenHasPrintln() {
        DefaultFunctionRegistry registry = new DefaultFunctionRegistry();

        assertTrue(registry.contains("println"));
    }
}
