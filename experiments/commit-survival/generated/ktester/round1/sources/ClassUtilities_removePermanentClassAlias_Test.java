package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_removePermanentClassAlias_Test {

    /**
     * Keeps track of aliases that were added during a test so they can be cleaned up afterwards.
     */
    private final List<String> addedAliases = new ArrayList<>();

    @BeforeEach
    void setupBeforeEach() {
        addedAliases.clear();
        // Ensure map is empty before each test to avoid cross‑test contamination.
        getNameToClassMap().clear();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up any aliases added via the public API.
        for (String alias : addedAliases) {
            ClassUtilities.removePermanentClassAlias(alias);
        }
        addedAliases.clear();
        // Also clear any entries that might have been inserted via reflection.
        getNameToClassMap().clear();
    }

    @Test
    void testRemoveExistingAlias() {
        // Arrange
        String alias = "tempAlias";
        ClassUtilities.addPermanentClassAlias(String.class, alias);
        // remember to clean up if the test fails before removal
        addedAliases.add(alias);
        // Verify that the alias works before removal
        Class<?> beforeRemoval = ClassUtilities.forName(alias, ClassUtilities.class.getClassLoader());
        assertNotNull(beforeRemoval, "Alias should resolve to a class before removal");
        assertEquals(String.class, beforeRemoval, "Alias should resolve to the class that was added");
        // Act
        ClassUtilities.removePermanentClassAlias(alias);
        // No need to keep alias in cleanup list any more
        addedAliases.remove(alias);
        // Assert
        Class<?> afterRemoval = ClassUtilities.forName(alias, ClassUtilities.class.getClassLoader());
        assertNull(afterRemoval, "Alias should no longer resolve after removal");
    }

    @Test
    void testRemoveNonExistingAliasDoesNotAffectOtherAliases() {
        // Arrange
        String aliasA = "aliasA";
        String aliasB = "aliasB";
        String aliasNonExisting = "doesNotExist";
        ClassUtilities.addPermanentClassAlias(Integer.class, aliasA);
        ClassUtilities.addPermanentClassAlias(Double.class, aliasB);
        addedAliases.add(aliasA);
        addedAliases.add(aliasB);
        // Verify both aliases resolve correctly before removal attempt
        assertEquals(Integer.class, ClassUtilities.forName(aliasA, ClassUtilities.class.getClassLoader()), "aliasA should resolve to Integer before removal");
        assertEquals(Double.class, ClassUtilities.forName(aliasB, ClassUtilities.class.getClassLoader()), "aliasB should resolve to Double before removal");
        // Act: attempt to remove a non‑existent alias
        ClassUtilities.removePermanentClassAlias(aliasNonExisting);
        // Assert: existing aliases are still intact
        assertEquals(Integer.class, ClassUtilities.forName(aliasA, ClassUtilities.class.getClassLoader()), "aliasA should still resolve after attempting to remove a non‑existent alias");
        assertEquals(Double.class, ClassUtilities.forName(aliasB, ClassUtilities.class.getClassLoader()), "aliasB should still resolve after attempting to remove a non‑existent alias");
    }

    @Test
    void testRemoveAliasIsIdempotent() {
        // Arrange
        String alias = "idempotentAlias";
        ClassUtilities.addPermanentClassAlias(Long.class, alias);
        addedAliases.add(alias);
        // Verify alias works initially
        assertEquals(Long.class, ClassUtilities.forName(alias, ClassUtilities.class.getClassLoader()), "Alias should resolve before any removal");
        // Act: first removal
        ClassUtilities.removePermanentClassAlias(alias);
        // it is now removed, no longer need cleanup
        addedAliases.remove(alias);
        // Verify it is gone
        assertNull(ClassUtilities.forName(alias, ClassUtilities.class.getClassLoader()), "Alias should be null after first removal");
        // Act: second removal (idempotent)
        assertDoesNotThrow(() -> ClassUtilities.removePermanentClassAlias(alias), "Removing an already‑removed alias should not throw");
        // Verify still null
        assertNull(ClassUtilities.forName(alias, ClassUtilities.class.getClassLoader()), "Alias should remain null after second removal");
    }

    /**
     * Helper to obtain the private static {@code nameToClass} map via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Class<?>> getNameToClassMap() {
        try {
            Field f = ClassUtilities.class.getDeclaredField("nameToClass");
            f.setAccessible(true);
            return (Map<String, Class<?>>) f.get(null);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access ClassUtilities.nameToClass", e);
        }
    }

    @Test
    void testRemoveNullAliasWhenNullKeyExists() {
        // Arrange: put a null key entry directly via reflection
        Map<String, Class<?>> map = getNameToClassMap();
        map.put(null, String.class);
        assertTrue(map.containsKey(null), "Map should contain a null key before removal");
        // Act: remove using null alias
        assertDoesNotThrow(() -> ClassUtilities.removePermanentClassAlias(null), "Calling removePermanentClassAlias(null) must not throw");
        // Assert: null key is gone and map is empty
        assertFalse(map.containsKey(null), "Null key should be removed");
        assertTrue(map.isEmpty(), "Map should be empty after removing the only entry");
    }

    @Test
    void testRemoveNullAliasWhenNoNullKeyExists() {
        // Arrange: map is empty (handled by @BeforeEach)
        // Act & Assert: should be a no‑op and not throw
        assertDoesNotThrow(() -> ClassUtilities.removePermanentClassAlias(null), "Removing a non‑existent null key must not throw");
        assertTrue(getNameToClassMap().isEmpty(), "Map should remain empty");
    }

    @Test
    void testRemoveSharedAliasMultipleEntries() {
        // Arrange
        String aliasA = "SharedAliasA";
        String aliasB = "SharedAliasB";
        ClassUtilities.addPermanentClassAlias(Integer.class, aliasA);
        ClassUtilities.addPermanentClassAlias(Double.class, aliasB);
        addedAliases.add(aliasA);
        addedAliases.add(aliasB);
        // Verify both are present
        assertEquals(Integer.class, ClassUtilities.forName(aliasA, ClassUtilities.class.getClassLoader()));
        assertEquals(Double.class, ClassUtilities.forName(aliasB, ClassUtilities.class.getClassLoader()));
        // Act: remove only aliasA
        ClassUtilities.removePermanentClassAlias(aliasA);
        addedAliases.remove(aliasA);
        // Assert: aliasA gone, aliasB still resolves
        assertNull(ClassUtilities.forName(aliasA, ClassUtilities.class.getClassLoader()), "AliasA should be removed");
        assertEquals(Double.class, ClassUtilities.forName(aliasB, ClassUtilities.class.getClassLoader()), "AliasB must remain unaffected");
    }

    @Test
    void testRemoveFromEmptyMap() {
        // Arrange: map cleared by @BeforeEach, ensure empty
        assertTrue(getNameToClassMap().isEmpty(), "Map should be empty before test");
        // Act & Assert: removal is a no‑op, no exception
        assertDoesNotThrow(() -> ClassUtilities.removePermanentClassAlias("AnyAlias"));
        assertTrue(getNameToClassMap().isEmpty(), "Map should stay empty after removal attempt");
    }

    @Test
    void testRemoveAfterReAddingSameAlias() {
        // Arrange: first add
        String alias = "ReAddAlias";
        ClassUtilities.addPermanentClassAlias(String.class, alias);
        addedAliases.add(alias);
        assertEquals(String.class, ClassUtilities.forName(alias, ClassUtilities.class.getClassLoader()), "First alias should resolve to String");
        // Act: remove
        ClassUtilities.removePermanentClassAlias(alias);
        addedAliases.remove(alias);
        assertNull(ClassUtilities.forName(alias, ClassUtilities.class.getClassLoader()), "Alias should be null after removal");
        // Act: add again with a different class
        ClassUtilities.addPermanentClassAlias(Integer.class, alias);
        addedAliases.add(alias);
        // Assert: resolves to the new class
        assertEquals(Integer.class, ClassUtilities.forName(alias, ClassUtilities.class.getClassLoader()), "Re‑added alias should resolve to the new class (Integer)");
    }

    @Test
    void testRemoveAliasWithNullValue() {
        // Arrange: directly insert a null value for the alias
        String alias = "NullValueAlias";
        Map<String, Class<?>> map = getNameToClassMap();
        map.put(alias, null);
        assertTrue(map.containsKey(alias), "Map should contain the alias before removal");
        assertNull(map.get(alias), "Associated value should be null");
        // Act: remove via public method
        assertDoesNotThrow(() -> ClassUtilities.removePermanentClassAlias(alias));
        // Assert: key is gone
        assertFalse(map.containsKey(alias), "Alias should be removed even though its value was null");
    }

    @Test
    void testRemoveEmptyStringAlias() {
        // Arrange
        String alias = "";
        ClassUtilities.addPermanentClassAlias(Boolean.class, alias);
        addedAliases.add(alias);
        assertEquals(Boolean.class, ClassUtilities.forName(alias, ClassUtilities.class.getClassLoader()), "Empty string alias should resolve before removal");
        // Act
        ClassUtilities.removePermanentClassAlias(alias);
        addedAliases.remove(alias);
        // Assert
        assertNull(ClassUtilities.forName(alias, ClassUtilities.class.getClassLoader()), "Empty string alias should be removed");
    }

    @Test
    void testRemoveWhitespaceOnlyAlias() {
        // Arrange
        String alias = "   ";
        ClassUtilities.addPermanentClassAlias(Character.class, alias);
        addedAliases.add(alias);
        assertEquals(Character.class, ClassUtilities.forName(alias, ClassUtilities.class.getClassLoader()), "Whitespace alias should resolve before removal");
        // Act
        ClassUtilities.removePermanentClassAlias(alias);
        addedAliases.remove(alias);
        // Assert
        assertNull(ClassUtilities.forName(alias, ClassUtilities.class.getClassLoader()), "Whitespace‑only alias should be removed");
    }

    @Test
    void testConcurrentRemovalSimulation() {
        // Arrange
        String alias = "ConcurrentAlias";
        ClassUtilities.addPermanentClassAlias(Float.class, alias);
        addedAliases.add(alias);
        assertEquals(Float.class, ClassUtilities.forName(alias, ClassUtilities.class.getClassLoader()), "Alias should resolve before any removal");
        // Act: first removal (simulating thread 1)
        ClassUtilities.removePermanentClassAlias(alias);
        addedAliases.remove(alias);
        // Act: second removal (simulating thread 2) – should be a no‑op
        assertDoesNotThrow(() -> ClassUtilities.removePermanentClassAlias(alias), "Second concurrent removal must not throw");
        // Assert: alias stays absent
        assertNull(ClassUtilities.forName(alias, ClassUtilities.class.getClassLoader()), "Alias should remain absent after concurrent removals");
    }
}
