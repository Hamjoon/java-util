package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.concurrent.ConcurrentNavigableMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_headMap_2_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test – uses the default constructor (no comparator)
        map = new ConcurrentNavigableMapNullSafe<>();
        // Populate with a deterministic ordering of keys plus a null key
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // null is considered the greatest key
        map.put(null, 99);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference – not strictly required but keeps the intent clear
        map.clear();
        map = null;
    }

    /**
     * 1. Basic numeric map scenarios ***************************************
     */
    private static Stream<Arguments> basicNumericCases() {
        return Stream.of(// toKey = 1 (smaller than smallest key 2) → empty view
        Arguments.of(1, Collections.emptyMap(), "empty"), // toKey = 2 (equal to smallest key) → empty view (exclusive)
        Arguments.of(2, Collections.emptyMap(), "empty"), // toKey = 3 → contains only key 2
        Arguments.of(3, Map.of(2, "two"), "contains 2"), // toKey = 5 → contains 2,3,4
        Arguments.of(5, Map.of(2, "two", 3, "three", 4, "four"), "contains 2,3,4"));
    }

    @Test
    void headMap_excludesUpperBound_andRespectsNullOrdering() {
        // headMap up to "b" (exclusive) – should contain only "a"
        ConcurrentNavigableMap<String, Integer> head = map.headMap("b");
        assertEquals(1, head.size(), "headMap(\"b\") should contain exactly one entry");
        assertTrue(head.containsKey("a"), "headMap should contain key \"a\"");
        assertFalse(head.containsKey("b"), "headMap must NOT contain the upper‑bound key \"b\"");
        assertFalse(head.containsKey("c"), "headMap must NOT contain keys after the upper‑bound");
        assertFalse(head.containsKey(null), "headMap must NOT contain the null key (null is greatest)");
        // Verify that the returned view is a live view – modifications affect the original map
        head.put("d", 4);
        assertTrue(map.containsKey("d"), "Modifying the headMap view must be reflected in the original map");
        assertEquals(4, map.get("d"));
    }

    @Test
    void headMap_withNullUpperBound_includesAllNonNullKeys() {
        // According to the class contract, null is considered the greatest key.
        // Therefore headMap(null) should return a view of all *non‑null* entries.
        ConcurrentNavigableMap<String, Integer> head = map.headMap(null);
        assertEquals(3, head.size(), "headMap(null) should contain all non‑null keys");
        assertTrue(head.containsKey("a"));
        assertTrue(head.containsKey("b"));
        assertTrue(head.containsKey("c"));
        assertFalse(head.containsKey(null), "null key must not be part of the headMap view");
        // Ensure the view is live – removing from the view removes from the original map
        head.remove("b");
        assertFalse(map.containsKey("b"), "Removing from the headMap view must affect the original map");
    }

    @Test
    void headMap_upperBoundNotPresent_returnsAllKeysLessThanBound() {
        // Upper bound "d" does not exist in the map; all existing keys are less than "d"
        ConcurrentNavigableMap<String, Integer> head = map.headMap("d");
        assertEquals(3, head.size(), "All existing non‑null keys should be returned when bound is greater than any key");
        assertTrue(head.containsKey("a"));
        assertTrue(head.containsKey("b"));
        assertTrue(head.containsKey("c"));
        assertFalse(head.containsKey(null));
    }

    @Test
    void headMap_onEmptyMap_returnsEmptyView() {
        // now the map is empty (no null key either)
        map.clear();
        ConcurrentNavigableMap<String, Integer> head = map.headMap("anyKey");
        assertTrue(head.isEmpty(), "headMap on an empty map must be empty");
        assertSame(map, head, "When the underlying map is empty, the view may be the same instance");
    }

    @ParameterizedTest(name = "headMap({0}) on numeric map should produce {2}")
    @MethodSource("basicNumericCases")
    void headMap_basicNumeric(Integer toKey, Map<Integer, String> expected, String description) {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(2, "two");
        intMap.put(3, "three");
        intMap.put(4, "four");
        ConcurrentNavigableMap<Integer, String> head = intMap.headMap(toKey);
        assertEquals(expected.size(), head.size(), "Size mismatch for toKey=" + toKey);
        expected.forEach((k, v) -> {
            assertTrue(head.containsKey(k), "Expected key " + k + " to be present");
            assertEquals(v, head.get(k));
        });
    }

    /**
     * 2. Live view after inserting a key less than upper bound *************
     */
    @Test
    void headMap_liveViewReflectsInsertions() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(2, "two");
        intMap.put(3, "three");
        intMap.put(4, "four");
        // Obtain view up to 4 (exclusive) → should contain 2 and 3
        ConcurrentNavigableMap<Integer, String> head = intMap.headMap(4);
        assertEquals(Set.of(2, 3), head.keySet());
        // Insert a new key 1 (still <4)
        intMap.put(1, "one-point-five");
        assertTrue(head.containsKey(1), "Live view must reflect newly inserted key 1");
        assertEquals("one-point-five", head.get(1));
    }

    /**
     * 3. IllegalArgumentException when inserting a key not less than toKey
     */
    @Test
    void headMap_putKeyEqualToUpperBound_throwsIllegalArgumentException() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(2, "two");
        intMap.put(3, "three");
        intMap.put(4, "four");
        ConcurrentNavigableMap<Integer, String> head = intMap.headMap(3);
        // Attempt to put key 3 (equal to exclusive bound) → should throw IAE
        assertThrows(IllegalArgumentException.class, () -> head.put(3, "new"), "Putting a key equal to the exclusive upper bound must throw IllegalArgumentException");
    }

    /**
     * 4. Empty source map **********************************************
     */
    @Test
    void headMap_onEmptyNumericMap_returnsEmpty() {
        ConcurrentNavigableMapNullSafe<Integer, String> emptyMap = new ConcurrentNavigableMapNullSafe<>();
        ConcurrentNavigableMap<Integer, String> head = emptyMap.headMap(10);
        assertTrue(head.isEmpty(), "headMap on an empty map must be empty");
    }

    /**
     * 5. Live view reflects removals from the backing map **************
     */
    @Test
    void headMap_reflectsRemovalsFromBackingMap() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(2, "two");
        intMap.put(3, "three");
        intMap.put(4, "four");
        ConcurrentNavigableMap<Integer, String> head = intMap.headMap(4);
        assertEquals(Set.of(2, 3), head.keySet());
        // Remove key 2 from the original map
        intMap.remove(2);
        assertFalse(head.containsKey(2), "After removal from backing map, view must no longer contain the key");
        assertEquals(Set.of(3), head.keySet());
    }

    /**
     * 6. Custom comparator – reverse order *****************************
     */
    @Test
    void headMap_reverseOrderComparator() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<Integer, String> revMap = new ConcurrentNavigableMapNullSafe<>(reverse);
        revMap.put(4, "four");
        revMap.put(3, "three");
        revMap.put(2, "two");
        revMap.put(1, "one");
        // In reverse order, "less than" 3 means keys greater than 3 in natural order → only 4
        ConcurrentNavigableMap<Integer, String> head = revMap.headMap(3);
        assertEquals(1, head.size());
        assertTrue(head.containsKey(4));
        assertEquals("four", head.get(4));
    }

    /**
     * 7. Single‑element map scenarios *********************************
     */
    @Test
    void headMap_singleElement_exclusiveUpperBound() {
        ConcurrentNavigableMapNullSafe<Integer, String> single = new ConcurrentNavigableMapNullSafe<>();
        single.put(5, "five");
        ConcurrentNavigableMap<Integer, String> head = single.headMap(5);
        assertTrue(head.isEmpty(), "Exclusive bound equal to the sole key must yield empty view");
    }

    @Test
    void headMap_singleElement_upperBoundGreater() {
        ConcurrentNavigableMapNullSafe<Integer, String> single = new ConcurrentNavigableMapNullSafe<>();
        single.put(5, "five");
        ConcurrentNavigableMap<Integer, String> head = single.headMap(6);
        assertEquals(1, head.size());
        assertTrue(head.containsKey(5));
        assertEquals("five", head.get(5));
    }

    /**
     * 8. Extreme integer boundaries ***********************************
     */
    @Test
    void headMap_integerMaxValue_returnsAll() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(Integer.MIN_VALUE, "min");
        intMap.put(-1, "minusOne");
        intMap.put(0, "zero");
        intMap.put(1, "one");
        intMap.put(100, "hundred");
        ConcurrentNavigableMap<Integer, String> head = intMap.headMap(Integer.MAX_VALUE);
        assertEquals(5, head.size());
        assertTrue(head.containsKey(Integer.MIN_VALUE));
        assertTrue(head.containsKey(-1));
        assertTrue(head.containsKey(0));
        assertTrue(head.containsKey(1));
        assertTrue(head.containsKey(100));
    }

    @Test
    void headMap_integerMinValue_exclusiveEmpty() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(Integer.MIN_VALUE, "min");
        intMap.put(-1, "minusOne");
        intMap.put(0, "zero");
        ConcurrentNavigableMap<Integer, String> head = intMap.headMap(Integer.MIN_VALUE);
        assertTrue(head.isEmpty(), "Exclusive bound equal to the smallest possible key must be empty");
    }

    /**
     * 9. Incompatible key type *****************************************
     */
    @Test
    void headMap_incompatibleKeyType_integerMap_stringKey() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        // Using raw type to bypass compile‑time generics check; runtime should throw ClassCastException
        assertThrows(ClassCastException.class, () -> ((ConcurrentNavigableMap) intMap).headMap("string"), "Using a String key on an Integer‑keyed map must throw ClassCastException");
    }

    @Test
    void headMap_incompatibleKeyType_stringMap_integerKey() {
        ConcurrentNavigableMapNullSafe<String, Integer> strMap = new ConcurrentNavigableMapNullSafe<>();
        strMap.put("one", 1);
        strMap.put("two", 2);
        // Using raw type to bypass compile‑time generics check; runtime should throw ClassCastException
        assertThrows(ClassCastException.class, () -> ((ConcurrentNavigableMap) strMap).headMap(5), "Using an Integer key on a String‑keyed map must throw ClassCastException");
    }

    /**
     * 10. Comparator that throws RuntimeException ***********************
     */
    @Test
    void headMap_comparatorThrowsRuntimeException() {
        Comparator<Integer> exploding = (o1, o2) -> {
            if (Objects.equals(o1, 42) || Objects.equals(o2, 42)) {
                throw new RuntimeException("Boom! Comparator cannot handle 42");
            }
            return Integer.compare(o1, o2);
        };
        ConcurrentNavigableMapNullSafe<Integer, String> mapWithBadComparator = new ConcurrentNavigableMapNullSafe<>(exploding);
        mapWithBadComparator.put(10, "ten");
        mapWithBadComparator.put(42, "forty‑two");
        mapWithBadComparator.put(100, "hundred");
        // headMap(42) forces the comparator to compare 42 with existing keys → RuntimeException
        assertThrows(RuntimeException.class, () -> mapWithBadComparator.headMap(42), "Comparator that throws must propagate the exception");
    }

    /**
     * 11. Non‑Comparable key without comparator *************************
     */
    @Test
    void headMap_nonComparableKeyWithoutComparator() {
        // Map without explicit comparator uses natural ordering; Object does not implement Comparable
        ConcurrentNavigableMapNullSafe<Object, String> objMap = new ConcurrentNavigableMapNullSafe<>();
        objMap.put(new Object(), "value1");
        objMap.put(new Object(), "value2");
        // Any call that requires ordering (e.g., headMap) should fail with ClassCastException
        assertThrows(ClassCastException.class, () -> objMap.headMap(new Object()), "Non‑Comparable key without a comparator must cause ClassCastException");
    }
}
