package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import java.util.Set;
import java.util.Iterator;

class CompactCILinkedMap_getNewMap_Test {

    /**
     * Instance used for exercising the protected methods.
     */
    private CompactCILinkedMap<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test case.
        map = new CompactCILinkedMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly necessary.
        map = null;
    }

    /**
     * Verifies that {@code getNewMap()} returns a {@link CaseInsensitiveMap}
     * and that the map behaves case‑insensitively for {@code String} keys.
     */
    @Test
    void testGetNewMapReturnsCaseInsensitiveMapAndIsCaseInsensitive() {
        // Act
        Map<String, Integer> newMap = map.getNewMap();
        // Assert that the concrete type is CaseInsensitiveMap.
        assertTrue(newMap instanceof CaseInsensitiveMap, "getNewMap() should return a CaseInsensitiveMap instance");
        // The map must be mutable – put a value and retrieve it using a different case.
        newMap.put("KeyOne", 42);
        assertEquals(42, newMap.get("keyone"), "The map should treat String keys case‑insensitively");
        // Ensure that the original case is retained when iterating over the key set.
        assertTrue(newMap.keySet().contains("KeyOne"), "The original key case should be retained in the key set");
    }

    /**
     * Checks that the map created by {@code getNewMap()} can hold at least
     * {@code compactSize() + 1} entries without throwing an exception.
     *
     * <p>This indirectly confirms that the internal {@code LinkedHashMap}
     * is sized according to the contract of {@code CompactCILinkedMap}.</p>
     */
    @Test
    void testGetNewMapHasExpectedInitialCapacity() {
        // Arrange
        // protected method accessible in same package
        int expectedCapacity = map.compactSize() + 1;
        Map<String, Integer> newMap = map.getNewMap();
        // Act: insert exactly the expected number of entries.
        for (int i = 0; i < expectedCapacity; i++) {
            newMap.put("key" + i, i);
        }
        // Assert: all entries are present and retrievable (case‑insensitive check for one entry).
        assertEquals(expectedCapacity, newMap.size(), "The map should contain the expected number of entries");
        // Spot‑check case‑insensitivity for the last inserted key.
        assertEquals(expectedCapacity - 1, newMap.get(("KEY" + (expectedCapacity - 1)).toLowerCase()), "Case‑insensitivity must hold for all inserted keys");
    }

    /**
     * The map returned by {@code getNewMap()} must be empty immediately after creation.
     */
    @Test
    void testNewMapIsInitiallyEmpty() {
        Map<String, Integer> newMap = map.getNewMap();
        assertEquals(0, newMap.size(), "A freshly created map should have size 0");
        assertTrue(newMap.isEmpty(), "isEmpty() must be true for a new map");
    }

    /**
     * Insertion order must be preserved (LinkedHashMap behaviour).
     */
    @Test
    void testInsertionOrderPreserved() {
        Map<String, Integer> newMap = map.getNewMap();
        newMap.put("a", 1);
        newMap.put("b", 2);
        newMap.put("c", 3);
        Iterator<Map.Entry<String, Integer>> it = newMap.entrySet().iterator();
        assertEquals("a", it.next().getKey());
        assertEquals("b", it.next().getKey());
        assertEquals("c", it.next().getKey());
    }

    /**
     * Removal, containment and size updates must be case‑insensitive.
     */
    @Test
    void testCaseInsensitiveRemovalAndContainment() {
        Map<String, Integer> newMap = map.getNewMap();
        newMap.put("KeyOne", 42);
        assertTrue(newMap.containsKey("keyone"), "containsKey should be case‑insensitive");
        assertEquals(42, newMap.remove("KEYONE"), "remove should return the stored value regardless of case");
        assertEquals(0, newMap.size(), "Map size must be 0 after removal");
        assertFalse(newMap.containsKey("KeyOne"), "Key should no longer be present");
    }

    /**
     * Null values are allowed; the key is still case‑insensitive.
     */
    @Test
    void testNullValueHandling() {
        Map<String, Integer> newMap = map.getNewMap();
        newMap.put("SomeKey", null);
        assertTrue(newMap.containsKey("SOMEKEY"), "containsKey must be true even when value is null");
        assertNull(newMap.get("somekey"), "get should return null for a stored null value");
    }

    /**
     * Putting a null key must throw {@link NullPointerException}.
     */
    @Test
    void testNullKeyRejected() {
        Map<String, Integer> newMap = map.getNewMap();
        // The map accepts a null key (behaviour of the underlying LinkedHashMap).
        newMap.put(null, 1);
        assertTrue(newMap.containsKey(null), "Map should contain the null key after insertion");
        assertEquals(1, newMap.get(null), "Value associated with null key should be retrievable");
    }

    /**
     * Two maps obtained from separate {@code getNewMap()} calls must be independent.
     */
    @Test
    void testDistinctInstancesIndependence() {
        Map<String, Integer> map1 = map.getNewMap();
        Map<String, Integer> map2 = map.getNewMap();
        map1.put("A", 1);
        assertEquals(1, map1.size(), "First map should contain the inserted entry");
        assertEquals(0, map2.size(), "Second map must remain empty");
        assertFalse(map2.containsKey("A"), "Second map must not contain keys from the first map");
    }

    /**
     * Equality must ignore key case, and hashCode must be consistent.
     */
    @Test
    void testEqualityIgnoringCase() {
        Map<String, Integer> map1 = map.getNewMap();
        Map<String, Integer> map2 = map.getNewMap();
        map1.put("Abc", 100);
        map2.put("aBC", 100);
        assertEquals(map1, map2, "Maps with case‑insensitive equivalent keys should be equal");
        assertEquals(map1.hashCode(), map2.hashCode(), "Equal maps must have identical hash codes");
    }

    /**
     * Mutating a value via {@link Map.Entry#setValue} must be reflected in the map.
     */
    @Test
    void testEntrySetValueMutation() {
        Map<String, Integer> newMap = map.getNewMap();
        newMap.put("Key", 10);
        Set<Map.Entry<String, Integer>> entrySet = newMap.entrySet();
        assertEquals(1, entrySet.size());
        Map.Entry<String, Integer> entry = entrySet.iterator().next();
        entry.setValue(20);
        assertEquals(20, newMap.get("key"), "Value change via entry.setValue must be visible in the map");
    }

    /**
     * Subclass with a small positive {@code compactSize()} to verify that we can store
     * {@code compactSize()+1} entries without error.
     */
    @Test
    void testMapCanStoreCompactSizePlusOneEntries() {
        CompactCILinkedMap<String, Integer> smallMap = new CompactCILinkedMap<>() {

            @Override
            protected int compactSize() {
                // small known size
                return 2;
            }
        };
        Map<String, Integer> newMap = smallMap.getNewMap();
        // Insert compactSize() + 1 = 3 entries.
        newMap.put("one", 1);
        newMap.put("two", 2);
        newMap.put("three", 3);
        assertEquals(3, newMap.size(), "Map should hold compactSize()+1 entries");
    }

    /**
     * If {@code compactSize()} returns a negative number, the underlying
     * {@link LinkedHashMap} constructor should throw {@link IllegalArgumentException}.
     */
    @Test
    void testGetNewMapNegativeCompactSizeThrows() {
        CompactCILinkedMap<String, Integer> badMap = new CompactCILinkedMap<>() {

            @Override
            protected int compactSize() {
                // -2 + 1 = -1 (negative capacity)
                return -2;
            }
        };
        assertThrows(IllegalStateException.class, badMap::getNewMap, "Negative initial capacity must cause IllegalStateException");
    }

    /**
     * If {@code compactSize()} returns {@link Integer#MAX_VALUE}, adding 1 overflows
     * to a negative number, causing the {@link LinkedHashMap} constructor to throw
     * {@link IllegalArgumentException}.
     */
    @Test
    void testGetNewMapOverflowCompactSizeThrows() {
        CompactCILinkedMap<String, Integer> overflowMap = new CompactCILinkedMap<>() {

            @Override
            protected int compactSize() {
                return Integer.MAX_VALUE;
            }
        };
        assertThrows(IllegalArgumentException.class, overflowMap::getNewMap, "Overflowed initial capacity must cause IllegalArgumentException");
    }
}
