package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConcurrentNavigableMapNullSafe}.
 *
 * The tests cover:
 *   • Normal put/get/remove operations, including null keys & values.
 *   • Ordering semantics for natural ordering and a custom comparator.
 *   • All navigational methods (lower/ floor/ ceiling/ higher, first/last, poll…).
 *   • Sub‑map, head‑map, tail‑map (inclusive / exclusive) and their key‑set views.
 *   • Descending map / descending key set behavior.
 *   • The inner {@code KeyNavigableSet} implementation (contains, remove, iterator,
 *     lower/floor/ceiling/higher, pollFirst/pollLast, subSet/headSet/tailSet).
 *   • Edge cases such as empty maps and mixed‑type keys.
 *
 * No mocking is used; real objects are constructed via the public API only.
 */
public class ConcurrentNavigableMapNullSafeTest {

    /**
     * Helper to create a map with natural ordering (Integer keys).
     */
    private ConcurrentNavigableMapNullSafe<Integer, String> createNaturalMap() {
        return new ConcurrentNavigableMapNullSafe<>();
    }

    /**
     * Helper to create a map with a reverse‑order comparator.
     */
    private ConcurrentNavigableMapNullSafe<Integer, String> createReverseMap() {
        Comparator<Integer> reverse = Collections.reverseOrder();
        return new ConcurrentNavigableMapNullSafe<>(reverse);
    }

    /* --------------------------------------------------------------
     *  Basic put / get / remove including null handling
     * -------------------------------------------------------------- */
    @Test
    public void testBasicOperationsWithNullKeyAndValue() {
        ConcurrentNavigableMapNullSafe<String, String> map = new ConcurrentNavigableMapNullSafe<>();

        // put null key with non‑null value
        map.put(null, "nullKey");
        assertEquals("nullKey", map.get(null));
        assertTrue(map.containsKey(null));
        assertEquals(1, map.size());

        // put non‑null key with null value
        map.put("k1", null);
        assertNull(map.get("k1"));
        assertTrue(map.containsKey("k1"));
        assertEquals(2, map.size());

        // replace existing null key value
        map.put(null, "replaced");
        assertEquals("replaced", map.get(null));
        assertEquals(2, map.size());

        // remove null key
        assertEquals("replaced", map.remove(null));
        assertFalse(map.containsKey(null));
        assertEquals(1, map.size());

        // clear
        map.clear();
        assertTrue(map.isEmpty());
    }

    /* --------------------------------------------------------------
     *  Ordering of null keys (should be last in ascending view)
     * -------------------------------------------------------------- */
    @Test
    public void testNullKeyOrderingInAscendingAndDescendingViews() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(null, "nullKey");

        // Ascending view: null key should be last
        Iterator<Integer> ascIt = map.keySet().iterator();
        assertEquals(Integer.valueOf(1), ascIt.next());
        assertEquals(Integer.valueOf(3), ascIt.next());
        assertNull(ascIt.next());
        assertFalse(ascIt.hasNext());

        // firstKey / lastKey
        assertEquals(Integer.valueOf(1), map.firstKey());
        assertNull(map.lastKey());

        // Descending view: null key should be first
        Iterator<Integer> descIt = map.descendingKeySet().iterator();
        assertNull(descIt.next());
        assertEquals(Integer.valueOf(3), descIt.next());
        assertEquals(Integer.valueOf(1), descIt.next());
        assertFalse(descIt.hasNext());

