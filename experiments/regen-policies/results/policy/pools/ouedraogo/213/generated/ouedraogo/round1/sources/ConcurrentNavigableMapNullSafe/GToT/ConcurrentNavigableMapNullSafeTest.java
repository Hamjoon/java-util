package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.*;

public class ConcurrentNavigableMapNullSafeTest {

    /* ----------------------------------------------------------------------
     * Helper methods
     * ---------------------------------------------------------------------- */
    private ConcurrentNavigableMapNullSafe<String, String> createMap() {
        return new ConcurrentNavigableMapNullSafe<>();
    }

    private ConcurrentNavigableMapNullSafe<String, String> createMap(Comparator<? super String> comp) {
        return new ConcurrentNavigableMapNullSafe<>(comp);
    }

    /* ----------------------------------------------------------------------
     * Basic put / get / size / clear behaviour, including null keys / values
     * ---------------------------------------------------------------------- */
    @Test
    public void testPutAndGetWithNullKeyAndValue() {
        ConcurrentNavigableMapNullSafe<String, String> map = createMap();

        // null key with a non‑null value
        map.put(null, "nullKeyValue");
        assertEquals("nullKeyValue", map.get(null));

        // non‑null key with a null value
        map.put("key1", null);
        assertNull(map.get("key1"));

        // normal entry
        map.put("key2", "value2");
        assertEquals("value2", map.get("key2"));

        // size should reflect three entries
        assertEquals(3, map.size());

        // remove null key
        assertEquals("nullKeyValue", map.remove(null));
        assertNull(map.get(null));
        assertEquals(2, map.size());

        // clear
        map.clear();
        assertTrue(map.isEmpty());
    }

    /* ----------------------------------------------------------------------
     * Ordering – null keys are considered last in the natural (ascending) view
     * ---------------------------------------------------------------------- */
    @Test
    public void testOrderingWithNullKey() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createMap();

        map.put("a", 1);
        map.put("c", 3);
        map.put(null, 0);
        map.put("b", 2);

        // Ascending key set – null should be last
        NavigableSet<String> asc = map.navigableKeySet();
        Iterator<String> it = asc.iterator();
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertEquals("c", it.next());
        assertNull(it.next());

        // firstKey / lastKey
        assertEquals("a", map.firstKey());
        assertNull(map.lastKey());

