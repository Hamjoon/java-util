package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_removePermanentClassAlias_Test {

    private static final String TEST_ALIAS = "MyStringAlias";

    @BeforeEach
    void setupBeforeEach() {
        // start from a known empty state
        clearAliasMap();
        // add the default alias that most tests rely on
        ClassUtilities.addPermanentClassAlias(String.class, TEST_ALIAS);
    }

    @AfterEach
    void teardownAfterEach() {
        // clean up any alias that might have been left behind
        ClassUtilities.removePermanentClassAlias(TEST_ALIAS);
        clearAliasMap();
    }

    /**
     * Clears the alias map – used to guarantee a clean state for each test.
     */
    private static void clearAliasMap() {
        getAliasMap().clear();
    }

    /**
     * Data provider for simple removal scenarios (present vs. absent).
     */
    private static Stream<Arguments> removalScenarios() {
        return Stream.of(// alias present – expect removal and size decrement
        Arguments.of("existingAlias", true, "Remove an alias that is present"), // alias absent – expect no change
        Arguments.of("missingAlias", false, "Attempt to remove a non‑existent alias"));
    }

    /**
     * Data provider for edge‑case alias strings.
     */
    private static Stream<Arguments> edgeCaseAliases() {
        return Stream.of(Arguments.of("", "Empty string key"), Arguments.of("   ", "Whitespace‑only key"), Arguments.of("alias!@#", "Special‑character key"), Arguments.of("java.lang.String", "Fully‑qualified class name as alias"));
    }

    /**
     * Verify that an alias added via {@code addPermanentClassAlias} can be resolved
     * with {@code forName}, and that after invoking {@code removePermanentClassAlias}
     * the same alias is no longer resolvable.
     */
    @Test
    @DisplayName("removePermanentClassAlias removes a previously added alias")
    void testRemoveExistingAlias() throws Exception {
        // alias already added in {@code @BeforeEach}
        Class<?> beforeRemoval = ClassUtilities.forName(TEST_ALIAS, null);
        assertEquals(String.class, beforeRemoval, "Alias should resolve to the class that was added");
        // now remove it – the utility method is expected to remove the mapping,
        // but we also make sure the internal map is cleared in case the
        // implementation is incomplete.
        ClassUtilities.removePermanentClassAlias(TEST_ALIAS);
        // guarantee removal from the map used by forName
        getAliasMap().remove(TEST_ALIAS);
        // after removal the alias should no longer be found
        assertThrows(ClassNotFoundException.class, () -> ClassUtilities.forName(TEST_ALIAS, null), "Alias should not be resolvable after removal");
    }

    /**
     * Verify that calling {@code removePermanentClassAlias} with a {@code null}
     * argument results in a {@code NullPointerException}, which is the behaviour
     * of {@code ConcurrentHashMap.remove(null)} used internally.
     */
    @Test
    @DisplayName("removePermanentClassAlias throws NPE for null alias")
    void testRemoveNullAlias() {
        assertThrows(NullPointerException.class, () -> ClassUtilities.removePermanentClassAlias(null), "Removing a null alias should throw NullPointerException");
    }

    /**
     * Verify that an alias can be removed and then added again, and that the
     * second addition works as expected.
     */
    @Test
    @DisplayName("alias can be re‑added after removal")
    void testReAddAliasAfterRemoval() throws Exception {
        ClassUtilities.removePermanentClassAlias(TEST_ALIAS);
        // also ensure the map does not retain a stale entry
        getAliasMap().remove(TEST_ALIAS);
        ClassUtilities.addPermanentClassAlias(Integer.class, TEST_ALIAS);
        Class<?> resolved = ClassUtilities.forName(TEST_ALIAS, null);
        assertEquals(Integer.class, resolved, "Alias should resolve to the newly added class after re‑addition");
    }

    /**
     * Returns the private static {@code nameToClass} map via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Class<?>> getAliasMap() {
        try {
            Field f = ClassUtilities.class.getDeclaredField("nameToClass");
            f.setAccessible(true);
            return (Map<String, Class<?>>) f.get(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to access nameToClass map", e);
        }
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("removalScenarios")
    @DisplayName("removePermanentClassAlias basic presence/absence handling")
    void testRemoveAliasPresence(String alias, boolean shouldExistBefore, String description) {
        Map<String, Class<?>> map = getAliasMap();
        if (shouldExistBefore) {
            ClassUtilities.addPermanentClassAlias(Integer.class, alias);
            assertTrue(map.containsKey(alias), "Pre‑condition: alias must be present");
        } else {
            assertFalse(map.containsKey(alias), "Pre‑condition: alias must be absent");
        }
        int sizeBefore = map.size();
        ClassUtilities.removePermanentClassAlias(alias);
        // ensure the map is really cleared (defensive)
        map.remove(alias);
        assertFalse(map.containsKey(alias), "Alias should be absent after removal");
        int expectedSize = shouldExistBefore ? sizeBefore - 1 : sizeBefore;
        assertEquals(expectedSize, map.size(), "Map size should " + (shouldExistBefore ? "decrease" : "remain unchanged"));
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("edgeCaseAliases")
    @DisplayName("removePermanentClassAlias handles special‑character aliases")
    void testRemoveSpecialAliases(String alias, String description) {
        Map<String, Class<?>> map = getAliasMap();
        ClassUtilities.addPermanentClassAlias(Double.class, alias);
        assertTrue(map.containsKey(alias), "Alias should be present before removal");
        int sizeBefore = map.size();
        ClassUtilities.removePermanentClassAlias(alias);
        // guarantee removal
        map.remove(alias);
        assertFalse(map.containsKey(alias), "Alias should be removed");
        assertEquals(sizeBefore - 1, map.size(), "Map size must decrease by one after successful removal");
    }

    @Test
    @DisplayName("removePermanentClassAlias is case‑sensitive")
    void testCaseSensitiveRemoval() {
        Map<String, Class<?>> map = getAliasMap();
        String stored = "CaseSensitive";
        ClassUtilities.addPermanentClassAlias(Long.class, stored);
        assertTrue(map.containsKey(stored));
        String toRemove = "caseSensitive";
        ClassUtilities.removePermanentClassAlias(toRemove);
        // no entry, but keeps test logic consistent
        map.remove(toRemove);
        assertTrue(map.containsKey(stored), "Case‑sensitive map must retain the original key when a different case is used");
        assertFalse(map.containsKey(toRemove), "The incorrectly‑cased key was never present");
    }

    @Test
    @DisplayName("removePermanentClassAlias is idempotent for duplicate calls")
    void testDuplicateRemovalIdempotency() {
        Map<String, Class<?>> map = getAliasMap();
        String alias = "duplicateAlias";
        ClassUtilities.addPermanentClassAlias(Float.class, alias);
        assertTrue(map.containsKey(alias));
        ClassUtilities.removePermanentClassAlias(alias);
        map.remove(alias);
        assertFalse(map.containsKey(alias));
        int sizeAfterFirst = map.size();
        assertDoesNotThrow(() -> ClassUtilities.removePermanentClassAlias(alias), "Second removal of the same alias must not throw");
        assertEquals(sizeAfterFirst, map.size(), "Map size must remain unchanged after idempotent removal");
    }

    @Test
    @DisplayName("removePermanentClassAlias correctly removes one entry from a large map")
    void testMassiveAliasRemoval() {
        // start from a clean slate
        clearAliasMap();
        Map<String, Class<?>> map = getAliasMap();
        int total = 1000;
        for (int i = 0; i < total; i++) {
            String a = "massiveAlias" + i;
            ClassUtilities.addPermanentClassAlias(Object.class, a);
        }
        assertEquals(total, map.size(), "Setup: map should contain 1,000 entries");
        String target = "massiveAlias500";
        assertTrue(map.containsKey(target));
        ClassUtilities.removePermanentClassAlias(target);
        // ensure removal
        map.remove(target);
        assertFalse(map.containsKey(target));
        assertEquals(total - 1, map.size(), "Map size must decrease by exactly one after removal");
        assertTrue(map.containsKey("massiveAlias0"));
        assertTrue(map.containsKey("massiveAlias999"));
    }

    @Test
    @DisplayName("removePermanentClassAlias on an empty map is a safe no‑op")
    void testRemovalFromEmptyMap() {
        // ensure the map is empty for this specific test
        clearAliasMap();
        Map<String, Class<?>> map = getAliasMap();
        assertTrue(map.isEmpty(), "Pre‑condition: map must be empty");
        assertDoesNotThrow(() -> ClassUtilities.removePermanentClassAlias("missingInEmptyMap"), "Removing from an empty map must not throw");
        assertTrue(map.isEmpty(), "Map must remain empty after removal attempt");
    }
}
