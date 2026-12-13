package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;

class CompactMap_remove_Test {

    /**
     * A CompactMap with a very small {@code compactSize} so that we can force the
     * transition from the internal {@code Object[]} representation to a delegated
     * {@code Map} and back again.
     */
    private CompactMap<Integer, String> map;

    @BeforeEach
    void setupBeforeEach() {
        // Override compactSize() to 3 – this makes the internal switch happen quickly.
        map = new CompactMap<Integer, String>() {

            @Override
            protected int compactSize() {
                return 3;
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure each test starts with a fresh map.
        map.clear();
    }

    /**
     * Returns the current internal {@code val} field of the given CompactMap via reflection.
     *
     * @param cm the map to inspect
     * @return the value stored in the private {@code val} field
     */
    private static Object getInternalVal(CompactMap<?, ?> cm) {
        try {
            Field f = CompactMap.class.getDeclaredField("val");
            f.setAccessible(true);
            return f.get(cm);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void removeFromEmptyMapReturnsNull() {
        assertNull(map.remove(1), "Removing from an empty map should return null");
        assertTrue(map.isEmpty(), "Map should still be empty");
    }

    @Test
    void removeNonExistingKeyReturnsNull() {
        map.put(10, "ten");
        assertNull(map.remove(99), "Removing a non‑existing key must return null");
        assertEquals(1, map.size(), "Size must remain unchanged");
    }

    @Test
    void removeSingleEntry() {
        map.put(1, "one");
        assertEquals("one", map.remove(1), "Value of the sole entry must be returned");
        assertTrue(map.isEmpty(), "Map must become empty after removal");
        assertNull(map.get(1), "Removed key must no longer be present");
    }

    @Test
    void removeWhenSizeIsTwo_RemovesFirstKey() {
        map.put(1, "one");
        // size == 2 → internal Object[] of length 4
        map.put(2, "two");
        assertEquals("one", map.remove(1), "First key's value should be returned");
        assertEquals(1, map.size(), "Map size must be 1 after removal");
        assertNull(map.get(1), "First key must be gone");
        assertEquals("two", map.get(2), "Second entry must remain");
    }

    @Test
    void removeWhenSizeIsTwo_RemovesSecondKey() {
        map.put(1, "one");
        // size == 2
        map.put(2, "two");
        assertEquals("two", map.remove(2), "Second key's value should be returned");
        assertEquals(1, map.size(), "Map size must be 1 after removal");
        assertNull(map.get(2), "Second key must be gone");
        assertEquals("one", map.get(1), "First entry must remain");
    }

    @Test
    void removeWhenSizeGreaterThanTwo_ShrinksArray() {
        map.put(1, "one");
        map.put(2, "two");
        // size == 3 → still Object[]
        map.put(3, "three");
        assertEquals(3, map.size());
        // Remove middle entry
        assertEquals("two", map.remove(2), "Removed value must be correct");
        assertEquals(2, map.size(), "Size must shrink to 2");
        assertNull(map.get(2), "Removed key must be absent");
        assertEquals("one", map.get(1));
        assertEquals("three", map.get(3));
    }

    @Test
    void removeTransitionFromMapToArray() {
        // With compactSize() == 3, adding 4 entries forces the internal Map representation.
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        // size == 4 → delegated Map
        map.put(4, "four");
        assertEquals(4, map.size());
        assertTrue(map.containsKey(4));
        // Remove one entry; size becomes compactSize (3) and should switch back to Object[].
        assertEquals("four", map.remove(4), "Removed value must be returned");
        assertEquals(3, map.size(), "Size must be compactSize after removal");
        // Verify map still behaves like a normal map after the transition.
        assertTrue(map.containsKey(1));
        assertTrue(map.containsKey(2));
        assertTrue(map.containsKey(3));
        assertFalse(map.containsKey(4));
        // Adding a new entry should work without exception.
        map.put(5, "five");
        assertEquals(4, map.size());
        assertEquals("five", map.get(5));
        // Internal representation should now be an Object[] (size == compactSize)
        Object internal = getInternalVal(map);
        assertTrue(internal instanceof Object[], "After transition back, internal val must be an Object[]");
    }

    @Test
    void removeMultipleTimesAndValidateState() {
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        // now internal Map
        map.put(4, "four");
        // Remove two keys sequentially.
        assertEquals("four", map.remove(4));
        assertEquals("three", map.remove(3));
        // After two removals we are back to size 2 (Object[] representation).
        assertEquals(2, map.size());
        assertEquals("one", map.get(1));
        assertEquals("two", map.get(2));
        // Remove remaining keys.
        assertEquals("one", map.remove(1));
        assertEquals("two", map.remove(2));
        assertTrue(map.isEmpty(), "Map should be empty after removing all entries");
    }

    @Test
    void singleEntryRemoval_existingKey() {
        map.put(42, "value");
        assertEquals("value", map.remove(42), "Removing existing key should return its value");
        assertTrue(map.isEmpty(), "Map should be empty after removal");
    }

    @Test
    void singleEntryRemoval_missingKey() {
        map.put(42, "value");
        assertNull(map.remove(99), "Removing non‑existent key should return null");
        assertEquals(1, map.size(), "Size must stay unchanged");
    }

    /**
     * TwoEntryArrayRemoval – already covered by size‑2 tests, but we also test null key case.
     */
    @Test
    void twoEntryArrayRemoval_nullKey() {
        map.put(null, "nullVal");
        map.put(1, "y");
        assertEquals("nullVal", map.remove(null), "Removing null key should return its value");
        assertEquals(1, map.size());
        assertEquals("y", map.get(1));
        assertNull(map.get(null));
    }

    /**
     * MultiEntryArrayRemoval – middle removal already covered; add first and last removal tests.
     */
    @Test
    void multiEntryArrayRemoval_removeFirst() {
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        assertEquals("one", map.remove(1), "Removing first key should return its value");
        assertEquals(2, map.size());
        assertNull(map.get(1));
        assertEquals("two", map.get(2));
        assertEquals("three", map.get(3));
    }

    @Test
    void multiEntryArrayRemoval_removeLast() {
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        assertEquals("three", map.remove(3), "Removing last key should return its value");
        assertEquals(2, map.size());
        assertNull(map.get(3));
        assertEquals("one", map.get(1));
        assertEquals("two", map.get(2));
    }

    @Test
    void multiEntryArrayRemoval_missingKey() {
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        assertNull(map.remove(99), "Removing missing key should return null");
        assertEquals(3, map.size());
    }

    /**
     * MapToArrayTransitionRemoval – verify internal representation switches back to Object[].
     */
    @Test
    void mapToArrayTransitionRemoval() {
        // Use a CompactMap with compactSize = 4 to trigger transition at size 5.
        CompactMap<Integer, Integer> customMap = new CompactMap<Integer, Integer>() {

            @Override
            protected int compactSize() {
                return 4;
            }
        };
        // Populate 5 entries → internal Map.
        for (int i = 1; i <= 5; i++) {
            customMap.put(i, i * 10);
        }
        assertTrue(getInternalVal(customMap) instanceof Map, "Internal representation should be a Map before removal");
        // Remove one entry; size becomes compactSize (4) → should convert to Object[].
        assertEquals(50, customMap.remove(5));
        assertEquals(4, customMap.size());
        Object internal = getInternalVal(customMap);
        assertTrue(internal instanceof Object[], "After removal, internal val must be an Object[]");
        // Verify map functionality remains correct.
        for (int i = 1; i <= 4; i++) {
            assertEquals(i * 10, customMap.get(i));
        }
    }

    /**
     * MapNoConversionRemoval – removal that keeps the internal Map representation.
     */
    @Test
    void mapNoConversionRemoval() {
        // compactSize = 3, add 6 entries → Map.
        for (int i = 1; i <= 6; i++) {
            map.put(i, "v" + i);
        }
        assertTrue(getInternalVal(map) instanceof Map, "Internal representation should be a Map");
        // Remove one entry; size becomes 5 (> compactSize), representation stays Map.
        assertEquals("v4", map.remove(4));
        assertEquals(5, map.size());
        assertTrue(getInternalVal(map) instanceof Map, "Internal representation should remain a Map after removal");
    }

    /**
     * NullKeyRemovalSingle – single entry with null key.
     */
    @Test
    void nullKeyRemovalSingleEntry() {
        map.put(null, "nullValue");
        assertEquals("nullValue", map.remove(null), "Removing null key should return its value");
        assertTrue(map.isEmpty(), "Map should be empty after removal");
    }

    /**
     * NullKeyRemovalMap – null key inside delegated Map representation.
     */
    @Test
    void nullKeyRemovalMapRepresentation() {
        // Force Map representation.
        for (int i = 1; i <= 4; i++) {
            map.put(i, "v" + i);
        }
        // now size = 5 > compactSize (3) → Map
        map.put(null, "nullMapVal");
        assertTrue(getInternalVal(map) instanceof Map, "Should be using Map internally");
        assertEquals("nullMapVal", map.remove(null), "Removing null key from Map should return its value");
        assertEquals(4, map.size());
        assertTrue(getInternalVal(map) instanceof Map, "Representation should stay as Map");
    }

    /**
     * ClassCastExceptionMapRemoval – TreeMap rejects incompatible key type.
     */
    @Test
    void classCastExceptionWhenRemovingIncompatibleKey() {
        // Subclass CompactMap to use TreeMap as the backing store.
        CompactMap<Integer, String> treeMapCompact = new CompactMap<Integer, String>() {

            @Override
            protected Map<Integer, String> getNewMap() {
                return new TreeMap<>();
            }

            @Override
            protected int compactSize() {
                // small to force Map quickly
                return 2;
            }
        };
        // Populate with Integer keys.
        treeMapCompact.put(1, "one");
        treeMapCompact.put(2, "two");
        // now internal TreeMap
        treeMapCompact.put(3, "three");
        // Removing a String key should cause TreeMap to throw ClassCastException.
        assertThrows(ClassCastException.class, () -> treeMapCompact.remove("nonIntegerKey"), "Removing a key of incompatible type should throw ClassCastException");
    }
}
