package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.Map.Entry;

public class ConcurrentNavigableMapNullSafeTest {

    /** Helper to create a map with natural ordering and optionally populate it. */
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

    /** Helper to create a map with a custom comparator. */
    private ConcurrentNavigableMapNullSafe<String, Integer> createMapWithComparator(Comparator<String> comp, Object... keyValues) {
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>(comp);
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
        assertNull(map.put(null, 42));
        assertEquals(Integer.valueOf(42), map.get(null));

        // Null value handling (maskNullValue is implemented in AbstractConcurrentNullSafeMap)
        assertNull(map.put("x", null));
        assertNull(map.get("x"));
    }

    @Test
    public void testComparatorPreserved() {
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>(reverse);
        assertSame(reverse, map.comparator());

        // Natural ordering comparator should be null
        ConcurrentNavigableMapNullSafe<String, Integer> natural = new ConcurrentNavigableMapNullSafe<>();
        assertNull(natural.comparator());
    }

    @Test
    public void testFirstAndLastKeyOrderingWithNull() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createMap("a", 1, "b", 2, null, 3);
        assertEquals("a", map.firstKey());
        assertNull(map.lastKey());

        // Descending map flips the order: null becomes first
        ConcurrentNavigableMap<String, Integer> desc = map.descendingMap();
        assertNull(desc.firstKey());
        assertEquals("a", desc.lastKey());
    }

    @Test
    public void testNavigationalEntries() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createMap("a", 1, "b", 2, "c", 3, null, 4);

        // lowerEntry of "b" should be "a"
        Entry<String, Integer> lower = map.lowerEntry("b");
        assertNotNull(lower);
        assertEquals("a", lower.getKey());
        assertEquals(Integer.valueOf(1), lower.getValue());

        // floorEntry of "b" should be "b"
        Entry<String, Integer> floor = map.floorEntry("b");
        assertNotNull(floor);
        assertEquals("b", floor.getKey());

        // ceilingEntry of "b" should be "b"
        Entry<String, Integer> ceiling = map.ceilingEntry("b");
        assertNotNull(ceiling);
        assertEquals("b", ceiling.getKey());

        // higherEntry of "b" should be "c"
        Entry<String, Integer> higher = map.higherEntry("b");
        assertNotNull(higher);
        assertEquals("c", higher.getKey());

        // firstEntry is "a"
        Entry<String, Integer> first = map.firstEntry();
        assertEquals("a", first.getKey());

        // lastEntry is null key
        Entry<String, Integer> last = map.lastEntry();
        assertNull(last.getKey());
    }

    @Test
    public void testPollEntriesAndKeyRemoval() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createMap("a", 1, "b", 2, null, 3);

        Entry<String, Integer> polledFirst = map.pollFirstEntry();
        assertEquals("a", polledFirst.getKey());
        assertEquals(Integer.valueOf(1), polledFirst.getValue());
        assertFalse(map.containsKey("a"));

        Entry<String, Integer> polledLast = map.pollLastEntry();
        assertNull(polledLast.getKey());
        assertEquals(Integer.valueOf(3), polledLast.getValue());
        assertFalse(map.containsKey(null));

        // after polling, only "b" remains
        assertEquals(1, map.size());
        assertEquals("b", map.firstKey());
        assertEquals("b", map.lastKey());
    }

    @Test
    public void testSubMapInclusiveExclusive() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createMap("a", 1, "b", 2, "c", 3, null, 4);

        // subMap from "b" (inclusive) to null (exclusive) should contain b and c
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("b", true, null, false);
        assertEquals(2, sub.size());
        assertTrue(sub.containsKey("b"));
        assertTrue(sub.containsKey("c"));
        assertFalse(sub.containsKey(null));

        // headMap up to "b" exclusive should contain only "a"
        ConcurrentNavigableMap<String, Integer> head = map.headMap("b", false);
        assertEquals(1, head.size());
        assertTrue(head.containsKey("a"));
        assertFalse(head.containsKey("b"));

        // tailMap from null (inclusive) should contain only null key
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap(null, true);
        assertEquals(1, tail.size());
        assertTrue(tail.containsKey(null));
    }

    @Test
    public void testKeySetBasicOperations() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createMap("a", 1, "b", 2, null, 3);
        NavigableSet<String> ks = map.navigableKeySet();

        // size and iteration order (ascending, null last)
        List<String> expected = Arrays.asList("a", "b", null);
        List<String> actual = new ArrayList<>();
        for (String k : ks) actual.add(k);
        assertEquals(expected, actual);

        // contains and removal of null
        assertTrue(ks.contains(null));
        assertTrue(ks.remove(null));
        assertFalse(ks.contains(null));
        assertFalse(map.containsKey(null));
        assertEquals(2, ks.size());

        // clear via keySet
        ks.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testKeySetNavigationalMethods() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createMap("a", 1, "b", 2, "c", 3, null, 4);
        NavigableSet<String> ks = map.navigableKeySet();

        // lower/floor/ceiling/higher with respect to "b"
        assertEquals("a", ks.lower("b"));
        assertEquals("b", ks.floor("b"));
        assertEquals("b", ks.ceiling("b"));
        assertEquals("c", ks.higher("b"));

        // lower of null (null is last) should be "c"
        assertEquals("c", ks.lower(null));

        // pollFirst removes "a"
        assertEquals("a", ks.pollFirst());
        assertFalse(map.containsKey("a"));
        // pollLast removes null
        assertEquals(null, ks.pollLast());
        assertFalse(map.containsKey(null));

        // after polls, remaining keys are "b","c"
        assertEquals(2, ks.size());
        assertTrue(ks.contains("b"));
        assertTrue(ks.contains("c"));
    }

    @Test
    public void testKeySetDescendingSetAndIterator() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createMap("a", 1, "b", 2, null, 3);
        NavigableSet<String> ks = map.navigableKeySet();
        NavigableSet<String> desc = ks.descendingSet();

        // descending order should start with null
        Iterator<String> it = desc.iterator();
        assertTrue(it.hasNext());
        assertNull(it.next());
        assertEquals("b", it.next());
        assertEquals("a", it.next());
        assertFalse(it.hasNext());

        // descending iterator from keySet directly
        Iterator<String> dIt = ks.descendingIterator();
        List<String> descList = new ArrayList<>();
        dIt.forEachRemaining(descList::add);
        assertEquals(Arrays.asList(null, "b", "a"), descList);
    }

    @Test
    public void testKeySetSubSetHeadSetTailSetViews() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createMap("a", 1, "b", 2, "c", 3, null, 4);
        NavigableSet<String> ks = map.navigableKeySet();

        // subSet from "b" inclusive to null exclusive => "b","c"
        NavigableSet<String> sub = ks.subSet("b", true, null, false);
        assertEquals(2, sub.size());
        assertTrue(sub.contains("b"));
        assertTrue(sub.contains("c"));
        assertFalse(sub.contains(null));

        // headSet up to "c" exclusive => "a","b"
        NavigableSet<String> head = ks.headSet("c", false);
        assertEquals(2, head.size());
        assertTrue(head.contains("a"));
        assertTrue(head.contains("b"));
        assertFalse(head.contains("c"));

        // tailSet from "c" inclusive => "c", null
        NavigableSet<String> tail = ks.tailSet("c", true);
        assertEquals(2, tail.size());
        assertTrue(tail.contains("c"));
        assertTrue(tail.contains(null));
    }

    @Test
    public void testDescendingMapOperations() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createMap("x", 10, "y", 20, null, 30);
        ConcurrentNavigableMap<String, Integer> desc = map.descendingMap();

        // In descending map, firstKey should be null, lastKey should be "x"
        assertNull(desc.firstKey());
        assertEquals("x", desc.lastKey());

        // Navigational methods on descending map should respect reversed order
        assertEquals("y", desc.lowerKey(null)); // key lower than null is "y"
        assertEquals(null, desc.higherKey("x")); // higher than "x" is null

        // subMap in descending order: from null (inclusive) to "y" (exclusive)
        ConcurrentNavigableMap<String, Integer> subDesc = desc.subMap(null, true, "y", false);
        assertEquals(2, subDesc.size());
        assertTrue(subDesc.containsKey(null));
        assertTrue(subDesc.containsKey("y"));
        assertFalse(subDesc.containsKey("x"));
    }

    @Test
    public void testEmptyMapNavigationalMethodsReturnNull() {
        ConcurrentNavigableMapNullSafe<String, Integer> empty = new ConcurrentNavigableMapNullSafe<>();
        assertNull(empty.lowerEntry("any"));
        assertNull(empty.floorEntry("any"));
        assertNull(empty.ceilingEntry("any"));
        assertNull(empty.higherEntry("any"));
        assertNull(empty.firstEntry());
        assertNull(empty.lastEntry());
        assertNull(empty.pollFirstEntry());
        assertNull(empty.pollLastEntry());

        // key set on empty map
        NavigableSet<String> ks = empty.navigableKeySet();
        assertTrue(ks.isEmpty());
        assertNull(ks.lower("any"));
        assertNull(ks.floor("any"));
        assertNull(ks.ceiling("any"));
        assertNull(ks.higher("any"));
        assertNull(ks.pollFirst());
        assertNull(ks.pollLast());
    }

    @Test
    public void testCustomComparatorAffectsOrdering() {
        // Comparator that orders strings by length, then natural order
        Comparator<String> byLength = (s1, s2) -> {
            int diff = Integer.compare(s1 == null ? 0 : s1.length(),
                                        s2 == null ? 0 : s2.length());
            return diff != 0 ? diff : Comparator.naturalOrder().compare(s1, s2);
        };
        ConcurrentNavigableMapNullSafe<String, Integer> map = createMapWithComparator(byLength,
                "aa", 1, "b", 2, "cccc", 3, null, 4);

        // Expected order: "b" (len1), "aa" (len2), "cccc" (len4), null (sentinel considered greatest)
        List<String> expected = Arrays.asList("b", "aa", "cccc", null);
        List<String> actual = new ArrayList<>();
        for (String k : map.navigableKeySet()) actual.add(k);
        assertEquals(expected, actual);

        // Verify firstKey/lastKey according to comparator
        assertEquals("b", map.firstKey());
        assertNull(map.lastKey());
    }
}
