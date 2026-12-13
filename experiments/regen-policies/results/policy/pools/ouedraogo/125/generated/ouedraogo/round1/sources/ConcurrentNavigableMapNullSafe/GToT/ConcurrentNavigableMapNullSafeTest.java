package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.ConcurrentNavigableMap;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConcurrentNavigableMapNullSafe}.
 *
 * The tests cover:
 *   – basic map operations (put, get, remove, containsKey, size, etc.)
 *   – null‑key and null‑value handling
 *   – comparator exposure
 *   – all navigational methods (subMap, headMap, tailMap, lower/ceiling/higher, first/last, poll…)
 *   – the {@code KeyNavigableSet} view (contains, remove, iterator order, descending view)
 *   – edge cases such as empty maps and ClassCastException for incompatible key types.
 *
 * The suite uses only the public API of {@code ConcurrentNavigableMapNullSafe}
 * and its superclass {@code AbstractConcurrentNullSafeMap}. No mocking frameworks are used.
 */
public class ConcurrentNavigableMapNullSafeTest {

    /* ----------------------------------------------------------------------
     * Helper methods
     * ---------------------------------------------------------------------- */

    /** Creates a map pre‑populated with the given keys/values (including a possible null key). */
    private ConcurrentNavigableMapNullSafe<Integer, String> createMap(Object... pairs) {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        for (int i = 0; i < pairs.length; i += 2) {
            @SuppressWarnings("unchecked")
            Integer key = (Integer) pairs[i];
            @SuppressWarnings("unchecked")
            String value = (String) pairs[i + 1];
            map.put(key, value);
        }
        return map;
    }

    /* ----------------------------------------------------------------------
     * 1. Basic put/get/remove with non‑null and null keys/values
     * ---------------------------------------------------------------------- */

