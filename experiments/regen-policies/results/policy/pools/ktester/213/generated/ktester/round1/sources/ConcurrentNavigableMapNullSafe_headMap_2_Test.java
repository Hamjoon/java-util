package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentNavigableMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_headMap_2_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    private ConcurrentNavigableMapNullSafe<String, Integer> stringMap;

    /**
     * 1. Basic functionality – empty map, toKey smaller than smallest, etc.
     */
    @Nested
    class BasicFunctionality {

        @Test
        void headMap_onEmptyMap_returnsEmptyView() {
            ConcurrentNavigableMapNullSafe<Integer, String> empty = new ConcurrentNavigableMapNullSafe<>();
            ConcurrentNavigableMap<Integer, String> head = empty.headMap(15);
            assertTrue(head.isEmpty(), "headMap on an empty map must be empty");
        }

        @Test
        void headMap_toKeySmallerThanSmallest_returnsEmpty() {
            ConcurrentNavigableMapNullSafe<Integer, String> map = createIntegerMap(10, 20, 30);
            ConcurrentNavigableMap<Integer, String> head = map.headMap(5);
            assertTrue(head.isEmpty(), "All keys are >=5, so view should be empty");
        }

        @Test
        void headMap_toKeyEqualsSmallest_returnsEmpty() {
            ConcurrentNavigableMapNullSafe<Integer, String> map = createIntegerMap(10, 20, 30);
            ConcurrentNavigableMap<Integer, String> head = map.headMap(10);
            assertTrue(head.isEmpty(), "Exclusive upper bound equal to smallest key yields empty view");
        }

        @Test
        void headMap_toKeyBetweenExistingKeys_returnsCorrectSubset() {
            ConcurrentNavigableMapNullSafe<Integer, String> map = createIntegerMap(10, 20, 30);
            ConcurrentNavigableMap<Integer, String> head = map.headMap(25);
            assertEquals(2, head.size());
            assertEquals("VA", head.get(10));
            assertEquals("VB", head.get(20));
            assertFalse(head.containsKey(30));
        }

        @Test
        void headMap_toKeyGreaterThanGreatest_returnsAllEntries() {
            ConcurrentNavigableMapNullSafe<Integer, String> map = createIntegerMap(10, 20, 30);
            ConcurrentNavigableMap<Integer, String> head = map.headMap(40);
            assertEquals(3, head.size());
            assertTrue(head.containsKey(10));
            assertTrue(head.containsKey(20));
            assertTrue(head.containsKey(30));
        }
    }

    /**
     * 2. Exclusive boundary behavior – already covered partially, but add explicit tests.
     */
    @Nested
    class ExclusiveBoundary {

        @Test
        void headMap_exclusiveUpperBound_20() {
            ConcurrentNavigableMapNullSafe<Integer, String> map = createIntegerMap(10, 20, 30);
            ConcurrentNavigableMap<Integer, String> head = map.headMap(20);
            assertEquals(1, head.size());
            assertTrue(head.containsKey(10));
            assertFalse(head.containsKey(20));
        }

        @Test
        void headMap_exclusiveUpperBound_30() {
            ConcurrentNavigableMapNullSafe<Integer, String> map = createIntegerMap(10, 20, 30);
            ConcurrentNavigableMap<Integer, String> head = map.headMap(30);
            assertEquals(2, head.size());
            assertTrue(head.containsKey(10));
            assertTrue(head.containsKey(20));
            assertFalse(head.containsKey(30));
        }
    }

    /**
     * 3. Live‑view semantics – insertions, removals, and removal via the view itself.
     */
    @Nested
    class LiveViewSemantics {

        @Test
        void headMap_reflectsLaterInsertions() {
            ConcurrentNavigableMapNullSafe<Integer, String> map = createIntegerMap(10, 20);
            ConcurrentNavigableMap<Integer, String> head = map.headMap(30);
            // Insert a new key that is still <30 via the original map
            map.put(25, "D");
            assertTrue(head.containsKey(25), "View must see newly added entry 25");
            assertEquals("D", head.get(25));
        }

        @Test
        void headMap_reflectsRemovalsFromOriginalMap() {
            ConcurrentNavigableMapNullSafe<Integer, String> map = createIntegerMap(10, 20, 30);
            ConcurrentNavigableMap<Integer, String> head = map.headMap(30);
            // Remove a key that is inside the view's range
            map.remove(20);
            assertFalse(head.containsKey(20), "Removed key must disappear from the view");
            assertEquals(1, head.size());
        }

        @Test
        void headMap_allowsRemovalThroughView() {
            ConcurrentNavigableMapNullSafe<Integer, String> map = createIntegerMap(10, 20, 30);
            ConcurrentNavigableMap<Integer, String> head = map.headMap(30);
            // Remove via the view
            String removed = head.remove(10);
            assertEquals("V10", removed);
            assertFalse(map.containsKey(10), "Original map must no longer contain the removed key");
        }

        @Test
        void headMap_allowsInsertionThroughViewWhenInRange() {
            ConcurrentNavigableMapNullSafe<Integer, String> map = createIntegerMap(10, 20);
            ConcurrentNavigableMap<Integer, String> head = map.headMap(30);
            // 25 < 30, so allowed
            head.put(25, "D");
            assertEquals("D", map.get(25));
            assertTrue(head.containsKey(25));
        }

        @Test
        void headMap_insertionOfKeyEqualToUpperBound_throwsIllegalArgumentException() {
            ConcurrentNavigableMapNullSafe<Integer, String> map = createIntegerMap(10, 20, 30);
            // exclusive upper bound
            ConcurrentNavigableMap<Integer, String> head = map.headMap(30);
            assertThrows(IllegalArgumentException.class, () -> head.put(30, "X"), "Putting a key equal to the exclusive upper bound must fail");
        }
    }

    /**
     * 4. Comparator ordering – reverse order scenario.
     */
    @Nested
    class ComparatorOrdering {

        /**
         * The class provides a constructor that accepts a {@link Comparator}.
         * If such a constructor does not exist, reflection could be used,
         * but for the purpose of this test we assume the public API.
         */
        @Test
        void headMap_withReverseComparator() {
            // Reverse order: larger keys are considered "smaller"
            ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>(Comparator.reverseOrder());
            map.put(10, "A");
            map.put(20, "B");
            map.put(30, "C");
            // In reverse order, keys greater than 25 are "less" than 25,
            // therefore headMap(25) should contain only 30.
            ConcurrentNavigableMap<Integer, String> head = map.headMap(25);
            assertEquals(1, head.size());
            assertTrue(head.containsKey(30));
            assertEquals("C", head.get(30));
            assertFalse(head.containsKey(10));
            assertFalse(head.containsKey(20));
        }
    }

    /**
     * 5. Type safety – incompatible key type.
     */
    @Nested
    class IncompatibleKeyType {

        @Test
        void headMap_withWrongKeyType_throwsClassCastException() {
            ConcurrentNavigableMapNullSafe<Integer, String> map = createIntegerMap(10, 20, 30);
            @SuppressWarnings("unchecked")
            ConcurrentNavigableMapNullSafe rawMap = (ConcurrentNavigableMapNullSafe) map;
            assertThrows(ClassCastException.class, () -> rawMap.headMap("stringKey"));
        }
    }

    /**
     * 6. Null upper bound – already verified in existing test; keep as a sanity check.
     */
    @Nested
    class NullUpperBound {

        @Test
        void headMap_nullUpperBound_returnsAllNonNullKeys() {
            // The map already contains a null key; it should be excluded from the view.
            ConcurrentNavigableMap<String, Integer> head = stringMap.headMap(null);
            assertEquals(3, head.size());
            assertTrue(head.containsKey("a"));
            assertTrue(head.containsKey("b"));
            assertTrue(head.containsKey("c"));
            assertFalse(head.containsKey(null));
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test – default (natural) ordering
        stringMap = new ConcurrentNavigableMapNullSafe<>();
        stringMap.put("a", 1);
        stringMap.put("b", 2);
        stringMap.put("c", 3);
        // null key is considered last
        stringMap.put(null, 100);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to help GC; not strictly necessary
        if (map != null) {
            map.clear();
        }
    }

    /**
     * Helper to create a map with Integer keys and String values.
     */
    private ConcurrentNavigableMapNullSafe<Integer, String> createIntegerMap(Integer... keys) {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        for (Integer k : keys) {
            map.put(k, "V" + k);
        }
        return map;
    }

    private static Stream<Arguments> basicNumericScenarios() {
        return Stream.of(// toKey = 5  -> empty view
        Arguments.of(5, Collections.emptyMap()), // toKey = 10 -> empty view (exclusive)
        Arguments.of(10, Collections.emptyMap()), // toKey = 25 -> {10=A,20=B}
        Arguments.of(25, Map.of(10, "A", 20, "B")), // toKey = 40 -> {10=A,20=B,30=C}
        Arguments.of(40, Map.of(10, "A", 20, "B", 30, "C")));
    }

    @Test
    void headMap_exclusiveUpperBound_existingKey() {
        // toKey = "b" (exclusive) -> should contain only "a"
        ConcurrentNavigableMap<String, Integer> head = stringMap.headMap("b");
        assertNotNull(head, "headMap should not be null");
        assertEquals(1, head.size(), "Only one entry should be present");
        assertTrue(head.containsKey("a"));
        assertFalse(head.containsKey("b"));
        assertFalse(head.containsKey("c"));
        assertFalse(head.containsKey(null));
        assertEquals(1, head.get("a"));
    }

    @Test
    void headMap_exclusiveUpperBound_nonExistingKey() {
        // toKey = "d" (exclusive) -> should contain "a","b","c"
        ConcurrentNavigableMap<String, Integer> head = stringMap.headMap("d");
        assertEquals(3, head.size());
        assertTrue(head.containsKey("a"));
        assertTrue(head.containsKey("b"));
        assertTrue(head.containsKey("c"));
        assertFalse(head.containsKey(null));
    }

    @Test
    void headMap_withNullUpperBound() {
        // toKey = null (exclusive). Null is considered last, so all non‑null keys are < null.
        ConcurrentNavigableMap<String, Integer> head = stringMap.headMap(null);
        assertEquals(3, head.size(), "All non‑null keys should be present");
        assertTrue(head.containsKey("a"));
        assertTrue(head.containsKey("b"));
        assertTrue(head.containsKey("c"));
        assertFalse(head.containsKey(null));
    }

    @Test
    void headMap_isLiveView() {
        // Verify that modifications to the returned view affect the original map
        // contains "a","b"
        ConcurrentNavigableMap<String, Integer> head = stringMap.headMap("c");
        // update existing key
        head.put("b", 20);
        // remove a key
        head.remove("a");
        // Changes should be reflected in the original map
        assertEquals(20, stringMap.get("b"));
        assertNull(stringMap.get("a"));
        // b, c, null remain (3 entries)
        assertEquals(3, stringMap.size());
    }

    @Test
    void headMap_returnType() {
        ConcurrentNavigableMap<String, Integer> head = stringMap.headMap("c");
        // The implementation returns a view that also implements ConcurrentNavigableMap
        assertTrue(head instanceof ConcurrentNavigableMap, "Returned map should implement ConcurrentNavigableMap");
        // The concrete class is the same as the original (a view wrapper)
        assertEquals(ConcurrentNavigableMapNullSafe.class, head.getClass(), "Returned view should be of type ConcurrentNavigableMapNullSafe");
    }

    @ParameterizedTest(name = "headMap({0}) should contain {1}")
    @MethodSource("basicNumericScenarios")
    void headMap_numericScenarios(int toKey, Map<Integer, String> expected) {
        ConcurrentNavigableMapNullSafe<Integer, String> map = createIntegerMap(10, 20, 30);
        // Populate with the expected values (A,B,C) instead of generic Vx
        map.put(10, "A");
        map.put(20, "B");
        map.put(30, "C");
        ConcurrentNavigableMap<Integer, String> head = map.headMap(toKey);
        assertEquals(expected.size(), head.size(), "Size mismatch for headMap(" + toKey + ")");
        expected.forEach((k, v) -> {
            assertTrue(head.containsKey(k), "Expected key " + k + " missing");
            assertEquals(v, head.get(k), "Value mismatch for key " + k);
        });
    }
}
