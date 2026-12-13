package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.NavigableMap;
import java.util.concurrent.ConcurrentNavigableMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.ConcurrentModificationException;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_headMap_2_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to avoid cross‑test contamination
        map.clear();
    }

    @Test
    void headMap_exclusiveExistingKey() {
        // given
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // null is considered last
        map.put(null, 99);
        // when
        ConcurrentNavigableMap<String, Integer> head = map.headMap("b");
        // then
        assertEquals(1, head.size(), "headMap should contain only one entry");
        assertTrue(head.containsKey("a"));
        assertFalse(head.containsKey("b"));
        assertFalse(head.containsKey("c"));
        assertFalse(head.containsKey(null));
        assertEquals(1, head.get("a"));
    }

    @Test
    void headMap_exclusiveNonExistingKey() {
        // given
        map.put("a", 10);
        map.put("c", 30);
        map.put(null, 99);
        // when
        ConcurrentNavigableMap<String, Integer> head = map.headMap("b");
        // then
        // "b" lies between "a" and "c", so only "a" should be present
        assertEquals(1, head.size());
        assertTrue(head.containsKey("a"));
        assertFalse(head.containsKey("c"));
        assertFalse(head.containsKey(null));
        assertEquals(10, head.get("a"));
    }

    @Test
    void headMap_withNullKeyAsBoundary() {
        // given
        map.put("a", 1);
        map.put("b", 2);
        // null is considered the greatest key
        map.put(null, 100);
        // when
        ConcurrentNavigableMap<String, Integer> head = map.headMap(null);
        // then
        // All non‑null keys are less than null, so they should appear in the view
        assertEquals(2, head.size());
        assertTrue(head.containsKey("a"));
        assertTrue(head.containsKey("b"));
        assertFalse(head.containsKey(null));
        assertEquals(1, head.get("a"));
        assertEquals(2, head.get("b"));
    }

    @Test
    void headMap_isLiveView() {
        // given
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // when
        ConcurrentNavigableMap<String, Integer> head = map.headMap("c");
        // "x" is greater than "c" – should be rejected by the view
        head.put("x", 99);
        // then
        // Because the view is exclusive, inserting a key that is not < "c" must throw IllegalArgumentException
        // (the underlying ConcurrentSkipListMap throws IllegalArgumentException for out‑of‑range keys)
        assertThrows(IllegalArgumentException.class, () -> head.put("x", 99));
        // Insert a valid key into the view
        head.put("b", 20);
        assertEquals(20, map.get("b"), "Changes in the headMap view must reflect in the original map");
    }

    @Test
    void headMap_returnsConcurrentNavigableMapImplementation() {
        // given
        map.put("a", 1);
        map.put("b", 2);
        // when
        NavigableMap<String, Integer> head = map.headMap("b");
        // then
        assertTrue(head instanceof ConcurrentNavigableMap, "headMap should return a ConcurrentNavigableMap");
        assertTrue(head instanceof ConcurrentNavigableMapNullSafe, "Implementation should be ConcurrentNavigableMapNullSafe");
    }

    /**
     * Basic functionality – verifies that headMap(toKey) returns the correct
     * exclusive view for several boundary values.
     */
    @ParameterizedTest(name = "headMap(toKey=\"{0}\") should contain keys: {2}")
    @CsvSource({ // toKey, expectedKeys (comma‑separated), description
    "'c', 'a;b', 'keys less than \"c\"'", "'a', '', 'no keys less than the smallest key'", "'z', 'a;b;c;d', 'toKey greater than greatest key returns whole map'" })
    void headMap_basicFunctionality(String toKey, String expectedKeysCsv, String _desc) {
        // Populate a deterministic map
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        map.put("d", 4);
        // null is last and must not appear in any exclusive view
        map.put(null, 99);
        ConcurrentNavigableMap<String, Integer> head = map.headMap(toKey);
        // Convert expected CSV to a set for easy verification
        String[] expectedKeys = expectedKeysCsv.isEmpty() ? new String[0] : expectedKeysCsv.split(";");
        assertEquals(expectedKeys.length, head.size(), "Unexpected size for headMap(\"" + toKey + "\")");
        for (String key : expectedKeys) {
            assertTrue(head.containsKey(key), "Expected key \"" + key + "\" to be present in headMap(\"" + toKey + "\")");
        }
        // Ensure null key never appears in an exclusive view
        assertFalse(head.containsKey(null));
    }

    /**
     * Edge‑case tests where the supplied toKey is either equal to the greatest key
     * or lexicographically smaller than any existing key.
     */
    @ParameterizedTest(name = "headMap edge case toKey=\"{0}\"")
    @CsvSource({ "'d', 'a;b;c', 'toKey equals greatest key – greatest excluded'", "'0', '', 'toKey smaller than smallest key – empty view'" })
    void headMap_edgeCases(String toKey, String expectedKeysCsv, String _desc) {
        map.put("a", 10);
        map.put("b", 20);
        map.put("c", 30);
        map.put("d", 40);
        map.put(null, 99);
        ConcurrentNavigableMap<String, Integer> head = map.headMap(toKey);
        String[] expectedKeys = expectedKeysCsv.isEmpty() ? new String[0] : expectedKeysCsv.split(";");
        assertEquals(expectedKeys.length, head.size(), "Unexpected size for headMap(\"" + toKey + "\")");
        for (String key : expectedKeys) {
            assertTrue(head.containsKey(key));
        }
        assertFalse(head.containsKey(null));
    }

    /**
     * Verify that calling headMap on an empty map always yields an empty view,
     * regardless of the supplied toKey.
     */
    @Test
    void headMap_onEmptyMap_returnsEmptyView() {
        // map is empty by default
        ConcurrentNavigableMap<String, Integer> head = map.headMap("any");
        assertTrue(head.isEmpty(), "headMap on an empty map must be empty");
    }

    /**
     * Passing a key of an incompatible type should result in a ClassCastException.
     */
    @Test
    void headMap_typeMismatch_throwsClassCastException() {
        map.put("a", 1);
        map.put("b", 2);
        // The map expects String keys; supplying an Integer must fail
        assertThrows(ClassCastException.class, () -> {
            // The cast is forced to compile; at runtime the map will reject it
            @SuppressWarnings("unchecked")
            ConcurrentNavigableMap<String, Integer> view = (ConcurrentNavigableMap<String, Integer>) (Object) map.headMap((String) (Object) 1);
        });
    }

    /**
     * The view returned by headMap must be live: changes to the original map are
     * reflected in the view and vice‑versa.
     */
    @Test
    void headMap_viewMutability_reflectsChangesBothWays() {
        // Setup initial entries
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // Create a view up to "c"
        ConcurrentNavigableMap<String, Integer> head = map.headMap("c");
        // Add a new entry that belongs to the view directly on the original map
        map.put("b2", 22);
        assertTrue(head.containsKey("b2"), "New entry added to original map must appear in headMap view");
        // Remove an entry via the view and ensure original map reflects removal
        head.remove("b");
        assertNull(map.get("b"), "Removal via view must affect the backing map");
    }

    /**
     * Creating a subMap with a lower bound and then calling headMap with a key
     * that lies below that bound should violate the range contract and throw
     * IllegalArgumentException.
     */
    @Test
    void headMap_illegalArgument_rangeViolation() {
        // Populate map
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        map.put("d", 4);
        map.put("e", 5);
        // Create a subMap that starts at "b" (inclusive) and ends at "z" (exclusive)
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("b", true, "z", false);
        // Now ask the sub‑map for a headMap with an upper bound that is before its lower bound
        assertThrows(IllegalArgumentException.class, () -> sub.headMap("a"));
    }

    /**
     * Verify that passing a null toKey to headMap does **not** throw an exception
     * (null keys are allowed and are considered the greatest key). The returned
     * view must contain all non‑null entries and exclude the null entry itself.
     */
    @Test
    void headMap_nullKeyBoundary_behaviour() {
        map.put("a", 10);
        map.put("b", 20);
        // null is greatest
        map.put(null, 999);
        // Should not throw; we expect a view of the non‑null keys
        ConcurrentNavigableMap<String, Integer> head = map.headMap(null);
        assertEquals(2, head.size());
        assertTrue(head.containsKey("a"));
        assertTrue(head.containsKey("b"));
        assertFalse(head.containsKey(null));
    }
}