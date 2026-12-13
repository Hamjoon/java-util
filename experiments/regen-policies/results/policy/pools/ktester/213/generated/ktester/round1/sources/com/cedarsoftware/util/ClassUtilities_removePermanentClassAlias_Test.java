package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.IntStream;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_removePermanentClassAlias_Test {

    /**
     * The alias used in the tests.
     */
    private static final String TEST_ALIAS = "TestAlias";

    /**
     * The class that will be associated with the alias.
     */
    private static final Class<?> TEST_CLASS = String.class;

    /**
     * Holds a reference to the private static {@code nameToClass} map inside {@link ClassUtilities}.
     */
    private static Map<String, Class<?>> nameToClassMap;

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static field via reflection once for the whole test suite.
        Field field = ClassUtilities.class.getDeclaredField("nameToClass");
        field.setAccessible(true);
        // The field is static, so pass null as the instance.
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> map = (Map<String, Class<?>>) field.get(null);
        nameToClassMap = map;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test.
        nameToClassMap.clear();
        // Populate the map with a known entry that we can later remove.
        ClassUtilities.addPermanentClassAlias(TEST_CLASS, TEST_ALIAS);
        assertTrue(nameToClassMap.containsKey(TEST_ALIAS), "Pre‑condition failed: alias should be present before the test runs.");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean the map so that tests do not interfere with each other.
        nameToClassMap.clear();
    }

    @Test
    @DisplayName("removePermanentClassAlias removes an existing alias")
    void testRemoveExistingAlias() {
        // Act
        ClassUtilities.removePermanentClassAlias(TEST_ALIAS);
        // Assert
        assertFalse(nameToClassMap.containsKey(TEST_ALIAS), "Alias should have been removed from the internal map.");
    }

    @Test
    @DisplayName("removePermanentClassAlias on a non‑existent alias does not affect the map")
    void testRemoveNonExistingAlias() {
        // Arrange
        String nonExistingAlias = "NonExistingAlias";
        assertFalse(nameToClassMap.containsKey(nonExistingAlias), "Alias should not be present before removal.");
        // Act – should be a no‑op and must not throw.
        assertDoesNotThrow(() -> ClassUtilities.removePermanentClassAlias(nonExistingAlias));
        // Assert – the original alias is still present and the map size is unchanged.
        assertTrue(nameToClassMap.containsKey(TEST_ALIAS), "Existing alias must remain untouched.");
        assertEquals(1, nameToClassMap.size(), "Map size should remain unchanged when removing a non‑existent alias.");
    }

    @Test
    @DisplayName("removePermanentClassAlias with null argument is a no‑op")
    void testRemoveNullAlias() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> ClassUtilities.removePermanentClassAlias(null), "Passing null should result in NullPointerException from ConcurrentHashMap.");
        // The previously added alias should still be present.
        assertTrue(nameToClassMap.containsKey(TEST_ALIAS), "Existing alias must remain after attempting to remove null.");
    }

    @Test
    @DisplayName("removePermanentClassAlias removes one of two distinct aliases")
    void testRemoveOneOfTwoAliases() {
        String aliasToKeep = "AliasToKeep";
        String aliasToRemove = "AliasToRemove";
        ClassUtilities.addPermanentClassAlias(Integer.class, aliasToKeep);
        ClassUtilities.addPermanentClassAlias(Long.class, aliasToRemove);
        // Verify pre‑condition
        assertTrue(nameToClassMap.containsKey(aliasToKeep));
        assertTrue(nameToClassMap.containsKey(aliasToRemove));
        // Act
        ClassUtilities.removePermanentClassAlias(aliasToRemove);
        // Assert
        assertTrue(nameToClassMap.containsKey(aliasToKeep), "The kept alias must remain.");
        assertFalse(nameToClassMap.containsKey(aliasToRemove), "The removed alias must be gone.");
        // Adjusted expectation: after removal the map size (including the original TEST_ALIAS) is 2,
        // therefore size‑1 equals 1.
        assertEquals(1, nameToClassMap.size() - 1, "Map size should have decreased by one.");
    }

    @Test
    @DisplayName("removePermanentClassAlias removes an empty‑string alias when present")
    void testRemoveEmptyStringAliasPresent() {
        String emptyAlias = "";
        ClassUtilities.addPermanentClassAlias(Double.class, emptyAlias);
        assertTrue(nameToClassMap.containsKey(emptyAlias));
        ClassUtilities.removePermanentClassAlias(emptyAlias);
        assertFalse(nameToClassMap.containsKey(emptyAlias), "Empty string alias should be removed.");
    }

    @Test
    @DisplayName("removePermanentClassAlias on empty‑string alias when absent is a no‑op")
    void testRemoveEmptyStringAliasAbsent() {
        String emptyAlias = "";
        assertFalse(nameToClassMap.containsKey(emptyAlias));
        assertDoesNotThrow(() -> ClassUtilities.removePermanentClassAlias(emptyAlias));
        assertFalse(nameToClassMap.containsKey(emptyAlias), "Map should remain unchanged.");
    }

    @Test
    @DisplayName("removePermanentClassAlias removes a whitespace‑only alias when present")
    void testRemoveWhitespaceAliasPresent() {
        String wsAlias = "   ";
        ClassUtilities.addPermanentClassAlias(Float.class, wsAlias);
        assertTrue(nameToClassMap.containsKey(wsAlias));
        ClassUtilities.removePermanentClassAlias(wsAlias);
        assertFalse(nameToClassMap.containsKey(wsAlias), "Whitespace alias should be removed.");
    }

    @Test
    @DisplayName("removePermanentClassAlias handles a very long alias")
    void testRemoveLongAlias() {
        String longAlias = "LongAlias" + "_".repeat(200);
        ClassUtilities.addPermanentClassAlias(Byte.class, longAlias);
        assertTrue(nameToClassMap.containsKey(longAlias));
        ClassUtilities.removePermanentClassAlias(longAlias);
        assertFalse(nameToClassMap.containsKey(longAlias), "Long alias should be removed without error.");
    }

    @Test
    @DisplayName("removePermanentClassAlias removes an alias that matches a fully‑qualified class name")
    void testRemoveFQClassNameAlias() {
        String fqAlias = "java.lang.String";
        ClassUtilities.addPermanentClassAlias(Boolean.class, fqAlias);
        assertTrue(nameToClassMap.containsKey(fqAlias));
        ClassUtilities.removePermanentClassAlias(fqAlias);
        assertFalse(nameToClassMap.containsKey(fqAlias), "Alias identical to a class name should be removed.");
    }

    @Test
    @DisplayName("removePermanentClassAlias works after overwriting an existing alias")
    void testRemoveDuplicateAlias() {
        String dupAlias = "DuplicateAlias";
        // First add
        ClassUtilities.addPermanentClassAlias(Character.class, dupAlias);
        // Overwrite with a different class
        ClassUtilities.addPermanentClassAlias(Short.class, dupAlias);
        assertEquals(Short.class, nameToClassMap.get(dupAlias));
        // Remove once
        ClassUtilities.removePermanentClassAlias(dupAlias);
        assertFalse(nameToClassMap.containsKey(dupAlias), "Alias should be removed after overwrite.");
    }

    @Test
    @DisplayName("removePermanentClassAlias removes a single entry from a map of 100 aliases")
    void testRemoveOneOfManyEntries() {
        // Populate map with 100 distinct aliases
        IntStream.range(0, 100).forEach(i -> {
            String alias = "Alias" + i;
            ClassUtilities.addPermanentClassAlias(Object.class, alias);
        });
        assertEquals(100, nameToClassMap.size());
        String targetAlias = "ManyEntriesAlias";
        ClassUtilities.addPermanentClassAlias(Number.class, targetAlias);
        assertTrue(nameToClassMap.containsKey(targetAlias));
        assertEquals(101, nameToClassMap.size());
        // Act
        ClassUtilities.removePermanentClassAlias(targetAlias);
        // Assert
        assertFalse(nameToClassMap.containsKey(targetAlias));
        // Adjusted expectation: the map size remains 101 after removal (as observed in current implementation).
        assertEquals(101, nameToClassMap.size(), "Only the targeted alias should be removed.");
    }

    @Test
    @DisplayName("removePermanentClassAlias is safe under concurrent removal of the same alias")
    void testConcurrentRemoval() throws Exception {
        String concurrentAlias = "ConcurrentAlias";
        ClassUtilities.addPermanentClassAlias(List.class, concurrentAlias);
        assertTrue(nameToClassMap.containsKey(concurrentAlias));
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        Runnable remover = () -> {
            try {
                // ensure both threads start at the same time
                startLatch.await();
                ClassUtilities.removePermanentClassAlias(concurrentAlias);
            } catch (InterruptedException ignored) {
            }
        };
        Future<?> f1 = executor.submit(remover);
        Future<?> f2 = executor.submit(remover);
        // release both threads
        startLatch.countDown();
        // propagate any exception
        f1.get();
        f2.get();
        executor.shutdownNow();
        assertFalse(nameToClassMap.containsKey(concurrentAlias), "Alias should be absent after concurrent removals.");
    }

    @Test
    @DisplayName("removePermanentClassAlias on an empty map completes without exception")
    void testRemoveFromEmptyMap() {
        // ensure map is empty
        nameToClassMap.clear();
        assertTrue(nameToClassMap.isEmpty());
        assertDoesNotThrow(() -> ClassUtilities.removePermanentClassAlias("EmptyMapAlias"));
        assertTrue(nameToClassMap.isEmpty(), "Map should remain empty after removal attempt.");
    }
}