        // Descending key set – null should be first
        NavigableSet<String> desc = map.descendingKeySet();
        Iterator<String> dit = desc.iterator();
        assertNull(dit.next());
        assertEquals("c", dit.next());
        assertEquals("b", dit.next());
        assertEquals("a", dit.next());
    }

    /* ----------------------------------------------------------------------
     * Navigational methods with null and non‑null keys
     * ---------------------------------------------------------------------- */
    @Test
    public void testNavigationalMethods() {
        ConcurrentNavigableMapNullSafe<String, String> map = createMap();

        map.put("a", "A");
        map.put("c", "C");
        map.put(null, "NULL");
        map.put("e", "E");

        // lowerKey – returns greatest key < given key
        assertEquals("a", map.lowerKey("c"));
        assertNull(map.lowerKey("a")); // nothing lower than first
        assertEquals("e", map.lowerKey(null)); // null is considered greatest, so lower is "e"

        // floorKey – greatest ≤ key
        assertEquals("c", map.floorKey("c"));
        assertEquals("a", map.floorKey("b"));
        assertNull(map.floorKey(null)); // null is last, floor is itself (null)

        // ceilingKey – least ≥ key
        assertEquals("c", map.ceilingKey("c"));
        assertEquals("c", map.ceilingKey("b"));
        assertNull(map.ceilingKey(null)); // null is greatest, ceiling is itself

        // higherKey – least > key
        assertEquals("e", map.higherKey("c"));
        assertNull(map.higherKey("e"));
        assertNull(map.higherKey(null)); // nothing higher than null
    }

    /* ----------------------------------------------------------------------
     * First / last entry and poll operations
     * ---------------------------------------------------------------------- */
    @Test
    public void testFirstLastAndPollEntries() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createMap();

        map.put("x", 24);
        map.put("y", 25);
        map.put(null, 0);
        map.put("z", 26);

        // firstEntry should be "x"
        Map.Entry<String, Integer> first = map.firstEntry();
        assertEquals("x", first.getKey());
        assertEquals(Integer.valueOf(24), first.getValue());

        // lastEntry should be null key
        Map.Entry<String, Integer> last = map.lastEntry();
        assertNull(last.getKey());
        assertEquals(Integer.valueOf(0), last.getValue());

        // pollFirstEntry removes "x"
        Map.Entry<String, Integer> polledFirst = map.pollFirstEntry();
        assertEquals("x", polledFirst.getKey());
        assertEquals(Integer.valueOf(24), polledFirst.getValue());
        assertFalse(map.containsKey("x"));

        // pollLastEntry removes null key
        Map.Entry<String, Integer> polledLast = map.pollLastEntry();
        assertNull(polledLast.getKey());
        assertEquals(Integer.valueOf(0), polledLast.getValue());
        assertFalse(map.containsKey(null));

        // after polling, remaining keys are "y" and "z"
        assertEquals(2, map.size());
        assertEquals("y", map.firstKey());
        assertEquals("z", map.lastKey());
    }

    /* ----------------------------------------------------------------------
     * SubMap / HeadMap / TailMap with null boundaries
     * ---------------------------------------------------------------------- */
    @Test
    public void testSubMapsWithNullBoundaries() {
        ConcurrentNavigableMapNullSafe<String, String> map = createMap();

        map.put("a", "A");
        map.put("c", "C");
        map.put("e", "E");
        map.put(null, "NULL");

        // subMap from "b" (inclusive) to null (exclusive) should contain "c" and "e"
        ConcurrentNavigableMap<String, String> sub = map.subMap("b", true, null, false);
        assertEquals(2, sub.size());
        assertTrue(sub.containsKey("c"));
        assertTrue(sub.containsKey("e"));
        assertFalse(sub.containsKey("a"));
        assertFalse(sub.containsKey(null));

        // headMap up to null (inclusive) should contain all entries
        ConcurrentNavigableMap<String, String> head = map.headMap(null, true);
        assertEquals(4, head.size());
        assertTrue(head.containsKey(null));

        // tailMap from null (inclusive) should contain only null key
        ConcurrentNavigableMap<String, String> tail = map.tailMap(null, true);
        assertEquals(1, tail.size());
        assertTrue(tail.containsKey(null));
    }

    /* ----------------------------------------------------------------------
     * Descending map view – ordering reversed, null key becomes first
     * ---------------------------------------------------------------------- */
    @Test
    public void testDescendingMapView() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createMap();

        map.put("a", 1);
        map.put("b", 2);
        map.put(null, 0);
        map.put("c", 3);

        ConcurrentNavigableMap<String, Integer> desc = map.descendingMap();

        // In descending view, firstKey should be null (greatest in original)
        assertNull(desc.firstKey());
        // lastKey should be "a"
        assertEquals("a", desc.lastKey());

        // descendingKeySet iterator order
        Iterator<String> it = desc.navigableKeySet().iterator();
        assertNull(it.next());
        assertEquals("c", it.next());
        assertEquals("b", it.next());
        assertEquals("a", it.next());
    }

    /* ----------------------------------------------------------------------
     * Custom comparator – ensure comparator is preserved and ordering obeyed
     * ---------------------------------------------------------------------- */
    @Test
    public void testCustomComparator() {
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<String, String> map = createMap(reverse);

        map.put("a", "A");
        map.put("c", "C");
        map.put("b", "B");
        map.put(null, "NULL");

        // With reverse comparator, firstKey should be "c" (largest in natural order)
        assertEquals("c", map.firstKey());
        // lastKey should be null (still considered greatest after comparator handling)
        assertNull(map.lastKey());

        // Verify comparator returned by map.comparator()
        assertSame(reverse, map.comparator());

        // Ascending key set (according to reverse comparator) should be c, b, a, null
        Iterator<String> it = map.navigableKeySet().iterator();
        assertEquals("c", it.next());
        assertEquals("b", it.next());
        assertEquals("a", it.next());
        assertNull(it.next());
    }

    /* ----------------------------------------------------------------------
     * KeyNavigableSet behaviours – contains, remove, iterator remove, clear,
     * and navigational shortcuts (lower, floor, ceiling, higher, pollFirst,
     * pollLast)
     * ---------------------------------------------------------------------- */
    @Test
    public void testKeyNavigableSetOperations() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createMap();

        map.put("alpha", 1);
        map.put("beta", 2);
        map.put(null, 0);
        map.put("gamma", 3);

        NavigableSet<String> keySet = map.navigableKeySet();

        // contains
        assertTrue(keySet.contains("beta"));
        assertTrue(keySet.contains(null));
        assertFalse(keySet.contains("delta"));

        // lower / floor / ceiling / higher
        assertEquals("alpha", keySet.lower("beta"));
        assertEquals("beta", keySet.floor("beta"));
        assertEquals("beta", keySet.ceiling("beta"));
        assertEquals("gamma", keySet.higher("beta"));
        // null is considered highest, so lower(null) should be "gamma"
        assertEquals("gamma", keySet.lower(null));
        assertEquals(null, keySet.ceiling(null));

        // pollFirst removes "alpha"
        assertEquals("alpha", keySet.pollFirst());
        assertFalse(map.containsKey("alpha"));
        // pollLast removes null key
        assertNull(keySet.pollLast());
        assertFalse(map.containsKey(null));

        // iterator remove – remove "beta" via iterator
        Iterator<String> it = keySet.iterator();
        while (it.hasNext()) {
            String k = it.next();
            if ("beta".equals(k)) {
                it.remove();
            }
        }
        assertFalse(map.containsKey("beta"));
        assertEquals(1, map.size()); // only "gamma" remains

        // clear
        keySet.clear();
        assertTrue(map.isEmpty());
    }

    /* ----------------------------------------------------------------------
     * Edge case – operations on an empty map return null / empty collections
     * ---------------------------------------------------------------------- */
    @Test
    public void testEmptyMapEdgeCases() {
        ConcurrentNavigableMapNullSafe<String, String> map = createMap();

        assertNull(map.firstEntry());
        assertNull(map.lastEntry());
        assertNull(map.firstKey());
        assertNull(map.lastKey());

        assertTrue(map.navigableKeySet().isEmpty());
        assertTrue(map.descendingKeySet().isEmpty());

        assertNull(map.lowerKey("any"));
        assertNull(map.floorKey("any"));
        assertNull(map.ceilingKey("any"));
        assertNull(map.higherKey("any"));
    }

    /* ----------------------------------------------------------------------
     * Ensure that putAll correctly copies entries, preserving null keys/values
     * ---------------------------------------------------------------------- */
    @Test
    public void testPutAllPreservesNulls() {
        ConcurrentNavigableMapNullSafe<String, String> src = createMap();
        src.put("k1", "v1");
        src.put(null, "nullValue");
        src.put("k2", null);

        ConcurrentNavigableMapNullSafe<String, String> dst = createMap();
        dst.putAll(src);

        assertEquals(3, dst.size());
        assertEquals("v1", dst.get("k1"));
        assertEquals("nullValue", dst.get(null));
        assertNull(dst.get("k2"));
    }
}
