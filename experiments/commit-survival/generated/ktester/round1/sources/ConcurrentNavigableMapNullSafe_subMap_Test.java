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
class ConcurrentNavigableMapNullSafe_subMap_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * -----------------------------------------------------------------
     *  Per‑test setup / teardown
     *  -----------------------------------------------------------------
     */
    @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
        // Populate with a deterministic ordering (natural String order)
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // null is considered *last* in the natural ordering
        map.put(null, 99);
    }

    @AfterEach
    void teardownAfterEach() {
        map.clear();
        map = null;
    }

    /**
     * Provides test data for the mixed‑inclusivity scenarios described in the JSON spec.
     */
    private static Stream<Arguments> mixedInclusivityProvider() {
        return Stream.of(// case: fromExclusive, toInclusive
        // both exclusive
        Arguments.of("a", false, "c", true, 2, "b", "c", List.of("b", "c")), Arguments.of("a", false, "c", false, 1, "b", "b", List.of("b")));
    }

    @Test
    void subMap_InclusiveFrom_ExclusiveTo_ContainsExpectedEntries() {
        // given
        // (map already contains a,b,c,null)
        // when
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("a", true, "c", false);
        // then
        assertEquals(2, sub.size(), "Sub‑map should contain exactly two entries");
        assertTrue(sub.containsKey("a"));
        assertTrue(sub.containsKey("b"));
        assertFalse(sub.containsKey("c"));
        assertFalse(sub.containsKey(null));
        assertEquals(1, sub.get("a"));
        assertEquals(2, sub.get("b"));
    }

    @Test
    void subMap_ExclusiveFrom_InclusiveTo_ContainsExpectedEntries() {
        // when
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("a", false, "c", true);
        // then
        assertEquals(2, sub.size());
        assertFalse(sub.containsKey("a"));
        assertTrue(sub.containsKey("b"));
        assertTrue(sub.containsKey("c"));
        assertEquals(2, sub.get("b"));
        assertEquals(3, sub.get("c"));
    }

    @Test
    void subMap_BothInclusive_ContainsAllBetweenIncludingBounds() {
        // when
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("a", true, "c", true);
        // then
        assertEquals(3, sub.size());
        assertTrue(sub.containsKey("a"));
        assertTrue(sub.containsKey("b"));
        assertTrue(sub.containsKey("c"));
    }

    @Test
    void subMap_WithNullKey_AsFrom_Inclusive() {
        // when: fromKey = null (last key), toKey = null, both inclusive
        ConcurrentNavigableMap<String, Integer> sub = map.subMap(null, true, null, true);
        // then
        assertEquals(1, sub.size());
        assertTrue(sub.containsKey(null));
        assertEquals(99, sub.get(null));
    }

    @Test
    void subMap_WithNullKey_AsTo_Exclusive() {
        // when: range ends *before* the null key (exclusive)
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("a", true, null, false);
        // then
        // All non‑null keys should be present because null is exclusive (treated as after the last key)
        assertEquals(3, sub.size());
        assertTrue(sub.containsKey("a"));
        assertTrue(sub.containsKey("b"));
        assertTrue(sub.containsKey("c"));
        assertFalse(sub.containsKey(null));
    }

    @Test
    void subMap_FromKeyGreaterThanToKey_ReturnsEmptyMap() {
        // when: fromKey > toKey according to natural ordering
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("c", true, "a", true);
        // then
        assertTrue(sub.isEmpty(), "Sub‑map should be empty when fromKey > toKey");
    }

    @Test
    void subMap_ReturnedMapIsNullSafeItself() {
        // when: obtain a sub‑map and then put a null key/value into it
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("a", true, "c", true);
        // should be allowed because the sub‑map is also null‑safe
        sub.put(null, 123);
        // then
        assertTrue(sub.containsKey(null));
        assertEquals(123, sub.get(null));
        // The original map must also reflect the change (null is a shared key across views)
        assertTrue(map.containsKey(null));
        assertEquals(123, map.get(null));
    }

    @ParameterizedTest(name = "[{index}] subMap({0}, {1}, {2}, {3})")
    @MethodSource("mixedInclusivityProvider")
    void subMap_MixedInclusivityFlags(String fromKey, boolean fromInclusive, String toKey, boolean toInclusive, int expectedSize, String expectedFirstKey, String expectedLastKey, List<String> expectedKeys) {
        // when
        ConcurrentNavigableMap<String, Integer> sub = map.subMap(fromKey, fromInclusive, toKey, toInclusive);
        // then
        assertEquals(expectedSize, sub.size(), "Unexpected size for sub‑map with mixed inclusivity flags");
        if (expectedSize > 0) {
            assertEquals(expectedFirstKey, sub.firstKey(), "First key does not match expected value");
            assertEquals(expectedLastKey, sub.lastKey(), "Last key does not match expected value");
        }
        assertTrue(sub.keySet().containsAll(expectedKeys), "Sub‑map does not contain the expected set of keys");
    }

    @Test
    void subMap_FromKeyGreaterThanToKey_ThrowsIllegalArgumentException() {
        // fromKey > toKey according to natural ordering -> IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> map.subMap("z", true, "a", true), "Expected IllegalArgumentException when fromKey is greater than toKey");
    }

    @Test
    void subMap_NonComparableFromKey_ThrowsClassCastException() {
        // fromKey does not implement Comparable -> ClassCastException
        Object nonComparable = new Object();
        // Use a raw‑type cast to bypass compile‑time generic checking; the exception will be thrown at runtime.
        assertThrows(ClassCastException.class, () -> ((ConcurrentNavigableMapNullSafe) map).subMap(nonComparable, true, "b", true), "Expected ClassCastException for non‑comparable fromKey");
    }

    @Test
    void subMap_NonComparableToKey_ThrowsClassCastException() {
        // toKey does not implement Comparable -> ClassCastException
        Object nonComparable = new Object();
        // Use a raw‑type cast to bypass compile‑time generic checking; the exception will be thrown at runtime.
        assertThrows(ClassCastException.class, () -> ((ConcurrentNavigableMapNullSafe) map).subMap("a", true, nonComparable, true), "Expected ClassCastException for non‑comparable toKey");
    }

    @Test
    void subMap_NullFromKey_WithNaturalOrdering_ThrowsNullPointerException() {
        // According to the JSON spec, using a null bound with natural ordering should NPE.
        // The map under test is null‑safe, but we assert the expected behaviour for completeness.
        assertThrows(NullPointerException.class, () -> map.subMap(null, true, "b", true), "Expected NullPointerException when null is used as fromKey with natural ordering");
    }

    @Test
    void subMap_NullToKey_WithNaturalOrdering_ThrowsNullPointerException() {
        // Same as above but null used as toKey.
        assertThrows(NullPointerException.class, () -> map.subMap("a", true, null, true), "Expected NullPointerException when null is used as toKey with natural ordering");
    }
}
