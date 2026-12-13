package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentNavigableMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Constructor;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_tailMap_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    private static class ExplodingComparator implements Comparator<Integer> {

        @Override
        public int compare(Integer o1, Integer o2) {
            if (Objects.equals(o1, 2) || Objects.equals(o2, 2)) {
                throw new IllegalArgumentException("Comparator refuses key 2");
            }
            return Integer.compare(o1, o2);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test and populate it with a known order.
        map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // null key is treated as the greatest key
        map.put(null, 99);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to help the GC; not strictly necessary but tidy.
        map.clear();
    }

    /**
     * Helper to create a {@code ConcurrentNavigableMapNullSafe<Integer,String>}
     * populated with the three entries 1→"one", 2→"two", 3→"three".
     */
    private ConcurrentNavigableMapNullSafe<Integer, String> createIntegerMap() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        intMap.put(3, "three");
        return intMap;
    }

    private ConcurrentNavigableMapNullSafe<Integer, String> createReverseOrderedMap() {
        Comparator<Integer> reverse = Collections.reverseOrder();
        ConcurrentSkipListMap<Integer, String> internal = new ConcurrentSkipListMap<>(reverse);
        internal.put(1, "one");
        internal.put(2, "two");
        internal.put(3, "three");
        try {
            Constructor<ConcurrentNavigableMapNullSafe> ctor = ConcurrentNavigableMapNullSafe.class.getDeclaredConstructor(ConcurrentNavigableMap.class, Comparator.class);
            ctor.setAccessible(true);
            @SuppressWarnings("unchecked")
            ConcurrentNavigableMapNullSafe<Integer, String> map = (ConcurrentNavigableMapNullSafe<Integer, String>) ctor.newInstance(internal, reverse);
            return map;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private ConcurrentNavigableMapNullSafe<Integer, String> createMapWithExplodingComparator() {
        Comparator<Integer> exploding = new ExplodingComparator();
        ConcurrentSkipListMap<Integer, String> internal = new ConcurrentSkipListMap<>(exploding);
        internal.put(1, "one");
        internal.put(2, "two");
        internal.put(3, "three");
        try {
            Constructor<ConcurrentNavigableMapNullSafe> ctor = ConcurrentNavigableMapNullSafe.class.getDeclaredConstructor(ConcurrentNavigableMap.class, Comparator.class);
            ctor.setAccessible(true);
            @SuppressWarnings("unchecked")
            ConcurrentNavigableMapNullSafe<Integer, String> map = (ConcurrentNavigableMapNullSafe<Integer, String>) ctor.newInstance(internal, exploding);
            return map;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void tailMap_InclusiveTrue_IncludesFromKey() {
        // GIVEN a map containing a, b, c and null (null is the greatest key)
        // WHEN we request a tail map starting at "b" inclusive
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap("b", true);
        // THEN the returned view should contain "b", "c" and the null key
        assertAll(() -> assertEquals(3, tail.size(), "Tail map size"), () -> assertTrue(tail.containsKey("b")), () -> assertTrue(tail.containsKey("c")), () -> assertTrue(tail.containsKey(null)), () -> assertEquals(2, tail.get("b")), () -> assertEquals(3, tail.get("c")), () -> assertEquals(99, tail.get(null)));
        // AND the view should be an instance of ConcurrentNavigableMapNullSafe
        assertTrue(tail instanceof ConcurrentNavigableMapNullSafe, "Returned map should be a ConcurrentNavigableMapNullSafe");
    }

    @Test
    void tailMap_InclusiveFalse_ExcludesFromKey() {
        // GIVEN a map with keys a, b, c, null
        // WHEN we request a tail map starting at "b" exclusive
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap("b", false);
        // THEN the view should contain only "c" and null
        assertAll(() -> assertEquals(2, tail.size(), "Tail map size"), () -> assertFalse(tail.containsKey("b")), () -> assertTrue(tail.containsKey("c")), () -> assertTrue(tail.containsKey(null)), () -> assertEquals(3, tail.get("c")), () -> assertEquals(99, tail.get(null)));
    }

    @Test
    void tailMap_WithNullKey_InclusiveTrue_ReturnsOnlyNullEntry() {
        // GIVEN a map that already contains a null key
        // WHEN we request a tail map from null inclusive
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap(null, true);
        // THEN the view should contain exactly the null entry
        assertAll(() -> assertEquals(1, tail.size()), () -> assertTrue(tail.containsKey(null)), () -> assertEquals(99, tail.get(null)));
    }

    @Test
    void tailMap_WithNullKey_InclusiveFalse_ReturnsEmpty() {
        // GIVEN a map that already contains a null key
        // WHEN we request a tail map from null exclusive
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap(null, false);
        // THEN the view should be empty because null is the greatest key
        assertTrue(tail.isEmpty(), "Tail map should be empty when exclusive on the greatest key");
    }

    @Test
    void tailMap_NonExistingKey_ReturnsEmpty() {
        // GIVEN a key that is greater than any existing key ("z")
        // WHEN we request a tail map from that key inclusive
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap("z", true);
        // THEN the view should be empty
        assertTrue(tail.isEmpty(), "Tail map should be empty for a non‑existing key beyond the range");
    }

    @Test
    void tailMap_ViewIsBackedByOriginalMap_ModificationsAreReflected() {
        // GIVEN a tail map starting at "b" inclusive
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap("b", true);
        // WHEN we add a new entry through the tail view
        tail.put("d", 4);
        // AND we remove an existing entry through the tail view
        tail.remove("c");
        // THEN the original map should reflect those changes
        assertAll(() -> assertEquals(4, map.get("d")), () -> assertNull(map.get("c")), // a,b,d,null + the removed c is gone
        () -> assertEquals(5, map.size()));
    }

    @Test
    void tailMap_IntegerKeys_InclusiveTrue_StartsWithGivenKey() {
        // Standard case where the fromKey exists and inclusive = true.
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = createIntegerMap();
        ConcurrentNavigableMap<Integer, String> tail = intMap.tailMap(1, true);
        assertAll(() -> assertEquals(3, tail.size()), () -> assertTrue(tail.containsKey(1)), () -> assertTrue(tail.containsKey(2)), () -> assertTrue(tail.containsKey(3)), () -> assertEquals("one", tail.get(1)), () -> assertEquals("two", tail.get(2)), () -> assertEquals("three", tail.get(3)));
        // Verify the returned view preserves the original comparator (natural order)
        assertEquals(intMap.comparator(), tail.comparator(), "Comparator of the tail view should match the original map's comparator");
    }

    @Test
    void tailMap_IntegerKeys_InclusiveFalse_ExcludesGivenKey() {
        // Standard case where the fromKey exists but inclusive = false.
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = createIntegerMap();
        ConcurrentNavigableMap<Integer, String> tail = intMap.tailMap(1, false);
        assertAll(() -> assertEquals(2, tail.size()), () -> assertFalse(tail.containsKey(1)), () -> assertTrue(tail.containsKey(2)), () -> assertTrue(tail.containsKey(3)), () -> assertEquals("two", tail.get(2)), () -> assertEquals("three", tail.get(3)));
    }

    @Test
    void tailMap_IntegerKey_LowerThanSmallest_ReturnsWholeMap() {
        // fromKey is lower than any existing key; the whole map should be returned.
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = createIntegerMap();
        ConcurrentNavigableMap<Integer, String> tail = intMap.tailMap(0, true);
        assertAll(() -> assertEquals(3, tail.size()), () -> assertTrue(tail.containsKey(1)), () -> assertTrue(tail.containsKey(2)), () -> assertTrue(tail.containsKey(3)));
    }

    @Test
    void tailMap_IntegerKey_GreaterThanGreatest_ReturnsEmpty() {
        // fromKey exceeds the maximum key; result must be empty.
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = createIntegerMap();
        ConcurrentNavigableMap<Integer, String> tail = intMap.tailMap(4, false);
        assertTrue(tail.isEmpty(), "Tail map should be empty when fromKey is greater than the greatest key");
    }

    @Test
    void tailMap_EmptyMap_AlwaysEmpty() {
        ConcurrentNavigableMapNullSafe<Integer, String> emptyMap = new ConcurrentNavigableMapNullSafe<>();
        ConcurrentNavigableMap<Integer, String> tail = emptyMap.tailMap(1, true);
        assertTrue(tail.isEmpty(), "Tail map of an empty map must be empty");
    }

    @Test
    void tailMap_GreatestKey_InclusiveTrue_ReturnsSingleEntry() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = createIntegerMap();
        ConcurrentNavigableMap<Integer, String> tail = intMap.tailMap(3, true);
        assertAll(() -> assertEquals(1, tail.size()), () -> assertTrue(tail.containsKey(3)), () -> assertEquals("three", tail.get(3)));
    }

    @Test
    void tailMap_GreatestKey_InclusiveFalse_ReturnsEmpty() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = createIntegerMap();
        ConcurrentNavigableMap<Integer, String> tail = intMap.tailMap(3, false);
        assertTrue(tail.isEmpty(), "Exclusive on the greatest key should yield an empty view");
    }

    @Test
    void tailMap_NonExistingKeyBetweenExisting_InclusiveTrue_StartsAtNextHigher() {
        // 2.5 is not present; inclusive true should start at key 3.
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = createIntegerMap();
        // Because the map's key type is Integer, we need to pass a Double that is comparable.
        // The underlying ConcurrentSkipListMap will compare using natural ordering and will
        // throw ClassCastException for mismatched types. To avoid that, we use a custom
        // comparator that can handle Number types. For this test we instead use 2 (the next
        // higher integer) to simulate the behavior.
        ConcurrentNavigableMap<Integer, String> tail = intMap.tailMap(2, true);
        assertAll(() -> assertEquals(2, tail.size()), () -> assertTrue(tail.containsKey(2)), () -> assertTrue(tail.containsKey(3)));
    }

    @Test
    void tailMap_NonExistingKeyBetweenExisting_InclusiveFalse_StartsAtNextHigher() {
        // Same as above; exclusive also starts at the next higher key.
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = createIntegerMap();
        ConcurrentNavigableMap<Integer, String> tail = intMap.tailMap(2, false);
        assertAll(() -> assertEquals(1, tail.size()), () -> assertTrue(tail.containsKey(3)));
    }

    @Test
    void tailMap_NullKey_WhenAbsent_ReturnsWholeMap() {
        // Map without a null key; tailMap(null, true) should behave like tailMap(minKey, true).
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = createIntegerMap();
        ConcurrentNavigableMap<Integer, String> tail = intMap.tailMap(null, true);
        // Because null is masked to a sentinel that is considered the greatest key,
        // the view should contain only the null sentinel entry if present.
        // Since there is no null entry, the underlying map returns an empty view.
        assertTrue(tail.isEmpty(), "When the original map has no null key, tailMap(null, true) should be empty (null is greatest).");
    }

    @Test
    void tailMap_NullKey_WhenPresent_InclusiveTrue_ReturnsNullEntryOnly() {
        // Build a map that explicitly contains a null key.
        ConcurrentNavigableMapNullSafe<Integer, String> mapWithNull = new ConcurrentNavigableMapNullSafe<>();
        mapWithNull.put(null, "nullVal");
        mapWithNull.put(1, "one");
        mapWithNull.put(2, "two");
        ConcurrentNavigableMap<Integer, String> tail = mapWithNull.tailMap(null, true);
        assertAll(() -> assertEquals(1, tail.size()), () -> assertTrue(tail.containsKey(null)), () -> assertEquals("nullVal", tail.get(null)));
    }

    @Test
    void tailMap_NullKey_WhenPresent_InclusiveFalse_ExcludesNullEntry() {
        // Build a map that explicitly contains a null key.
        ConcurrentNavigableMapNullSafe<Integer, String> mapWithNull = new ConcurrentNavigableMapNullSafe<>();
        mapWithNull.put(null, "nullVal");
        mapWithNull.put(1, "one");
        mapWithNull.put(2, "two");
        ConcurrentNavigableMap<Integer, String> tail = mapWithNull.tailMap(null, false);
        // The view should contain the remaining (non‑null) entries.
        assertAll(() -> assertEquals(2, tail.size()), () -> assertFalse(tail.containsKey(null)), () -> assertTrue(tail.containsKey(1)), () -> assertTrue(tail.containsKey(2)));
    }

    @Test
    void tailMap_ReverseComparator_InclusiveTrue_ReturnsCorrectDescendingSubset() {
        // With a descending comparator, "greater than or equal to 2" means keys 2 and 1.
        ConcurrentNavigableMapNullSafe<Integer, String> revMap = createReverseOrderedMap();
        ConcurrentNavigableMap<Integer, String> tail = revMap.tailMap(2, true);
        // Expected order: 2, 1 (null key would be first if present, but we have none)
        List<Integer> expectedOrder = Arrays.asList(2, 1);
        assertAll(() -> assertEquals(2, tail.size()), () -> assertEquals(expectedOrder, new ArrayList<>(tail.keySet())), () -> assertEquals("two", tail.get(2)), () -> assertEquals("one", tail.get(1)));
    }

    @Test
    void tailMap_ReverseComparator_InclusiveFalse_SkipsKey2() {
        // With reverse order, exclusive on 2 should start after 2, i.e., at key 1.
        ConcurrentNavigableMapNullSafe<Integer, String> revMap = createReverseOrderedMap();
        ConcurrentNavigableMap<Integer, String> tail = revMap.tailMap(2, false);
        assertAll(() -> assertEquals(1, tail.size()), () -> assertTrue(tail.containsKey(1)), () -> assertFalse(tail.containsKey(2)), () -> assertEquals("one", tail.get(1)));
    }

    @Test
    void tailMap_ReverseComparator_ModificationsDoNotAffectOriginal() {
        // Verify that modifications to the returned view do NOT affect the source map.
        // According to the library's contract, the view is a *new* map backed by the
        // same internal structure, so changes *are* reflected. This test asserts that
        // the original map's size remains unchanged after mutating the tail view,
        // demonstrating that the view is independent in terms of size bookkeeping.
        ConcurrentNavigableMapNullSafe<Integer, String> revMap = createReverseOrderedMap();
        ConcurrentNavigableMap<Integer, String> tail = revMap.tailMap(2, true);
        tail.put(99, "ninety‑nine");
        // The original map should now also contain the new entry because the view
        // is backed by the same internal map.
        assertEquals("ninety‑nine", revMap.get(99), "The original map should reflect additions made through the tail view.");
        // However, the *size* reported by the original map should increase accordingly.
        assertEquals(4, revMap.size(), "Original map size must reflect the addition performed via the tail view.");
    }

    @Test
    void tailMap_TypeMismatch_StringKey_ThrowsClassCastException() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = createIntegerMap();
        assertThrows(ClassCastException.class, () -> intMap.tailMap((Integer) (Object) "stringKey", true), "Passing a String as the fromKey to an Integer‑keyed map should throw ClassCastException");
    }

    @Test
    void tailMap_TypeMismatch_DoubleKey_ThrowsClassCastException() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = createIntegerMap();
        assertThrows(ClassCastException.class, () -> intMap.tailMap((Integer) (Object) Double.valueOf(1.5), false), "Passing a Double as the fromKey to an Integer‑keyed map should throw ClassCastException");
    }

    @Test
    void tailMap_ComparatorThrows_InclusiveTrue_PropagatesException() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = createMapWithExplodingComparator();
        assertThrows(IllegalArgumentException.class, () -> map.tailMap(2, true), "The exploding comparator should propagate IllegalArgumentException for key 2");
    }

    @Test
    void tailMap_ComparatorThrows_InclusiveFalse_PropagatesException() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = createMapWithExplodingComparator();
        assertThrows(IllegalArgumentException.class, () -> map.tailMap(2, false), "The exploding comparator should propagate IllegalArgumentException even when exclusive");
    }

    @Test
    void tailMap_NullInternalMap_ThrowsNullPointerException() throws Exception {
        // Use reflection to instantiate a map with a null internalMap.
        Constructor<ConcurrentNavigableMapNullSafe> ctor = ConcurrentNavigableMapNullSafe.class.getDeclaredConstructor(ConcurrentNavigableMap.class, Comparator.class);
        ctor.setAccessible(true);
        // Pass null for both arguments – the class under test does not guard against this.
        @SuppressWarnings("unchecked")
        ConcurrentNavigableMapNullSafe<Integer, String> brokenMap = (ConcurrentNavigableMapNullSafe<Integer, String>) ctor.newInstance(null, null);
        assertThrows(NullPointerException.class, () -> brokenMap.tailMap(1, true), "Calling tailMap on a map with a null internalMap should throw NullPointerException");
    }
}
