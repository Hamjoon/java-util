package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.Comparator;
import java.util.concurrent.ConcurrentSkipListMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_lowerKey_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    private ConcurrentNavigableMapNullSafe<String, Integer> mapWithReverseComparator;

    /**
     * Map without a {@code null} key – used for the “lowerKey functionality” group.
     */
    private ConcurrentNavigableMapNullSafe<Double, String> mapNoNull;

    /**
     * Map that contains a {@code null} key together with regular keys – used for the
     * “nullKey presence scenarios” group.
     */
    private ConcurrentNavigableMapNullSafe<Double, String> mapWithNull;

    /**
     * Map that contains only a {@code null} key – used for the edge case in the
     * “nullKey presence scenarios” group.
     */
    private ConcurrentNavigableMapNullSafe<Double, String> mapOnlyNull;

    @BeforeEach
    void setupBeforeEach() {
        // Map with natural ordering (String implements Comparable)
        map = new ConcurrentNavigableMapNullSafe<>();
        // Populate with a few entries, including a null key.
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // null key is allowed and considered the greatest key.
        map.put(null, 99);
        // Map with a reverse order comparator (so "c" < "b" < "a").
        Comparator<String> reverse = Comparator.reverseOrder();
        mapWithReverseComparator = new ConcurrentNavigableMapNullSafe<>(reverse);
        mapWithReverseComparator.put("a", 1);
        mapWithReverseComparator.put("b", 2);
        mapWithReverseComparator.put("c", 3);
        mapWithReverseComparator.put(null, 99);
        // ---------- map without a null key ----------
        mapNoNull = new ConcurrentNavigableMapNullSafe<>();
        mapNoNull.put(1.0, "one");
        mapNoNull.put(2.0, "two");
        mapNoNull.put(3.0, "three");
        // ---------- map with a null key ----------
        mapWithNull = new ConcurrentNavigableMapNullSafe<>();
        mapWithNull.put(null, "nullValue");
        mapWithNull.put(1.0, "one");
        mapWithNull.put(2.0, "two");
        mapWithNull.put(3.0, "three");
        // ---------- map that contains only a null key ----------
        mapOnlyNull = new ConcurrentNavigableMapNullSafe<>();
        mapOnlyNull.put(null, "onlyNull");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the test tidy.
        map = null;
        mapWithReverseComparator = null;
        mapNoNull = null;
        mapWithNull = null;
        mapOnlyNull = null;
    }

    private static Stream<Arguments> provideLowerKeyWithoutNullKeyCases() {
        return Stream.of(// key = null → expected null (the map has no null key)
        Arguments.of(null, null), // The smallest key (1.0) has no lower key
        Arguments.of(1.0, null), // Direct predecessor
        Arguments.of(2.0, 1.0), // Non‑existent key between 2.0 and 3.0
        Arguments.of(2.5, 2.0), // Greater than the greatest key
        Arguments.of(5.0, 3.0), // Smaller than the smallest key
        Arguments.of(-10.0, null));
    }

    private static Stream<Arguments> provideLowerKeyWithNullKeyCases() {
        return Stream.of(// The map contains a null key, which is the greatest element.
        // Therefore lowerKey(null) should return the greatest non‑null key.
        Arguments.of(null, 3.0), // Normal behaviour – find the greatest key less than the argument.
        Arguments.of(2.0, 1.0), Arguments.of(2.5, 2.0), Arguments.of(5.0, 3.0));
    }

    @Test
    void testLowerKeyWithNaturalOrdering() {
        // "b" is the greatest key less than "c"
        assertEquals("b", map.lowerKey("c"));
        // "a" is the greatest key less than "b"
        assertEquals("a", map.lowerKey("b"));
        // No key is less than the smallest key "a"
        assertNull(map.lowerKey("a"));
        // For a key that does not exist but would be placed between "b" and "c"
        assertEquals("b", map.lowerKey("bb"));
        // When the supplied key is null, null is considered the greatest key,
        // so the lower key should be the highest non‑null key ("c").
        assertEquals("c", map.lowerKey(null));
    }

    @Test
    void testLowerKeyWhenMapIsEmpty() {
        ConcurrentNavigableMapNullSafe<String, Integer> empty = new ConcurrentNavigableMapNullSafe<>();
        assertNull(empty.lowerKey("any"));
        assertNull(empty.lowerKey(null));
    }

    @Test
    void testLowerKeyWithReverseComparator() {
        // With reverse order, the logical ordering is: null (greatest), "c", "b", "a"
        // lowerKey works according to that ordering.
        // greatest key less than "b" (in reverse order) is "a"
        assertEquals("a", mapWithReverseComparator.lowerKey("b"));
        // greatest key less than "c" is "b"
        assertEquals("b", mapWithReverseComparator.lowerKey("c"));
        // greatest key less than null is "c"
        assertEquals("c", mapWithReverseComparator.lowerKey(null));
        // smallest key in reverse order is "a"; there is no lower key.
        assertNull(mapWithReverseComparator.lowerKey("a"));
    }

    @Test
    void testLowerKeyWithNullKeyOnly() {
        // Map that contains only a null key.
        ConcurrentNavigableMapNullSafe<String, Integer> nullOnly = new ConcurrentNavigableMapNullSafe<>();
        nullOnly.put(null, 42);
        // lowerKey(null) should be null because there is no other key.
        assertNull(nullOnly.lowerKey(null));
        // lowerKey of any non‑null key should also be null (null is considered greatest).
        assertNull(nullOnly.lowerKey("any"));
    }

    @Test
    @DisplayName("lowerKey on an empty map should always return null")
    void lowerKey_EmptyMap_ReturnsNull() {
        ConcurrentNavigableMapNullSafe<Double, String> empty = new ConcurrentNavigableMapNullSafe<>();
        assertNull(empty.lowerKey(null), "lowerKey(null) on empty map must be null");
        assertNull(empty.lowerKey(42.0), "lowerKey(any) on empty map must be null");
    }

    @ParameterizedTest(name = "lowerKey({0}) → {1}")
    @MethodSource("provideLowerKeyWithoutNullKeyCases")
    @DisplayName("lowerKey functionality without a null key")
    void lowerKey_WithoutNullKey(Double key, Double expected) {
        Double actual = mapNoNull.lowerKey(key);
        if (expected == null) {
            assertNull(actual, () -> "lowerKey(" + key + ") should be null");
        } else {
            assertEquals(expected, actual, () -> "lowerKey(" + key + ") should return the greatest key < " + key);
        }
    }

    @ParameterizedTest(name = "lowerKey({0}) on map with null key → {1}")
    @MethodSource("provideLowerKeyWithNullKeyCases")
    @DisplayName("lowerKey functionality when a null key is present")
    void lowerKey_WithNullKey(Double key, Double expected) {
        Double actual = mapWithNull.lowerKey(key);
        if (expected == null) {
            assertNull(actual, () -> "lowerKey(" + key + ") should be null when null is the smallest element");
        } else {
            assertEquals(expected, actual, () -> "lowerKey(" + key + ") should return the greatest key < " + key);
        }
    }

    @Test
    @DisplayName("Map that contains only a null key – lowerKey should always return null")
    void lowerKey_OnlyNullKeyMap() {
        // lowerKey(null) → null (no other keys)
        assertNull(mapOnlyNull.lowerKey(null), "lowerKey(null) on map with only null key must be null");
        // lowerKey of any non‑null key also → null
        assertNull(mapOnlyNull.lowerKey(1.0), "lowerKey(non‑null) on map with only null key must be null");
    }
}
