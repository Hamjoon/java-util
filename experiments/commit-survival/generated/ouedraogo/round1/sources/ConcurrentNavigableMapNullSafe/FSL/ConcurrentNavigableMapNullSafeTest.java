package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.ConcurrentNavigableMap;

/**
 * Comprehensive JUnit‑4 tests for {@link ConcurrentNavigableMapNullSafe}.
 *
 * The tests cover:
 * <ul>
 *   <li>basic put/get/remove including {@code null} keys and values</li>
 *   <li>ordering semantics (null keys last in ascending view, first in descending view)</li>
 *   <li>all navigational methods (lower/ floor/ ceiling/ higher, first/last entry, poll…)</li>
 *   <li>sub‑map / head‑map / tail‑map boundaries (inclusive / exclusive)</li>
 *   <li>keySet view – iteration, contains, remove, pollFirst / pollLast, descending iterator</li>
 *   <li>descendingMap view and its key ordering</li>
 *   <li>custom comparator handling</li>
 *   <li>entry wrapper behaviour (equals, hashCode, setValue with null handling)</li>
 * </ul>
 */
public class ConcurrentNavigableMapNullSafeTest {

    /** Helper to create a map with natural ordering. */
    private ConcurrentNavigableMapNullSafe<String, Integer> newMap() {
        return new ConcurrentNavigableMapNullSafe<>();
    }

    /** Helper to create a map with a custom comparator (reverse alphabetical order). */
    private ConcurrentNavigableMapNullSafe<String, Integer> newReverseMap() {
        Comparator<String> reverse = Comparator.reverseOrder();
        return new ConcurrentNavigableMapNullSafe<>(reverse);
    }

    @Test
    public void testPutGetRemoveWithNullKeyAndValue() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = newMap();

        // put normal entry
        assertNull(map.put("a", 1));
        // put null key
        assertNull(map.put(null, 99));
        // put null value
        assertNull(map.put("b", null));

