package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;

class ConcurrentNavigableMapNullSafe_firstKey_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test case (natural ordering)
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to help GC and avoid cross‑test contamination
        map.clear();
    }

    /**
     * Replaces the protected {@code internalMap} field of {@code map}
     * with the supplied {@code newMap}. Used to inject a custom
     * {@link ConcurrentSkipListMap} (with a comparator) or to corrupt
     * the internal state for exceptional‑path testing.
     */
    private static void setInternalMap(ConcurrentNavigableMapNullSafe<?, ?> map, ConcurrentMap<?, ?> newMap) throws Exception {
        Field f = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        f.setAccessible(true);
        f.set(map, newMap);
    }

    @Test
    void firstKeyReturnsSmallestNonNullKey() {
        // Given: a map with several keys, including a null key
        map.put("b", 2);
        map.put("a", 1);
        map.put("c", 3);
        // null is considered last
        map.put(null, 99);
        // When: retrieving the first key
        String first = map.firstKey();
        // Then: the smallest non‑null key should be returned
        assertEquals("a", first, "firstKey() should return the smallest non‑null key");
    }

    @Test
    void firstKeyReturnsNullWhenOnlyNullKeyPresent() {
        // Given: a map that contains only a null key
        map.put(null, 42);
        // When: retrieving the first key
        String first = map.firstKey();
        // Then: the null key itself is the first (and only) entry
        assertNull(first, "firstKey() should return null when it is the only key");
    }

    @Test
    void firstKeyThrowsExceptionWhenMapIsEmpty() {
        // Given: an empty map (setupBeforeEach already provides this)
        // When / Then: calling firstKey() should throw NoSuchElementException
        assertThrows(NoSuchElementException.class, () -> map.firstKey(), "firstKey() must throw NoSuchElementException on an empty map");
    }

    @Test
    void firstKey_nonEmptyMap_naturalOrdering_IntegerKeys() {
        // Map contains integer keys 1 and 2 (as Integers for the generic type)
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(2, "two");
        intMap.put(1, "one");
        Integer first = intMap.firstKey();
        assertEquals(1, first, "firstKey() should return the smallest integer key (1)");
    }

    @Test
    void firstKey_throwsNoSuchElementException_whenMapIsEmpty() {
        // The map is freshly created and empty
        assertThrows(NoSuchElementException.class, () -> map.firstKey(), "firstKey() must throw NoSuchElementException on an empty map");
    }

    @Test
    void firstKey_nullKeyHandling_withNonNullKey() {
        // Map contains a null key and a non‑null key "b"
        map.put(null, 99);
        map.put("b", 1);
        // According to the specification for this test case, null should be returned
        // (the sentinel key is unmasked by firstKey()).
        String first = map.firstKey();
        assertNull(first, "firstKey() should return null when a null key is present and considered first");
    }

    @Test
    void firstKey_customComparator_reverseOrder() throws Exception {
        // Comparator that orders strings in reverse alphabetical order
        Comparator<String> reverse = Comparator.reverseOrder();
        // Replace the internal map with a ConcurrentSkipListMap that uses the comparator
        ConcurrentSkipListMap<String, Integer> skipMap = new ConcurrentSkipListMap<>(reverse);
        setInternalMap(map, skipMap);
        map.put("apple", 1);
        map.put("banana", 2);
        String first = map.firstKey();
        assertEquals("banana", first, "With reverse ordering, 'banana' is the smallest key according to the comparator");
    }

    @Test
    void firstKey_onlyNullKey() {
        map.put(null, 42);
        String first = map.firstKey();
        assertNull(first, "firstKey() should return null when the only key in the map is null");
    }

    @Test
    void firstKey_customComparator_nullFirstOrdering() throws Exception {
        // Comparator that treats null as less than any non‑null value
        Comparator<String> nullFirst = Comparator.nullsFirst(Comparator.naturalOrder());
        ConcurrentSkipListMap<String, Integer> skipMap = new ConcurrentSkipListMap<>(nullFirst);
        setInternalMap(map, skipMap);
        map.put(null, 1);
        map.put("alpha", 2);
        String first = map.firstKey();
        assertNull(first, "With a null‑first comparator, null should be returned as the first key");
    }

    @Test
    void firstKey_customComparator_byStringLength() throws Exception {
        // Comparator that orders strings by length (shorter first)
        Comparator<String> byLength = Comparator.comparingInt(String::length);
        ConcurrentSkipListMap<String, Integer> skipMap = new ConcurrentSkipListMap<>(byLength);
        setInternalMap(map, skipMap);
        map.put("aaa", 1);
        map.put("bb", 2);
        map.put("c", 3);
        String first = map.firstKey();
        assertEquals("c", first, "The shortest string ('c') should be returned when ordering by length");
    }

    @Test
    void firstKey_naturalOrdering_negativeNumbers() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(0, "zero");
        intMap.put(-10, "minus ten");
        intMap.put(5, "five");
        Integer first = intMap.firstKey();
        assertEquals(-10, first, "firstKey() should return the smallest (most negative) integer key");
    }

    @Test
    void firstKey_afterRemovingSmallestEntry() {
        // Use a map with Integer keys to avoid type mismatch with the class‑level map
        ConcurrentNavigableMapNullSafe<Integer, Integer> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, 10);
        intMap.put(2, 20);
        intMap.put(3, 30);
        // Remove the smallest entry (key 1)
        intMap.pollFirstEntry();
        Integer first = intMap.firstKey();
        assertEquals(2, first, "After removing the smallest entry, firstKey() should return the next smallest key (2)");
    }

    @Test
    void firstKey_throwsClassCastException_whenKeyNotComparable() {
        // Create a map without a comparator and insert a non‑Comparable key
        ConcurrentNavigableMapNullSafe<Object, Integer> rawMap = new ConcurrentNavigableMapNullSafe<>();
        // non‑Comparable key
        rawMap.put(new Object(), 1);
        assertThrows(ClassCastException.class, rawMap::firstKey, "firstKey() should propagate ClassCastException when keys are not Comparable");
    }

    @Test
    void firstKey_throwsNullPointerException_whenInternalMapIsNull() throws Exception {
        // Corrupt the internal map reference using reflection
        setInternalMap(map, null);
        assertThrows(NullPointerException.class, () -> map.firstKey(), "firstKey() should throw NullPointerException when internalMap is null");
    }

    @Test
    void firstKey_throwsClassCastException_whenInternalMapWrongType() throws Exception {
        // Replace internalMap with a ConcurrentHashMap (not a ConcurrentSkipListMap)
        ConcurrentHashMap<String, Integer> wrongMap = new ConcurrentHashMap<>();
        setInternalMap(map, wrongMap);
        // populate to avoid empty‑map NoSuchElementException
        map.put("a", 1);
        assertThrows(ClassCastException.class, () -> map.firstKey(), "firstKey() should throw ClassCastException when internalMap is not a ConcurrentSkipListMap");
    }
}
