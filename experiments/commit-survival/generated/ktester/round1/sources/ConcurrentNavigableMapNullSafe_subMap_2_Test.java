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
class ConcurrentNavigableMapNullSafe_subMap_2_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh map for each test and populate it with a deterministic set
        // of keys (including a null key) to verify ordering and null‑handling.
        map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // null is considered the greatest key
        map.put(null, 100);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to help GC; not strictly required but keeps the test tidy.
        map.clear();
    }

    private static Stream<Arguments> rangeProvider() {
        return Stream.of(// fromKey, toKey, expectedSize, expectedKeys
        Arguments.of(2, 4, 2, Set.of(2, 3)), Arguments.of(3, 3, 0, Set.of()), Arguments.of(5, 2, IllegalArgumentException.class, null));
    }

    /**
     * Verify that subMap(fromKey, toKey) returns a view that contains keys from
     * {@code fromKey} (inclusive) up to {@code toKey} (exclusive) and respects the
     * natural ordering where {@code null} is considered the greatest key.
     */
    @Test
    void testSubMapBasicRange() {
        // subMap("a","c") should contain "a" and "b" only.
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("a", "c");
        assertEquals(2, sub.size(), "Sub‑map should contain exactly two entries");
        assertTrue(sub.containsKey("a"));
        assertTrue(sub.containsKey("b"));
        assertFalse(sub.containsKey("c"));
        assertFalse(sub.containsKey(null));
        // Verify values are correctly projected.
        assertEquals(1, sub.get("a"));
        assertEquals(2, sub.get("b"));
    }

    /**
     * When the {@code toKey} is {@code null}, it is the greatest possible key.
     * Because the exclusive bound is {@code null}, the sub‑map should contain all
     * entries up to but not including the null key.
     */
    @Test
    void testSubMapWithNullToKey() {
        // subMap("a", null) should include "a","b","c" but not the null key.
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("a", null);
        assertEquals(3, sub.size(), "Sub‑map should contain three entries");
        assertTrue(sub.containsKey("a"));
        assertTrue(sub.containsKey("b"));
        assertTrue(sub.containsKey("c"));
        assertFalse(sub.containsKey(null));
    }

    /**
     * When the {@code fromKey} is {@code null}, it is the greatest key.
     * Since the range starts at the greatest key and ends at a smaller key,
     * the resulting sub‑map must be empty.
     */
    @Test
    void testSubMapWithNullFromKey() {
        // subMap(null, "c") should be empty because null is the highest key.
        ConcurrentNavigableMap<String, Integer> sub = map.subMap(null, "c");
        assertTrue(sub.isEmpty(), "Sub‑map should be empty when fromKey is null (greatest key)");
    }

    /**
     * The view returned by {@code subMap} is live: modifications to the sub‑map
     * are reflected in the original map and vice‑versa.
     */
    @Test
    void testSubMapModificationReflectsParent() {
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("b", null);
        // The sub‑map initially contains "b" and "c".
        assertEquals(2, sub.size());
        assertTrue(sub.containsKey("b"));
        assertTrue(sub.containsKey("c"));
        // Add a new entry via the sub‑map.
        sub.put("d", 4);
        assertEquals(4, sub.get("d"));
        // The parent map must now also contain the new entry.
        assertEquals(4, map.get("d"));
        assertTrue(map.containsKey("d"));
        // Remove an entry via the sub‑map.
        Integer removed = sub.remove("b");
        assertEquals(2, removed);
        assertNull(sub.get("b"));
        assertNull(map.get("b"));
    }

    /**
     * Verify that the comparator used by the underlying map does not affect the
     * null‑key ordering (null is always considered last regardless of comparator).
     */
    @Test
    void testSubMapWithCustomComparator() {
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<String, Integer> reverseMap = new ConcurrentNavigableMapNullSafe<>(reverse);
        reverseMap.put("x", 10);
        reverseMap.put("y", 20);
        // null still last
        reverseMap.put(null, 99);
        // subMap("y", null) in reverse order should contain "y" only (because "x" is greater)
        ConcurrentNavigableMap<String, Integer> sub = reverseMap.subMap("y", null);
        assertEquals(1, sub.size());
        assertTrue(sub.containsKey("y"));
        assertFalse(sub.containsKey("x"));
        assertFalse(sub.containsKey(null));
    }

    /**
     * Standard range where fromKey < toKey. Expect entries for keys 2 and 3.
     */
    @Test
    void testSubMapStandardRange_IntegerKeys() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "a");
        intMap.put(2, "b");
        intMap.put(3, "c");
        intMap.put(4, "d");
        intMap.put(5, "e");
        ConcurrentNavigableMap<Integer, String> sub = intMap.subMap(2, 4);
        assertEquals(2, sub.size());
        assertEquals("b", sub.get(2));
        assertEquals("c", sub.get(3));
        assertFalse(sub.containsKey(4));
    }

    /**
     * fromKey equals toKey → empty sub‑map (upper bound exclusive).
     */
    @Test
    void testSubMapFromEqualsTo_IntegerKeys() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "a");
        intMap.put(2, "b");
        intMap.put(3, "c");
        ConcurrentNavigableMap<Integer, String> sub = intMap.subMap(3, 3);
        assertTrue(sub.isEmpty(), "subMap(3,3) must be empty");
    }

    /**
     * fromKey > toKey → IllegalArgumentException propagated from the underlying map.
     */
    @Test
    void testSubMapFromGreaterThanTo_IllegalArgument() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "a");
        intMap.put(2, "b");
        intMap.put(3, "c");
        assertThrows(IllegalArgumentException.class, () -> intMap.subMap(5, 2), "subMap with fromKey > toKey should throw IllegalArgumentException");
    }

    /**
     * fromKey is null → NullPointerException (as defined in the JSON spec).
     */
    @Test
    void testSubMapNullFromKey_NullPointer() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "a");
        intMap.put(2, "b");
        intMap.put(3, "c");
        assertThrows(NullPointerException.class, () -> intMap.subMap(null, 3), "subMap(null, toKey) should throw NullPointerException");
    }

    /**
     * toKey is null → NullPointerException (as defined in the JSON spec).
     */
    @Test
    void testSubMapNullToKey_NullPointer() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "a");
        intMap.put(2, "b");
        intMap.put(3, "c");
        assertThrows(NullPointerException.class, () -> intMap.subMap(2, null), "subMap(fromKey, null) should throw NullPointerException");
    }

    /**
     * Verify that the returned sub‑map view reflects updates made directly to the
     * backing map after the view has been obtained.
     */
    @Test
    void testSubMapViewReflectsParentUpdates() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(2, "b");
        intMap.put(3, "c");
        intMap.put(4, "d");
        ConcurrentNavigableMap<Integer, String> sub = intMap.subMap(2, 4);
        // Change the value for key 2 in the original map.
        intMap.put(2, "z");
        assertEquals("z", sub.get(2), "Sub‑map must reflect the updated value from the parent map");
    }

    /**
     * When the underlying map is empty any sub‑map request must return an empty view.
     */
    @Test
    void testSubMapOnEmptyMap() {
        ConcurrentNavigableMapNullSafe<Integer, String> emptyMap = new ConcurrentNavigableMapNullSafe<>();
        ConcurrentNavigableMap<Integer, String> sub = emptyMap.subMap(1, 2);
        assertTrue(sub.isEmpty(), "subMap on an empty map should be empty");
    }

    /**
     * Lower bound not present but lies between existing keys. Expect the next higher key.
     */
    @Test
    void testSubMapLowerBoundNotPresent() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "a");
        intMap.put(3, "b");
        intMap.put(5, "c");
        ConcurrentNavigableMap<Integer, String> sub = intMap.subMap(2, 4);
        assertEquals(1, sub.size());
        assertTrue(sub.containsKey(3));
        assertEquals("b", sub.get(3));
    }

    /**
     * Upper bound exclusive test with contiguous keys.
     */
    @Test
    void testSubMapUpperBoundExclusive() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "a");
        intMap.put(2, "b");
        intMap.put(3, "c");
        ConcurrentNavigableMap<Integer, String> sub = intMap.subMap(1, 3);
        assertEquals(2, sub.size());
        assertTrue(sub.containsKey(1));
        assertTrue(sub.containsKey(2));
        assertFalse(sub.containsKey(3));
    }

    /**
     * Upper bound exceeds greatest key – the sub‑map should contain all entries up to the greatest key.
     */
    @Test
    void testSubMapUpperBoundBeyondGreatest() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(10, "x");
        intMap.put(20, "y");
        ConcurrentNavigableMap<Integer, String> sub = intMap.subMap(10, 30);
        assertEquals(2, sub.size());
        assertEquals("x", sub.get(10));
        assertEquals("y", sub.get(20));
    }

    /**
     * Null values are permitted – ensure they are included in the sub‑map.
     */
    @Test
    void testSubMapIncludesNullValues() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, null);
        intMap.put(2, "val");
        intMap.put(3, "ignore");
        ConcurrentNavigableMap<Integer, String> sub = intMap.subMap(1, 3);
        assertEquals(2, sub.size());
        assertTrue(sub.containsKey(1));
        assertNull(sub.get(1));
        assertEquals("val", sub.get(2));
    }

    /**
     * Live view: update via sub‑map must be reflected in the original map.
     */
    @Test
    void testSubMapUpdateReflectsInParent() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "a");
        intMap.put(2, "b");
        intMap.put(3, "c");
        ConcurrentNavigableMap<Integer, String> sub = intMap.subMap(1, 3);
        sub.put(2, "z");
        assertEquals("z", intMap.get(2), "Parent map must reflect value change made through sub‑map");
    }

    /**
     * Live view: removal via sub‑map must be reflected in the original map.
     */
    @Test
    void testSubMapRemovalReflectsInParent() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "a");
        intMap.put(2, "b");
        intMap.put(3, "c");
        ConcurrentNavigableMap<Integer, String> sub = intMap.subMap(1, 3);
        sub.remove(2);
        assertFalse(intMap.containsKey(2), "Parent map must no longer contain key removed via sub‑map");
    }

    /**
     * Supplying keys of an incompatible type should result in a ClassCastException,
     * mirroring the behaviour of the underlying ConcurrentSkipListMap.
     */
    @Test
    void testSubMapIncompatibleKeyTypes_ClassCast() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "a");
        intMap.put(2, "b");
        // Cast to raw type to bypass compile‑time generic checking and trigger a runtime ClassCastException
        assertThrows(ClassCastException.class, () -> ((ConcurrentNavigableMap) intMap).subMap("stringKey", "anotherKey"), "Using String keys on an Integer‑typed map must throw ClassCastException");
    }

    @ParameterizedTest(name = "subMap({0},{1})")
    @MethodSource("rangeProvider")
    void testSubMapParameterized(Integer from, Integer to, Object expected, Set<Integer> expectedKeys) {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "a");
        intMap.put(2, "b");
        intMap.put(3, "c");
        intMap.put(4, "d");
        intMap.put(5, "e");
        if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
            assertThrows((Class<? extends Throwable>) expected, () -> intMap.subMap(from, to));
        } else {
            ConcurrentNavigableMap<Integer, String> sub = intMap.subMap(from, to);
            assertEquals(expected, sub.size());
            if (expectedKeys != null) {
                assertEquals(expectedKeys, sub.keySet());
            }
        }
    }
}