        // retrieve
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(99), map.get(null));
        assertNull(map.get("b"));

        // containsKey / containsValue
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));

        // remove
        assertEquals(Integer.valueOf(99), map.remove(null));
        assertFalse(map.containsKey(null));

        // clear
        map.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testOrderingWithNullKeyAscending() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = newMap();
        map.put("a", 1);
        map.put("c", 3);
        map.put(null, 99);
        map.put("b", 2);

        // natural order: a, b, c, null
        List<String> keys = new ArrayList<>(map.keySet());
        assertThat(keys, contains("a", "b", "c", null));

        // firstKey / lastKey
        assertEquals("a", map.firstKey());
        assertEquals(null, map.lastKey());
    }

    @Test
    public void testOrderingWithNullKeyDescending() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = newMap();
        map.put("a", 1);
        map.put("c", 3);
        map.put(null, 99);
        map.put("b", 2);

        NavigableSet<String> descending = map.descendingKeySet();
        List<String> keys = new ArrayList<>(descending);
        // descending order: null, c, b, a
        assertThat(keys, contains(null, "c", "b", "a"));

        // descendingMap first/last key
        ConcurrentNavigableMap<String, Integer> descMap = map.descendingMap();
        assertEquals(null, descMap.firstKey());
        assertEquals("a", descMap.lastKey());
    }

    @Test
    public void testNavigationalMethods() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = newMap();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        map.put(null, 99);

        // lower / floor / ceiling / higher for existing keys
        assertEquals("a", map.lowerKey("b"));
        assertEquals("b", map.lowerKey("c"));
        assertNull(map.lowerKey("a")); // nothing lower than first

        assertEquals("b", map.higherKey("a"));
        assertEquals("c", map.higherKey("b"));
        assertNull(map.higherKey("c")); // nothing higher than last non‑null

        // floor/ceiling include the key itself
        assertEquals("b", map.floorKey("b"));
        assertEquals("b", map.ceilingKey("b"));

        // null key is considered last → floor of null is "c"
        assertEquals("c", map.floorKey(null));
        // lower of null is "c"
        assertEquals("c", map.lowerKey(null));
        // higher of null is null (no key after null)
        assertNull(map.higherKey(null));
        // ceiling of null is null itself
        assertNull(map.ceilingKey(null));
    }

    @Test
    public void testEntryViewsAndSetValue() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = newMap();
        map.put("x", 10);
        map.put(null, 0);

        // firstEntry should be "x"
        Map.Entry<String, Integer> first = map.firstEntry();
        assertEquals("x", first.getKey());
        assertEquals(Integer.valueOf(10), first.getValue());

        // lastEntry should be null key
        Map.Entry<String, Integer> last = map.lastEntry();
        assertNull(last.getKey());
        assertEquals(Integer.valueOf(0), last.getValue());

        // change the value via entry.setValue (including to null)
        Integer old = first.setValue(null);
        assertEquals(Integer.valueOf(10), old);
        assertNull(map.get("x"));

        // verify equals / hashCode contract of wrapper entry
        Map.Entry<String, Integer> copy = new AbstractMap.SimpleEntry<>("x", null);
        assertTrue(first.equals(copy));
        assertEquals(first.hashCode(), copy.hashCode());
    }

    @Test
    public void testPollFirstAndLastEntry() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = newMap();
        map.put("a", 1);
        map.put(null, 99);
        map.put("b", 2);

        Map.Entry<String, Integer> polledFirst = map.pollFirstEntry();
        assertEquals("a", polledFirst.getKey());
        assertEquals(Integer.valueOf(1), polledFirst.getValue());
        assertFalse(map.containsKey("a"));

        Map.Entry<String, Integer> polledLast = map.pollLastEntry();
        assertNull(polledLast.getKey()); // null key is last in ascending view
        assertEquals(Integer.valueOf(99), polledLast.getValue());
        assertFalse(map.containsKey(null));
    }

    @Test
    public void testSubMapInclusiveExclusive() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = newMap();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        map.put("d", 4);
        map.put(null, 99);

        // subMap from "b" (inclusive) to "d" (exclusive) → b, c
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("b", true, "d", false);
        assertEquals(2, sub.size());
        assertTrue(sub.containsKey("b"));
        assertTrue(sub.containsKey("c"));
        assertFalse(sub.containsKey("d"));
        assertFalse(sub.containsKey(null));

        // headMap up to "c" (exclusive) → a, b
        ConcurrentNavigableMap<String, Integer> head = map.headMap("c", false);
        assertEquals(2, head.size());
        assertTrue(head.containsKey("a"));
        assertTrue(head.containsKey("b"));
        assertFalse(head.containsKey("c"));

        // tailMap from null (inclusive) → only null key
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap(null, true);
        assertEquals(1, tail.size());
        assertTrue(tail.containsKey(null));
    }

    @Test
    public void testKeySetOperations() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = newMap();
        map.put("a", 1);
        map.put("b", 2);
        map.put(null, 99);

        NavigableSet<String> ks = map.navigableKeySet();

        // iterator order matches map order
        List<String> iterated = new ArrayList<>();
        for (String k : ks) iterated.add(k);
        assertThat(iterated, contains("a", "b", null));

        // contains (including null)
        assertTrue(ks.contains("a"));
        assertTrue(ks.contains(null));
        assertFalse(ks.contains("z"));

        // remove via keySet
        assertTrue(ks.remove("b"));
        assertFalse(map.containsKey("b"));
        assertEquals(2, ks.size());

        // pollFirst / pollLast
        assertEquals("a", ks.pollFirst());
        assertEquals(null, ks.pollLast());
        assertTrue(ks.isEmpty());
    }

    @Test
    public void testKeySetDescendingIterator() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = newMap();
        map.put("x", 1);
        map.put("y", 2);
        map.put(null, 99);

        NavigableSet<String> desc = map.descendingKeySet();
        Iterator<String> it = desc.iterator();
        List<String> order = new ArrayList<>();
        while (it.hasNext()) order.add(it.next());

        // Expected descending order: null, y, x
        assertThat(order, contains(null, "y", "x"));
    }

    @Test
    public void testKeySetSubSetViews() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = newMap();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        map.put("d", 4);
        map.put(null, 99);

        NavigableSet<String> ks = map.navigableKeySet();

        // subSet from "b" (inclusive) to null (exclusive) → b, c, d
        NavigableSet<String> sub = ks.subSet("b", true, null, false);
        assertEquals(3, sub.size());
        assertTrue(sub.containsAll(Arrays.asList("b", "c", "d")));

        // headSet up to "c" (exclusive) → a, b
        NavigableSet<String> head = ks.headSet("c", false);
        assertEquals(2, head.size());
        assertTrue(head.containsAll(Arrays.asList("a", "b")));

        // tailSet from "c" (inclusive) → c, d, null
        NavigableSet<String> tail = ks.tailSet("c", true);
        assertEquals(3, tail.size());
        assertTrue(tail.containsAll(Arrays.asList("c", "d", null)));
    }

    @Test
    public void testCustomComparatorPreserved() {
        ConcurrentNavigableMapNullSafe<String, Integer> revMap = newReverseMap();
        revMap.put("a", 1);
        revMap.put("c", 3);
        revMap.put("b", 2);
        revMap.put(null, 99);

        // reverse order: c, b, a, null (null still last)
        List<String> keys = new ArrayList<>(revMap.keySet());
        assertThat(keys, contains("c", "b", "a", null));

        // comparator() should return the original (reverse) comparator
        Comparator<? super String> comp = revMap.comparator();
        assertNotNull(comp);
        assertTrue(comp.compare("x", "y") > 0); // reverse: "x" > "y"
    }

    @Test
    public void testDescendingMapViewsRespectOriginalComparator() {
        ConcurrentNavigableMapNullSafe<String, Integer> revMap = newReverseMap();
        revMap.put("a", 1);
        revMap.put("b", 2);
        revMap.put(null, 99);

        // Ascending (reverse) order: b, a, null
        List<String> asc = new ArrayList<>(revMap.keySet());
        assertThat(asc, contains("b", "a", null));

        // Descending view should flip that order, but still keep null first
        NavigableSet<String> descKeys = revMap.descendingKeySet();
        List<String> desc = new ArrayList<>(descKeys);
        assertThat(desc, contains(null, "a", "b"));
    }

    @Test
    public void testComparatorReturnedIsOriginalEvenWhenNull() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = newMap();
        assertNull(map.comparator()); // natural ordering → null comparator
    }

    @Test
    public void testEntrySetBasicOperations() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = newMap();
        map.put("k1", 10);
        map.put(null, 0);

        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        assertEquals(2, entrySet.size());

        // Find entry with null key
        Map.Entry<String, Integer> nullEntry = null;
        for (Map.Entry<String, Integer> e : entrySet) {
            if (e.getKey() == null) {
                nullEntry = e;
                break;
            }
        }
        assertNotNull(nullEntry);
        assertEquals(Integer.valueOf(0), nullEntry.getValue());

        // Remove via entrySet iterator
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if ("k1".equals(e.getKey())) {
                it.remove();
            }
        }
        assertFalse(map.containsKey("k1"));
        assertEquals(1, map.size());
    }
}
