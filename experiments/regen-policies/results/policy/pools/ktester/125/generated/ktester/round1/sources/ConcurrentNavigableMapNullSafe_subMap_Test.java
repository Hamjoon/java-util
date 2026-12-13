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

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_subMap_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    private ConcurrentNavigableMapNullSafe<String, Integer> stringMap;

    /* --------------------------------------------------------------------- *
     *  Test data holder                                                    *
     * --------------------------------------------------------------------- */
    private static final class SubMapCase<K, V> {

        final String description;

        final K fromKey;

        final boolean fromInclusive;

        final K toKey;

        final boolean toInclusive;

        final List<K> expectedKeys;

        final Map<K, V> expectedEntries;

        final Class<? extends Throwable> expectedException;

        SubMapCase(String description, K fromKey, boolean fromInclusive, K toKey, boolean toInclusive, List<K> expectedKeys, Map<K, V> expectedEntries, Class<? extends Throwable> expectedException) {
            this.description = description;
            this.fromKey = fromKey;
            this.fromInclusive = fromInclusive;
            this.toKey = toKey;
            this.toInclusive = toInclusive;
            this.expectedKeys = expectedKeys;
            this.expectedEntries = expectedEntries;
            this.expectedException = expectedException;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Map used by the majority of tests (String keys)
        stringMap = new ConcurrentNavigableMapNullSafe<>();
        stringMap.put("a", 1);
        stringMap.put("b", 2);
        stringMap.put("c", 3);
        stringMap.put("d", 4);
        // null is considered the greatest key
        stringMap.put(null, 99);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to avoid cross‑test contamination
        stringMap.clear();
    }

    /**
     * Helper to build a map with Integer keys 1‑5 and an optional null key.
     */
    private static ConcurrentNavigableMapNullSafe<Integer, String> createIntegerMap(boolean includeNull) {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        map.put(4, "four");
        map.put(5, "five");
        if (includeNull) {
            map.put(null, "null");
        }
        return map;
    }

    private static Stream<SubMapCase<Integer, String>> basicFunctionalityProvider() {
        return Stream.of(new SubMapCase<>("Standard inclusive range; includes both boundary keys", 1, true, 5, true, List.of(1, 2, 3, 4, 5), Map.of(1, "one", 2, "two", 3, "three", 4, "four", 5, "five"), null), new SubMapCase<>("Exclusive lower and upper bounds; excludes both boundaries", 1, false, 5, false, List.of(2, 3, 4), Map.of(2, "two", 3, "three", 4, "four"), null), new SubMapCase<>("FromKey equals ToKey and both inclusive; single entry", 3, true, 3, true, List.of(3), Map.of(3, "three"), null), new SubMapCase<>("FromKey equals ToKey but both exclusive; empty map", 3, false, 3, false, List.of(), Map.of(), null));
    }

    private static Stream<SubMapCase<Integer, String>> nullKeyHandlingProvider() {
        return Stream.of(new SubMapCase<>("Both bounds inclusive, lower bound null; includes null key", null, true, 2, true, List.of(null, 1, 2), Map.of(null, "null", 1, "one", 2, "two"), null), new SubMapCase<>("Upper bound null exclusive; null key excluded", 2, true, null, false, List.of(2, 3, 4, 5), Map.of(2, "two", 3, "three", 4, "four", 5, "five"), null), new SubMapCase<>("Both bounds null inclusive; whole map view", null, true, null, true, List.of(null, 1, 2, 3, 4, 5), Map.of(null, "null", 1, "one", 2, "two", 3, "three", 4, "four", 5, "five"), null));
    }

    private static Stream<SubMapCase<Integer, String>> nonExistingBoundsProvider() {
        return Stream.of(new SubMapCase<>("Bounds outside existing range; view clipped to actual contents", 0, false, 10, false, List.of(1, 2, 3, 4, 5), Map.of(1, "one", 2, "two", 3, "three", 4, "four", 5, "five"), null), new SubMapCase<>("Mixed inclusivity with existing keys", 2, false, 4, true, List.of(3, 4), Map.of(3, "three", 4, "four"), null));
    }

    private static Stream<SubMapCase<Integer, String>> reverseComparatorProvider() {
        return Stream.of(new SubMapCase<>("Reverse order, exclusive lower, inclusive upper", 5, false, 2, true, List.of(4, 3, 2), Map.of(4, "four", 3, "three", 2, "two"), null), new SubMapCase<>("Reverse order with null lower bound inclusive, upper exclusive", null, true, 3, false, // In reverse order null is the *first* key, then 5,4
        List.of(null, 5, 4), Map.of(null, "null", 5, "five", 4, "four"), null));
    }

    @Test
    void subMap_InclusiveExclusive_BasicRange() {
        // fromKey = "b" (inclusive), toKey = "d" (exclusive)
        ConcurrentNavigableMap<String, Integer> sub = stringMap.subMap("b", true, "d", false);
        // Expected keys: "b" and "c"
        assertEquals(2, sub.size(), "Sub‑map should contain exactly two entries");
        assertTrue(sub.containsKey("b"));
        assertTrue(sub.containsKey("c"));
        assertFalse(sub.containsKey("a"));
        assertFalse(sub.containsKey("d"));
        assertFalse(sub.containsKey(null));
        // Verify values are correctly projected
        assertEquals(2, sub.get("b"));
        assertEquals(3, sub.get("c"));
    }

    @Test
    void subMap_WithNullKey_InclusiveBothEnds() {
        // Ensure the null key is present in the original map
        assertTrue(stringMap.containsKey(null));
        // Sub‑map that starts and ends with the null key (both inclusive)
        ConcurrentNavigableMap<String, Integer> sub = stringMap.subMap(null, true, null, true);
        // The sub‑map should contain only the null key
        assertEquals(1, sub.size(), "Sub‑map should contain exactly the null key");
        assertTrue(sub.containsKey(null));
        assertEquals(99, sub.get(null));
    }

    @Test
    void subMap_BackedByOriginalMap_ModificationsReflectBothWays() {
        ConcurrentNavigableMap<String, Integer> sub = stringMap.subMap("b", true, "d", false);
        // Add a new entry via the sub‑map
        sub.put("bb", 22);
        assertEquals(22, sub.get("bb"));
        // The original map must now also contain the new entry
        assertEquals(22, stringMap.get("bb"));
        assertTrue(stringMap.containsKey("bb"));
        // Remove an entry via the sub‑map
        Integer removed = sub.remove("c");
        assertEquals(3, removed);
        assertNull(sub.get("c"));
        // Removal must be visible in the original map as well
        assertNull(stringMap.get("c"));
    }

    @Test
    void subMap_InvalidRange_ThrowsIllegalArgumentException() {
        // fromKey > toKey (lexicographically) should cause an exception
        assertThrows(IllegalArgumentException.class, () -> stringMap.subMap("d", true, "b", true), "subMap with fromKey greater than toKey must throw IllegalArgumentException");
    }

    @Test
    void subMap_WithCustomComparator_RespectsOrdering() {
        // Comparator that orders strings in reverse (descending) order
        Comparator<String> reverse = Comparator.reverseOrder();
        // Create a new map that uses the reverse comparator
        ConcurrentNavigableMapNullSafe<String, Integer> revMap = new ConcurrentNavigableMapNullSafe<>(reverse);
        revMap.put("a", 1);
        revMap.put("b", 2);
        revMap.put("c", 3);
        revMap.put("d", 4);
        // null is still considered the greatest key
        revMap.put(null, 99);
        // Because ordering is reversed, "d" is the *lowest* key and "a" the *highest* (excluding null)
        // Request a sub‑map from "c" (inclusive) to "a" (exclusive) in the reversed order
        ConcurrentNavigableMap<String, Integer> sub = revMap.subMap("c", true, "a", false);
        // Expected keys in the sub‑map: "c" and "b"
        assertEquals(2, sub.size());
        assertTrue(sub.containsKey("c"));
        assertTrue(sub.containsKey("b"));
        assertFalse(sub.containsKey("a"));
        assertFalse(sub.containsKey("d"));
        assertFalse(sub.containsKey(null));
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicFunctionalityProvider")
    void subMap_BasicFunctionality(SubMapCase<Integer, String> tc) {
        var map = createIntegerMap(false);
        if (tc.expectedException != null) {
            assertThrows(tc.expectedException, () -> map.subMap(tc.fromKey, tc.fromInclusive, tc.toKey, tc.toInclusive));
            return;
        }
        ConcurrentNavigableMap<Integer, String> sub = map.subMap(tc.fromKey, tc.fromInclusive, tc.toKey, tc.toInclusive);
        assertEquals(tc.expectedKeys.size(), sub.size(), "Unexpected sub‑map size");
        assertEquals(new LinkedHashSet<>(tc.expectedKeys), sub.keySet(), "Unexpected key set");
        tc.expectedEntries.forEach((k, v) -> assertEquals(v, sub.get(k), "Unexpected value for key " + k));
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullKeyHandlingProvider")
    void subMap_NullKeyHandling(SubMapCase<Integer, String> tc) {
        var map = createIntegerMap(true);
        if (tc.expectedException != null) {
            assertThrows(tc.expectedException, () -> map.subMap(tc.fromKey, tc.fromInclusive, tc.toKey, tc.toInclusive));
            return;
        }
        ConcurrentNavigableMap<Integer, String> sub = map.subMap(tc.fromKey, tc.fromInclusive, tc.toKey, tc.toInclusive);
        assertEquals(tc.expectedKeys.size(), sub.size(), "Unexpected sub‑map size");
        assertEquals(new LinkedHashSet<>(tc.expectedKeys), sub.keySet(), "Unexpected key set");
        tc.expectedEntries.forEach((k, v) -> assertEquals(v, sub.get(k), "Unexpected value for key " + k));
    }

    @Test
    void subMap_ReversedRange_ThrowsIllegalArgumentException() {
        var map = createIntegerMap(false);
        assertThrows(IllegalArgumentException.class, () -> map.subMap(5, true, 1, true), "Expected IllegalArgumentException when fromKey > toKey");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nonExistingBoundsProvider")
    void subMap_NonExistingBoundaryKeys(SubMapCase<Integer, String> tc) {
        var map = createIntegerMap(false);
        ConcurrentNavigableMap<Integer, String> sub = map.subMap(tc.fromKey, tc.fromInclusive, tc.toKey, tc.toInclusive);
        assertEquals(tc.expectedKeys.size(), sub.size(), "Unexpected sub‑map size");
        assertEquals(new LinkedHashSet<>(tc.expectedKeys), sub.keySet(), "Unexpected key set");
        tc.expectedEntries.forEach((k, v) -> assertEquals(v, sub.get(k), "Unexpected value for key " + k));
    }

    @Test
    void subMap_ViewConsistency_MutationsReflectInOriginal() {
        var map = createIntegerMap(false);
        ConcurrentNavigableMap<Integer, String> sub = map.subMap(2, true, 4, true);
        // Mutate via sub‑map
        sub.put(3, "newThree");
        assertEquals("newThree", map.get(3), "Original map must reflect mutation from sub‑map");
        // Remove via sub‑map
        sub.remove(2);
        assertFalse(map.containsKey(2), "Original map must reflect removal from sub‑map");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("reverseComparatorProvider")
    void subMap_CustomComparator_ReverseOrder(SubMapCase<Integer, String> tc) {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        var map = new ConcurrentNavigableMapNullSafe<Integer, String>(reverse);
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        map.put(4, "four");
        map.put(5, "five");
        map.put(null, "null");
        ConcurrentNavigableMap<Integer, String> sub = map.subMap(tc.fromKey, tc.fromInclusive, tc.toKey, tc.toInclusive);
        assertEquals(tc.expectedKeys.size(), sub.size(), "Unexpected sub‑map size");
        assertEquals(new LinkedHashSet<>(tc.expectedKeys), sub.keySet(), "Unexpected key ordering");
        tc.expectedEntries.forEach((k, v) -> assertEquals(v, sub.get(k), "Unexpected value for key " + k));
    }

    @Test
    void subMap_IncomparableKeyTypes_ThrowsClassCastException() {
        // Map with natural ordering (Integer keys)
        var map = new ConcurrentNavigableMapNullSafe<Integer, String>();
        map.put(1, "one");
        map.put(2, "two");
        // Attempt to use a String as the upper bound – should fail with ClassCastException
        assertThrows(ClassCastException.class, () -> map.subMap(1, true, (Integer) (Object) "a", true), "Expected ClassCastException when mixing incomparable key types");
    }

    @Test
    void subMap_NullSentinelIncomparable_ThrowsClassCastException() {
        // Map with natural ordering, contains a null key (masked internally)
        var map = new ConcurrentNavigableMapNullSafe<Integer, String>();
        map.put(null, "null");
        map.put(1, "one");
        // The internal sentinel used for null cannot be compared with a String key
        assertThrows(ClassCastException.class, () -> map.subMap(null, true, (Integer) (Object) "b", false), "Expected ClassCastException when comparing masked null sentinel with a non‑comparable key");
    }
}