    @Test
    public void testPutGetRemoveNonNullKey() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        assertNull(map.put(1, "one"));
        assertEquals("one", map.get(1));
        assertTrue(map.containsKey(1));
        assertEquals("one", map.remove(1));
        assertNull(map.get(1));
        assertFalse(map.containsKey(1));
    }

    @Test
    public void testPutGetRemoveNullKey() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        assertNull(map.put(null, "nullValue"));
        assertEquals("nullValue", map.get(null));
        assertTrue(map.containsKey(null));
        assertEquals("nullValue", map.remove(null));
        assertNull(map.get(null));
        assertFalse(map.containsKey(null));
    }

    @Test
    public void testPutGetNullValue() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        assertNull(map.put(10, null));
        assertNull(map.get(10));
        assertTrue(map.containsKey(10));
        assertNull(map.remove(10));
    }

    /* ----------------------------------------------------------------------
     * 2. Comparator exposure
     * ---------------------------------------------------------------------- */

    @Test
    public void testComparatorReturnsOriginalWhenProvided() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>(reverse);
        assertThat(map.comparator(), sameInstance(reverse));
    }

    @Test
    public void testComparatorIsNullWhenNaturalOrdering() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        assertNull(map.comparator());
    }

    /* ----------------------------------------------------------------------
     * 3. Navigational sub‑map, head‑map and tail‑map (inclusive / exclusive)
     * ---------------------------------------------------------------------- */

    @Test
    public void testSubMapInclusiveExclusive() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = createMap(1, "a", 2, "b", 3, "c", 4, "d");
        ConcurrentNavigableMap<Integer, String> sub = map.subMap(2, true, 4, false);
        assertEquals(2, sub.size());
        assertTrue(sub.containsKey(2));
        assertTrue(sub.containsKey(3));
        assertFalse(sub.containsKey(4));
    }

    @Test
    public void testHeadMapExclusive() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = createMap(1, "a", 2, "b", 3, "c");
        ConcurrentNavigableMap<Integer, String> head = map.headMap(2, false);
        assertEquals(1, head.size());
        assertTrue(head.containsKey(1));
        assertFalse(head.containsKey(2));
    }

    @Test
    public void testTailMapInclusive() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = createMap(1, "a", 2, "b", 3, "c");
        ConcurrentNavigableMap<Integer, String> tail = map.tailMap(2, true);
        assertEquals(2, tail.size());
        assertTrue(tail.containsKey(2));
        assertTrue(tail.containsKey(3));
    }

    @Test
    public void testSubMapWithNullKeyAsUpperBound() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = createMap(1, "a", 2, "b", null, "null");
        // null is considered greater than any non‑null key, so subMap up to null (exclusive) should contain all non‑null keys
        ConcurrentNavigableMap<Integer, String> sub = map.subMap(1, true, null, false);
        assertEquals(2, sub.size());
        assertTrue(sub.containsKey(1));
        assertTrue(sub.containsKey(2));
        assertFalse(sub.containsKey(null));
    }

    /* ----------------------------------------------------------------------
     * 4. Lower / floor / ceiling / higher entry and key methods
     * ---------------------------------------------------------------------- */

    @Test
    public void testNavigationalEntryMethods() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = createMap(1, "a", 2, "b", 3, "c");

        Map.Entry<Integer, String> lower = map.lowerEntry(2);
        assertEquals(Integer.valueOf(1), lower.getKey());
        assertEquals("a", lower.getValue());

        assertEquals(Integer.valueOf(1), map.lowerKey(2));

        Map.Entry<Integer, String> floor = map.floorEntry(2);
        assertEquals(Integer.valueOf(2), floor.getKey());
        assertEquals("b", floor.getValue());

        assertEquals(Integer.valueOf(2), map.floorKey(2));

        Map.Entry<Integer, String> ceiling = map.ceilingEntry(2);
        assertEquals(Integer.valueOf(2), ceiling.getKey());
        assertEquals("b", ceiling.getValue());

        assertEquals(Integer.valueOf(2), map.ceilingKey(2));

        Map.Entry<Integer, String> higher = map.higherEntry(2);
        assertEquals(Integer.valueOf(3), higher.getKey());
        assertEquals("c", higher.getValue());

        assertEquals(Integer.valueOf(3), map.higherKey(2));
    }

    @Test
    public void testNavigationalEntryMethodsWithNullKey() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = createMap(1, "a", 2, "b", null, "null");

        // In ascending view null is last, so lowerEntry(null) should be entry for 2
        Map.Entry<Integer, String> lower = map.lowerEntry(null);
        assertEquals(Integer.valueOf(2), lower.getKey());

        // floorEntry(null) should be the null key itself
        Map.Entry<Integer, String> floor = map.floorEntry(null);
        assertNull(floor.getKey()); // null key unmasked
        assertEquals("null", floor.getValue());

        // ceilingEntry(null) is the null entry itself
        Map.Entry<Integer, String> ceiling = map.ceilingEntry(null);
        assertNull(ceiling.getKey());

        // higherEntry(null) should be null (nothing greater than null in ascending order)
        assertNull(map.higherEntry(null));
        assertNull(map.higherKey(null));
    }

    /* ----------------------------------------------------------------------
     * 5. First / last entry and key, including null handling
     * ---------------------------------------------------------------------- */

    @Test
    public void testFirstAndLastKeyWithNullKey() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = createMap(2, "b", 1, "a", null, "null");
        assertEquals(Integer.valueOf(1), map.firstKey());
        assertNull(map.lastKey());
    }

    @Test
    public void testFirstAndLastEntry() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = createMap(2, "b", 1, "a");
        Map.Entry<Integer, String> first = map.firstEntry();
        assertEquals(Integer.valueOf(1), first.getKey());
        assertEquals("a", first.getValue());

        Map.Entry<Integer, String> last = map.lastEntry();
        assertEquals(Integer.valueOf(2), last.getKey());
        assertEquals("b", last.getValue());
    }

    @Test
    public void testPollFirstAndLastEntry() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = createMap(1, "a", 2, "b", null, "null");

        Map.Entry<Integer, String> polledFirst = map.pollFirstEntry();
        assertEquals(Integer.valueOf(1), polledFirst.getKey());
        assertEquals(2, map.size()); // one entry removed

        Map.Entry<Integer, String> polledLast = map.pollLastEntry();
        assertNull(polledLast.getKey()); // null key unmasked
        assertEquals(1, map.size()); // another entry removed
    }

    /* ----------------------------------------------------------------------
     * 6. Key set view (contains, remove, iterator order, descending set)
     * ---------------------------------------------------------------------- */

    @Test
    public void testKeySetContainsAndRemoveNull() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = createMap(1, "a", null, "null");
        NavigableSet<Integer> ks = map.keySet();

        assertTrue(ks.contains(null));
        assertTrue(ks.remove(null));
        assertFalse(ks.contains(null));
        assertFalse(map.containsKey(null));
        assertEquals(1, map.size());
    }

    @Test
    public void testKeySetIteratorOrder() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = createMap(2, "b", 1, "a", 3, "c", null, "null");
        Iterator<Integer> it = map.keySet().iterator();

        List<Integer> order = new ArrayList<>();
        while (it.hasNext()) {
            order.add(it.next());
        }
        // Expected natural order with null last
        assertEquals(Arrays.asList(1, 2, 3, null), order);
    }

    @Test
    public void testDescendingKeySetIteratorOrder() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = createMap(2, "b", 1, "a", 3, "c", null, "null");
        NavigableSet<Integer> desc = map.descendingKeySet();
        Iterator<Integer> it = desc.iterator();

        List<Integer> order = new ArrayList<>();
        while (it.hasNext()) {
            order.add(it.next());
        }
        // In descending view null is first
        assertEquals(Arrays.asList(null, 3, 2, 1), order);
    }

    @Test
    public void testKeySetNavigationalMethods() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = createMap(1, "a", 2, "b", 3, "c");

        NavigableSet<Integer> ks = map.keySet();
        assertEquals(Integer.valueOf(2), ks.lower(3));
        assertEquals(Integer.valueOf(2), ks.floor(2));
        assertEquals(Integer.valueOf(2), ks.ceiling(2));
        assertEquals(Integer.valueOf(3), ks.higher(2));
        assertEquals(Integer.valueOf(1), ks.first());
        assertEquals(Integer.valueOf(3), ks.last());

        // pollFirst / pollLast affect the underlying map
        assertEquals(Integer.valueOf(1), ks.pollFirst());
        assertFalse(map.containsKey(1));
        assertEquals(Integer.valueOf(3), ks.pollLast());
        assertFalse(map.containsKey(3));
    }

    /* ----------------------------------------------------------------------
     * 7. Descending map view
     * ---------------------------------------------------------------------- */

    @Test
    public void testDescendingMapOrderAndKeySet() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = createMap(1, "a", 2, "b", null, "null");
        ConcurrentNavigableMap<Integer, String> desc = map.descendingMap();

        // In descending map, firstKey should be null
        assertNull(desc.firstKey());
        assertEquals(Integer.valueOf(2), desc.lastKey());

        // Verify navigableKeySet order matches descending iterator order
        List<Integer> expected = Arrays.asList(null, 2, 1);
        List<Integer> actual = new ArrayList<>(desc.navigableKeySet());
        assertEquals(expected, actual);
    }

    /* ----------------------------------------------------------------------
     * 8. Empty map edge cases (first/last entry, poll, etc.)
     * ---------------------------------------------------------------------- */

    @Test
    public void testEmptyMapNavigationalMethodsReturnNull() {
        ConcurrentNavigableMapNullSafe<Integer, String> empty = new ConcurrentNavigableMapNullSafe<>();

        assertNull(empty.firstEntry());
        assertNull(empty.lastEntry());
        assertNull(empty.lowerEntry(1));
        assertNull(empty.floorEntry(1));
        assertNull(empty.ceilingEntry(1));
        assertNull(empty.higherEntry(1));
        assertNull(empty.pollFirstEntry());
        assertNull(empty.pollLastEntry());
        assertNull(empty.firstKey());
        assertNull(empty.lastKey());
    }

    /* ----------------------------------------------------------------------
     * 9. Incompatible key type – should throw ClassCastException
     * ---------------------------------------------------------------------- */

    @Test(expected = ClassCastException.class)
    public void testIncompatibleKeyTypeThrowsException() {
        // Natural ordering map – keys must be mutually comparable
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "int");
        // The following line attempts to insert a String key; the underlying ConcurrentSkipListMap will try to compare
        // an Integer with a String and throw ClassCastException.
        @SuppressWarnings("unchecked")
        ConcurrentNavigableMapNullSafe raw = map; // raw to bypass compile‑time generics
        raw.put("stringKey", "value");
    }

    /* ----------------------------------------------------------------------
     * 10. Sub‑set view via KeyNavigableSet (subSet, headSet, tailSet)
     * ---------------------------------------------------------------------- */

    @Test
    public void testKeyNavigableSetSubSetViews() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = createMap(1, "a", 2, "b", 3, "c", 4, "d");
        NavigableSet<Integer> ks = map.keySet();

        NavigableSet<Integer> sub = ks.subSet(2, true, 4, false);
        assertEquals(2, sub.size());
        assertTrue(sub.contains(2));
        assertTrue(sub.contains(3));
        assertFalse(sub.contains(4));

        NavigableSet<Integer> head = ks.headSet(3, false);
        assertEquals(2, head.size());
        assertTrue(head.contains(1));
        assertTrue(head.contains(2));

        NavigableSet<Integer> tail = ks.tailSet(3, true);
        assertEquals(2, tail.size());
        assertTrue(tail.contains(3));
        assertTrue(tail.contains(4));
    }
}
