package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_headMap_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test
        map = new ConcurrentNavigableMapNullSafe<>();
        // Populate with a deterministic ordering
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // null key is considered *last* in ascending order
        map.put(null, 99);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to help GC – not strictly required
        map.clear();
    }

    /**
     * Creates a {@link ConcurrentNavigableMapNullSafe} with the given comparator
     * and populates it with the entries (1→"one", 2→"two", 3→"three").
     */
    private ConcurrentNavigableMapNullSafe<Integer, String> createMapWithComparator(Comparator<Integer> comparator) throws Exception {
        // Build a real ConcurrentSkipListMap that respects the comparator
        ConcurrentSkipListMap<Integer, String> internal = new ConcurrentSkipListMap<>(comparator);
        internal.put(1, "one");
        internal.put(2, "two");
        internal.put(3, "three");
        // Instantiate the wrapper and inject the internal map & comparator via reflection
        ConcurrentNavigableMapNullSafe<Integer, String> wrapper = new ConcurrentNavigableMapNullSafe<>();
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(wrapper, internal);
        Field comparatorField = ConcurrentNavigableMapNullSafe.class.getDeclaredField("originalComparator");
        comparatorField.setAccessible(true);
        comparatorField.set(wrapper, comparator);
        return wrapper;
    }

    @Test
    void headMap_exclusive_false_excludesToKey() {
        // toKey = "b", inclusive = false → should contain only keys < "b"
        ConcurrentNavigableMap<String, Integer> head = map.headMap("b", false);
        assertEquals(1, head.size(), "Expected only one entry before key \"b\"");
        assertTrue(head.containsKey("a"));
        assertFalse(head.containsKey("b"));
        assertFalse(head.containsKey("c"));
        assertFalse(head.containsKey(null));
        // Verify that the returned map is a view backed by the original map
        head.put("z", 100);
        assertTrue(map.containsKey("z"));
        assertEquals(100, map.get("z"));
    }

    @Test
    void headMap_inclusive_true_includesToKey() {
        // toKey = "b", inclusive = true → should contain keys <= "b"
        ConcurrentNavigableMap<String, Integer> head = map.headMap("b", true);
        assertEquals(2, head.size(), "Expected two entries up to and including key \"b\"");
        assertTrue(head.containsKey("a"));
        assertTrue(head.containsKey("b"));
        assertFalse(head.containsKey("c"));
        assertFalse(head.containsKey(null));
    }

    @Test
    void headMap_withNullToKey_exclusive_false_excludesNullKey() {
        // Null is considered the *largest* key. headMap(null, false) should contain all
        // non‑null keys but not the null key itself.
        ConcurrentNavigableMap<String, Integer> head = map.headMap(null, false);
        assertEquals(3, head.size(), "All non‑null keys should be present");
        assertTrue(head.containsKey("a"));
        assertTrue(head.containsKey("b"));
        assertTrue(head.containsKey("c"));
        assertFalse(head.containsKey(null));
    }

    @Test
    void headMap_withNullToKey_inclusive_true_includesNullKey() {
        // Inclusive true should also bring the null key into the view.
        ConcurrentNavigableMap<String, Integer> head = map.headMap(null, true);
        assertEquals(4, head.size(), "All keys including null should be present");
        assertTrue(head.containsKey("a"));
        assertTrue(head.containsKey("b"));
        assertTrue(head.containsKey("c"));
        assertTrue(head.containsKey(null));
        assertEquals(99, head.get(null));
    }

    @Test
    void headMap_isIndependentViewWhenMutated() {
        // Obtain a headMap view and then remove an entry from it.
        ConcurrentNavigableMap<String, Integer> head = map.headMap("c", false);
        assertTrue(head.containsKey("a"));
        assertTrue(head.containsKey("b"));
        assertFalse(head.containsKey("c"));
        // Removing via the view should affect the original map
        Integer removed = head.remove("a");
        assertEquals(1, removed);
        assertNull(map.get("a"));
        // "a" removed, null key still present
        assertEquals(3, map.size());
    }

    @Test
    void headMap_returnsConcurrentNavigableMapNullSafeInstance() {
        ConcurrentNavigableMap<String, Integer> head = map.headMap("b", true);
        // The concrete type should be the same wrapper class, ensuring null‑safety continues.
        assertTrue(head instanceof ConcurrentNavigableMapNullSafe, "headMap should return a ConcurrentNavigableMapNullSafe instance");
    }

    // ---------- Basic functionality ----------
    @Test
    void headMap_basic_inclusive_true_containsToKey() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        intMap.put(3, "three");
        ConcurrentNavigableMap<Integer, String> head = intMap.headMap(3, true);
        assertTrue(head instanceof ConcurrentNavigableMapNullSafe, "Result must be ConcurrentNavigableMapNullSafe");
        assertEquals(3, head.size());
        assertTrue(head.containsKey(1));
        assertTrue(head.containsKey(2));
        assertTrue(head.containsKey(3));
    }

    @Test
    void headMap_basic_inclusive_false_excludesToKey() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        intMap.put(3, "three");
        ConcurrentNavigableMap<Integer, String> head = intMap.headMap(3, false);
        assertTrue(head instanceof ConcurrentNavigableMapNullSafe);
        assertEquals(2, head.size());
        assertTrue(head.containsKey(1));
        assertTrue(head.containsKey(2));
        assertFalse(head.containsKey(3));
    }

    // ---------- Null key handling ----------
    @Test
    void headMap_nullKey_inclusive_true_includesNull() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(null, "nullVal");
        intMap.put(2, "two");
        ConcurrentNavigableMap<Integer, String> head = intMap.headMap(null, true);
        assertTrue(head instanceof ConcurrentNavigableMapNullSafe);
        assertEquals(3, head.size());
        assertTrue(head.containsKey(1));
        assertTrue(head.containsKey(2));
        assertTrue(head.containsKey(null));
        assertEquals("nullVal", head.get(null));
    }

    @Test
    void headMap_nullKey_inclusive_false_excludesNull() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(null, "nullVal");
        intMap.put(2, "two");
        ConcurrentNavigableMap<Integer, String> head = intMap.headMap(null, false);
        assertTrue(head instanceof ConcurrentNavigableMapNullSafe);
        assertEquals(2, head.size());
        assertTrue(head.containsKey(1));
        assertTrue(head.containsKey(2));
        assertFalse(head.containsKey(null));
    }

    // ---------- Empty map ----------
    @Test
    void headMap_emptyMap_returnsEmpty() {
        ConcurrentNavigableMapNullSafe<Integer, String> empty = new ConcurrentNavigableMapNullSafe<>();
        ConcurrentNavigableMap<Integer, String> head = empty.headMap(5, true);
        assertTrue(head instanceof ConcurrentNavigableMapNullSafe);
        assertEquals(0, head.size());
    }

    @Test
    void headMap_emptyMap_inclusiveFalse_returnsEmpty() {
        ConcurrentNavigableMapNullSafe<Integer, String> empty = new ConcurrentNavigableMapNullSafe<>();
        ConcurrentNavigableMap<Integer, String> head = empty.headMap(5, false);
        assertTrue(head instanceof ConcurrentNavigableMapNullSafe);
        assertEquals(0, head.size());
    }

    // ---------- Boundary conditions ----------
    @Test
    void headMap_toKeySmallerThanAll_inclusiveTrue_empty() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        intMap.put(3, "three");
        ConcurrentNavigableMap<Integer, String> head = intMap.headMap(0, true);
        assertEquals(0, head.size());
    }

    @Test
    void headMap_toKeySmallerThanAll_inclusiveFalse_empty() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        intMap.put(3, "three");
        ConcurrentNavigableMap<Integer, String> head = intMap.headMap(0, false);
        assertEquals(0, head.size());
    }

    @Test
    void headMap_toKeyLargerThanAll_inclusiveTrue_fullMap() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        intMap.put(3, "three");
        ConcurrentNavigableMap<Integer, String> head = intMap.headMap(10, true);
        assertEquals(3, head.size());
        assertTrue(head.containsKey(1));
        assertTrue(head.containsKey(2));
        assertTrue(head.containsKey(3));
    }

    @Test
    void headMap_toKeyLargerThanAll_inclusiveFalse_fullMap() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        intMap.put(3, "three");
        ConcurrentNavigableMap<Integer, String> head = intMap.headMap(10, false);
        assertEquals(3, head.size());
        assertTrue(head.containsKey(1));
        assertTrue(head.containsKey(2));
        assertTrue(head.containsKey(3));
    }

    // ---------- Custom comparator (reverse order) ----------
    @Test
    void headMap_customComparator_reverseOrder_inclusiveTrue() throws Exception {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<Integer, String> revMap = createMapWithComparator(reverse);
        // In reverse order, headMap(2, true) should contain keys >=2 in natural order: 3 and 2
        ConcurrentNavigableMap<Integer, String> head = revMap.headMap(2, true);
        assertTrue(head instanceof ConcurrentNavigableMapNullSafe);
        assertEquals(2, head.size());
        // Verify ordering: descending (3 then 2)
        Iterator<Integer> it = head.keySet().iterator();
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(2), it.next());
    }

    @Test
    void headMap_customComparator_reverseOrder_inclusiveFalse() throws Exception {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<Integer, String> revMap = createMapWithComparator(reverse);
        // Exclusive: only key 3 should remain
        ConcurrentNavigableMap<Integer, String> head = revMap.headMap(2, false);
        assertTrue(head instanceof ConcurrentNavigableMapNullSafe);
        assertEquals(1, head.size());
        assertTrue(head.containsKey(3));
        assertFalse(head.containsKey(2));
    }

    // ---------- Mutation reflection ----------
    @Test
    void headMap_mutation_reflection_allowedAndDisallowed() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        intMap.put(3, "three");
        ConcurrentNavigableMap<Integer, String> head = intMap.headMap(3, true);
        // In‑range put
        head.put(2, "newTwo");
        assertEquals("newTwo", intMap.get(2));
        // Out‑of‑range put should throw IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> head.put(4, "four"));
    }

    // ---------- Incompatible key type ----------
    @Test
    void headMap_incompatibleKeyType_throwsClassCastException() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        assertThrows(ClassCastException.class, () -> intMap.headMap((Integer) (Object) "string", true));
    }

    @Test
    void headMap_incompatibleKeyTypeDouble_throwsClassCastException() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        assertThrows(ClassCastException.class, () -> intMap.headMap((Integer) (Object) Double.valueOf(2.5), false));
    }

    // ---------- Non‑comparable key with natural ordering ----------
    @Test
    void headMap_nonComparableKey_throwsClassCastException() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        Object nonComparable = new Object();
        assertThrows(ClassCastException.class, () -> intMap.headMap((Integer) (Object) nonComparable, true));
    }

    // ---------- Comparator rejects null ----------
    @Test
    void headMap_comparatorRejectsNull_throwsNullPointerException() throws Exception {
        // Comparator that does not handle null (will NPE)
        Comparator<Integer> noNulls = Comparator.comparingInt(Integer::intValue);
        ConcurrentNavigableMapNullSafe<Integer, String> mapWithBadComparator = createMapWithComparator(noNulls);
        mapWithBadComparator.put(null, "nullVal");
        assertThrows(NullPointerException.class, () -> mapWithBadComparator.headMap(null, true));
    }

    // ---------- Comparator throws runtime exception for specific key ----------
    @Test
    void headMap_comparatorThrowsIllegalArgumentException_propagates() throws Exception {
        Comparator<Integer> exploding = (a, b) -> {
            if (a != null && a.equals(5) || b != null && b.equals(5)) {
                throw new IllegalArgumentException("Disallowed key 5");
            }
            return Integer.compare(a, b);
        };
        ConcurrentNavigableMapNullSafe<Integer, String> map = createMapWithComparator(exploding);
        map.put(5, "five");
        map.put(6, "six");
        assertThrows(IllegalArgumentException.class, () -> map.headMap(5, false));
    }
}