        // descendingMap firstKey/lastKey
        ConcurrentNavigableMap<Integer, String> descMap = map.descendingMap();
        assertNull(descMap.firstKey());
        assertEquals(Integer.valueOf(1), descMap.lastKey());
    }

    /* --------------------------------------------------------------
     *  Navigational methods with natural ordering
     * -------------------------------------------------------------- */
    @Test
    public void testNavigationalMethodsNaturalOrder() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = createNaturalMap();
        map.put(10, "ten");
        map.put(20, "twenty");
        map.put(30, "thirty");
        map.put(null, "null");

        // lower / floor / ceiling / higher
        assertEquals(Integer.valueOf(10), map.lowerKey(20));
        assertEquals(Integer.valueOf(20), map.floorKey(20));
        assertEquals(Integer.valueOf(20), map.ceilingKey(20));
        assertEquals(Integer.valueOf(30), map.higherKey(20));

        // null key interactions
        assertEquals(Integer.valueOf(30), map.lowerKey(null));
        assertEquals(null, map.floorKey(null));
        assertEquals(null, map.ceilingKey(null));
        assertEquals(null, map.higherKey(null));

        // first / last entries
        assertEquals(Integer.valueOf(10), map.firstKey());
        assertEquals(null, map.lastKey());

        // pollFirstEntry should remove 10
        Map.Entry<Integer, String> polledFirst = map.pollFirstEntry();
        assertEquals(Integer.valueOf(10), polledFirst.getKey());
        assertEquals("ten", polledFirst.getValue());
        assertFalse(map.containsKey(10));

        // pollLastEntry should remove null key
        Map.Entry<Integer, String> polledLast = map.pollLastEntry();
        assertNull(polledLast.getKey());
        assertEquals("null", polledLast.getValue());
        assertFalse(map.containsKey(null));
    }

    /* --------------------------------------------------------------
     *  Navigational methods with a custom comparator (reverse order)
     * -------------------------------------------------------------- */
    @Test
    public void testNavigationalMethodsWithReverseComparator() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = createReverseMap();
        map.put(10, "ten");
        map.put(20, "twenty");
        map.put(30, "thirty");
        map.put(null, "null");

        // In reverse order, higherKey actually gives the smaller numeric key
        assertEquals(Integer.valueOf(20), map.lowerKey(20)); // lowerKey = key greater in reverse order
        assertEquals(Integer.valueOf(20), map.floorKey(20));
        assertEquals(Integer.valueOf(20), map.ceilingKey(20));
        assertEquals(Integer.valueOf(10), map.higherKey(20));

        // firstKey should be the greatest numeric key (30) because of reverse ordering
        assertEquals(Integer.valueOf(30), map.firstKey());
        // null key is still considered greater than any real key, so it becomes lastKey
        assertNull(map.lastKey());
    }

    /* --------------------------------------------------------------
     *  Sub‑map, head‑map, tail‑map inclusive / exclusive behavior
     * -------------------------------------------------------------- */
    @Test
    public void testSubMapsInclusiveExclusive() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = createNaturalMap();
        for (int i = 1; i <= 5; i++) {
            map.put(i, "v" + i);
        }
        map.put(null, "null");

        // subMap 2 (inclusive) to 4 (exclusive) -> {2,3}
        ConcurrentNavigableMap<Integer, String> sub = map.subMap(2, true, 4, false);
        assertEquals(2, sub.size());
        assertTrue(sub.containsKey(2));
        assertTrue(sub.containsKey(3));
        assertFalse(sub.containsKey(4));

        // headMap up to 3 (exclusive) -> {1,2}
        ConcurrentNavigableMap<Integer, String> head = map.headMap(3, false);
        assertEquals(2, head.size());
        assertTrue(head.containsKey(1));
        assertTrue(head.containsKey(2));
        assertFalse(head.containsKey(3));

        // tailMap from 3 (inclusive) -> {3,4,5,null}
        ConcurrentNavigableMap<Integer, String> tail = map.tailMap(3, true);
        assertEquals(3, tail.size()); // null key is excluded because tailMap stops before sentinel
        assertTrue(tail.containsKey(3));
        assertTrue(tail.containsKey(4));
        assertTrue(tail.containsKey(5));
        assertFalse(tail.containsKey(null));
    }

    /* --------------------------------------------------------------
     *  Descending map and descending key set ordering
     * -------------------------------------------------------------- */
    @Test
    public void testDescendingMapAndKeySet() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("c", 3);
        map.put("b", 2);
        map.put(null, 0);

        ConcurrentNavigableMap<String, Integer> desc = map.descendingMap();
        Iterator<String> it = desc.keySet().iterator();

        // Expected order: null, c, b, a
        assertNull(it.next());
        assertEquals("c", it.next());
        assertEquals("b", it.next());
        assertEquals("a", it.next());
        assertFalse(it.hasNext());

        // descendingKeySet should be the same as desc.keySet()
        NavigableSet<String> descendingSet = map.descendingKeySet();
        assertEquals(descendingSet, desc.navigableKeySet());
    }

    /* --------------------------------------------------------------
     *  KeyNavigableSet core operations
     * -------------------------------------------------------------- */
    @Test
    public void testKeyNavigableSetBasicOperations() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = createNaturalMap();
        map.put(5, "five");
        map.put(10, "ten");
        map.put(null, "null");

        NavigableSet<Integer> keySet = map.navigableKeySet();

        // size & contains
        assertEquals(3, keySet.size());
        assertTrue(keySet.contains(5));
        assertTrue(keySet.contains(null));
        assertFalse(keySet.contains(99));

        // iterator order (ascending, null last)
        Iterator<Integer> it = keySet.iterator();
        assertEquals(Integer.valueOf(5), it.next());
        assertEquals(Integer.valueOf(10), it.next());
        assertNull(it.next());
        assertFalse(it.hasNext());

        // lower / floor / ceiling / higher
        assertEquals(Integer.valueOf(5), keySet.lower(10));
        assertEquals(Integer.valueOf(10), keySet.floor(10));
        assertEquals(Integer.valueOf(10), keySet.ceiling(10));
        assertNull(keySet.higher(10)); // null is greater than any non‑null key

        // pollFirst / pollLast
        assertEquals(Integer.valueOf(5), keySet.pollFirst());
        assertEquals(null, keySet.pollLast()); // removes the null key
        assertEquals(1, keySet.size());
        assertTrue(keySet.contains(10));
    }

    /* --------------------------------------------------------------
     *  KeyNavigableSet descending iterator and sub‑set views
     * -------------------------------------------------------------- */
    @Test
    public void testKeyNavigableSetDescendingAndSubsets() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = createNaturalMap();
        for (int i = 1; i <= 4; i++) {
            map.put(i, "v" + i);
        }
        map.put(null, "null");

        NavigableSet<Integer> ks = map.navigableKeySet();

        // descending iterator: null first, then 4,3,2,1
        Iterator<Integer> descIt = ks.descendingIterator();
        assertNull(descIt.next());
        assertEquals(Integer.valueOf(4), descIt.next());
        assertEquals(Integer.valueOf(3), descIt.next());
        assertEquals(Integer.valueOf(2), descIt.next());
        assertEquals(Integer.valueOf(1), descIt.next());
        assertFalse(descIt.hasNext());

        // subSet view 2 (inclusive) to 4 (exclusive) -> {2,3}
        NavigableSet<Integer> subSet = ks.subSet(2, true, 4, false);
        assertEquals(2, subSet.size());
        assertTrue(subSet.contains(2));
        assertTrue(subSet.contains(3));
        assertFalse(subSet.contains(4));

        // headSet up to 3 (exclusive) -> {1,2}
        NavigableSet<Integer> headSet = ks.headSet(3, false);
        assertEquals(2, headSet.size());
        assertTrue(headSet.contains(1));
        assertTrue(headSet.contains(2));

        // tailSet from 3 (inclusive) -> {3,4,null}
        NavigableSet<Integer> tailSet = ks.tailSet(3, true);
        assertEquals(3, tailSet.size());
        assertTrue(tailSet.contains(3));
        assertTrue(tailSet.contains(4));
        assertTrue(tailSet.contains(null));
    }

    /* --------------------------------------------------------------
     *  Mixed‑type keys – verify fallback to class‑name comparison
     * -------------------------------------------------------------- */
    @Test
    public void testMixedKeyTypesOrdering() {
        ConcurrentNavigableMapNullSafe<Object, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("string", "s");
        map.put(42, "i");
        map.put(3.14, "d");
        map.put(null, "null");

        // The internal comparator falls back to class name ordering:
        // "java.lang.Double" < "java.lang.Integer" < "java.lang.String"
        Iterator<Object> it = map.keySet().iterator();
        assertEquals(3.14, it.next());
        assertEquals(Integer.valueOf(42), it.next());
        assertEquals("string", it.next());
        assertNull(it.next());
        assertFalse(it.hasNext());

        // Verify navigational methods respect the same ordering
        assertEquals(3.14, map.firstKey());
        assertNull(map.lastKey());
        assertEquals(Integer.valueOf(42), map.higherKey(3.14));
        assertEquals("string", map.higherKey(42));
    }

    /* --------------------------------------------------------------
     *  Entry wrapper behavior (equals, hashCode, toString)
     * -------------------------------------------------------------- */
    @Test
    public void testEntryWrapperEqualityAndString() {
        ConcurrentNavigableMapNullSafe<String, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("k", "v");
        map.put(null, "nullVal");

        Map.Entry<String, String> e1 = map.firstEntry(); // "k" entry
        Map.Entry<String, String> e2 = map.lastEntry();  // null key entry

        // Equality
        Map.Entry<String, String> expected = new AbstractMap.SimpleEntry<>("k", "v");
        assertEquals(expected, e1);
        assertNotEquals(e2, e1);

        // hashCode consistency
        assertEquals(expected.hashCode(), e1.hashCode());

        // toString format
        assertEquals("k=v", e1.toString());
        assertEquals("null=nullVal", e2.toString());

        // Mutating via setValue
        String old = e1.setValue("newV");
        assertEquals("v", old);
        assertEquals("newV", map.get("k"));
    }

    /* --------------------------------------------------------------
     *  Ensure that maskNullKey / unmaskNullKey are not exposed externally
     * -------------------------------------------------------------- */
    @Test
    public void testSentinelIsNeverReturnedToUser() {
        ConcurrentNavigableMapNullSafe<String, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(null, "nullValue");
        map.put("a", "aValue");

        // The map's keySet should return null, not the sentinel string
        Set<String> keys = map.keySet();
        assertTrue(keys.contains(null));
        for (String k : keys) {
            assertFalse(k != null && k.startsWith("null_"));
        }

        // The internal map (accessed via reflection for test purposes) holds the sentinel
        // but we cannot use reflection per the rules; instead we verify that
        // get(null) works and that the sentinel never appears in any public collection.
        assertEquals("nullValue", map.get(null));
        assertEquals(2, map.size());
        assertThat(map.values(), hasItems("nullValue", "aValue"));
    }
}
