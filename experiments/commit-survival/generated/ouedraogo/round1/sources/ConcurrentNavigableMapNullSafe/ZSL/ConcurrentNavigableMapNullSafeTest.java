package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class ConcurrentNavigableMapNullSafeTest {

    /** Helper to create a map with given entries (including nulls). */
    private ConcurrentNavigableMapNullSafe<String, Integer> createMap(Object... keyValues) {
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            @SuppressWarnings("unchecked")
            String k = (String) keyValues[i];
            @SuppressWarnings("unchecked")
            Integer v = (Integer) keyValues[i + 1];
            map.put(k, v);
        }
        return map;
    }

    @Test
    public void testPutAndGetWithNullKeyAndValue() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        assertNull(map.put(null, null));
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));
        assertNull(map.get(null));
        assertEquals(1, map.size());

        // replace null key with a non‑null value
        assertNull(map.put(null, 42));
        assertEquals(Integer.valueOf(42), map.get(null));
        assertEquals(Integer.valueOf(42), map.remove(null));
        assertFalse(map.containsKey(null));
        assertTrue(map.isEmpty());
    }

    @Test
    public void testOrderingWithNullKey() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createMap("a", 1, "b", 2, null, 3);
        // Ascending keySet: null should be last
        Iterator<String> ascIter = map.navigableKeySet().iterator();
        assertEquals("a", ascIter.next());
        assertEquals("b", ascIter.next());
        assertNull(ascIter.next());
        assertFalse(ascIter.hasNext());

        // Descending keySet: null should be first
        Iterator<String> descIter = map.descendingKeySet().iterator();
        assertNull(descIter.next());
        assertEquals("b", descIter.next());
        assertEquals("a", descIter.next());
        assertFalse(descIter.hasNext());

        // firstKey / lastKey
        assertEquals("a", map.firstKey());
        assertNull(map.lastKey());
    }

    @Test
    public void testNavigationalMethodsWithNullKey() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createMap("a", 1, "b", 2, null, 3);

        // lowerKey(null) should be the greatest non‑null key ("b")
        assertEquals("b", map.lowerKey(null));
        // floorKey(null) should be null itself (since null is present)
        assertNull(map.floorKey(null));
        // ceilingKey(null) should be null itself
        assertNull(map.ceilingKey(null));
        // higherKey(null) should be null because null is the greatest
        assertNull(map.higherKey(null));

        // lowerEntry("b") -> entry for "a"
        Map.Entry<String, Integer> lower = map.lowerEntry("b");
        assertNotNull(lower);
        assertEquals("a", lower.getKey());
        assertEquals(Integer.valueOf(1), lower.getValue());

        // floorEntry(null) should be the entry for null
        Map.Entry<String, Integer> floorNull = map.floorEntry(null);
        assertNotNull(floorNull);
        assertNull(floorNull.getKey());
        assertEquals(Integer.valueOf(3), floorNull.getValue());

        // higherEntry("b") should be entry for null
        Map.Entry<String, Integer> higher = map.higherEntry("b");
        assertNotNull(higher);
        assertNull(higher.getKey());
        assertEquals(Integer.valueOf(3), higher.getValue());
    }

    @Test
    public void testFirstLastEntryAndPolling() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createMap("a", 1, "b", 2, null, 3);

        // firstEntry should be "a"
        Map.Entry<String, Integer> first = map.firstEntry();
        assertEquals("a", first.getKey());
        assertEquals(Integer.valueOf(1), first.getValue());

        // lastEntry should be null key
        Map.Entry<String, Integer> last = map.lastEntry();
        assertNull(last.getKey());
        assertEquals(Integer.valueOf(3), last.getValue());

        // pollFirstEntry removes "a"
        Map.Entry<String, Integer> polledFirst = map.pollFirstEntry();
        assertEquals("a", polledFirst.getKey());
        assertFalse(map.containsKey("a"));
        assertEquals(2, map.size());

        // pollLastEntry removes null key
        Map.Entry<String, Integer> polledLast = map.pollLastEntry();
        assertNull(polledLast.getKey());
        assertFalse(map.containsKey(null));
        assertEquals(1, map.size());

        // remaining key should be "b"
        assertTrue(map.containsKey("b"));
        assertEquals(Integer.valueOf(2), map.get("b"));
    }

    @Test
    public void testSubMapExcludesNullWhenOutOfRange() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createMap("a", 1, "b", 2, "c", 3, null, 4);

        // subMap from "a" (inclusive) to "c" (exclusive) should contain a and b only
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("a", true, "c", false);
        assertEquals(2, sub.size());
        assertTrue(sub.containsKey("a"));
        assertTrue(sub.containsKey("b"));
        assertFalse(sub.containsKey("c"));
        assertFalse(sub.containsKey(null));

        // headMap up to null (exclusive) should contain all non‑null keys
        ConcurrentNavigableMap<String, Integer> head = map.headMap(null, false);
        assertEquals(3, head.size());
        assertTrue(head.containsKey("a"));
        assertTrue(head.containsKey("b"));
        assertTrue(head.containsKey("c"));
        assertFalse(head.containsKey(null));

        // tailMap from null (inclusive) should contain only null key
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap(null, true);
        assertEquals(1, tail.size());
        assertTrue(tail.containsKey(null));
    }

    @Test
    public void testDescendingMapKeySetBehavior() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createMap("x", 10, "y", 20, null, 30);
        ConcurrentNavigableMap<String, Integer> descending = map.descendingMap();

        // descending map should see null as first key
        Iterator<String> it = descending.navigableKeySet().iterator();
        assertNull(it.next());
        assertEquals("y", it.next());
        assertEquals("x", it.next());
        assertFalse(it.hasNext());

        // descendingMap should preserve navigational methods (e.g., lowerKey)
        assertEquals("y", descending.lowerKey(null)); // lower than null is "y"
        assertEquals("x", descending.lowerKey("y")); // lower than "y" is "x"
    }

    @Test
    public void testKeyNavigableSetOperations() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createMap("a", 1, "b", 2, null, 3);
        NavigableSet<String> keySet = map.navigableKeySet();

        // contains
        assertTrue(keySet.contains("a"));
        assertTrue(keySet.contains(null));
        assertFalse(keySet.contains("c"));

        // lower/floor/ceiling/higher
        assertEquals("a", keySet.lower("b"));
        assertEquals("b", keySet.floor("b"));
        assertEquals("b", keySet.ceiling("b"));
        assertEquals(null, keySet.higher("b")); // higher than "b" is null

        // pollFirst removes "a"
        assertEquals("a", keySet.pollFirst());
        assertFalse(map.containsKey("a"));
        assertEquals(2, map.size());

        // pollLast removes null
        assertNull(keySet.pollLast());
        assertFalse(map.containsKey(null));
        assertEquals(1, map.size());

        // after removals, remaining key is "b"
        assertTrue(keySet.contains("b"));
        assertEquals("b", keySet.first());
        assertEquals("b", keySet.last());
    }

    @Test
    public void testComparatorPreservedWhenProvided() {
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>(reverse);
        map.put("a", 1);
        map.put("b", 2);
        map.put(null, 3);

        // The map's comparator should be the same instance we passed
        assertSame(reverse, map.comparator());

        // With reverse order, ascending keySet should be "b", "a", null
        Iterator<String> asc = map.navigableKeySet().iterator();
        assertEquals("b", asc.next());
        assertEquals("a", asc.next());
        assertNull(asc.next());

        // descendingKeySet should be null, "a", "b"
        Iterator<String> desc = map.descendingKeySet().iterator();
        assertNull(desc.next());
        assertEquals("a", desc.next());
        assertEquals("b", desc.next());
    }

    @Test
    public void testSizeAndIsEmptyBehavior() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        map.put("k1", 100);
        assertFalse(map.isEmpty());
        assertEquals(1, map.size());

        map.put(null, null);
        assertEquals(2, map.size());

        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testEntrySetAndValuesViews() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createMap("a", 1, null, 2);
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        assertEquals(2, entrySet.size());

        // Verify that entrySet contains expected entries (order not guaranteed)
        boolean foundA = false, foundNull = false;
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("a".equals(e.getKey())) {
                foundA = true;
                assertEquals(Integer.valueOf(1), e.getValue());
            } else if (e.getKey() == null) {
                foundNull = true;
                assertEquals(Integer.valueOf(2), e.getValue());
            }
        }
        assertTrue(foundA);
        assertTrue(foundNull);

        Collection<Integer> values = map.values();
        assertThat(values, containsInAnyOrder(1, 2));
    }

    @Test
    public void testKeySetSubSetOperations() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createMap("a", 1, "b", 2, "c", 3, null, 4);
        NavigableSet<String> keySet = map.navigableKeySet();

        // subSet from "a" (inclusive) to "c" (exclusive)
        NavigableSet<String> sub = keySet.subSet("a", true, "c", false);
        assertEquals(2, sub.size());
        assertTrue(sub.contains("a"));
        assertTrue(sub.contains("b"));
        assertFalse(sub.contains("c"));
        assertFalse(sub.contains(null));

        // headSet up to "b" (exclusive)
        NavigableSet<String> head = keySet.headSet("b", false);
        assertEquals(1, head.size());
        assertTrue(head.contains("a"));
        assertFalse(head.contains("b"));

        // tailSet from "b" (inclusive)
        NavigableSet<String> tail = keySet.tailSet("b", true);
        assertEquals(3, tail.size());
        assertTrue(tail.contains("b"));
        assertTrue(tail.contains("c"));
        assertTrue(tail.contains(null));
    }
}
