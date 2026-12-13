package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.*;

public class ConcurrentNavigableMapNullSafeTest {

    /*** Helper to create a map with some sample data ***/
    private ConcurrentNavigableMapNullSafe<String, Integer> createSampleMap() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put(null, 0);               // null key, null value is allowed
        map.put("c", null);             // null value
        return map;
    }

    /*** 1. Basic construction and comparator() ***/
    @Test
    public void testConstructorAndComparator() {
        ConcurrentNavigableMapNullSafe<String, Integer> mapDefault = new ConcurrentNavigableMapNullSafe<>();
        assertNull(mapDefault.comparator());

        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<String, Integer> mapWithComparator = new ConcurrentNavigableMapNullSafe<>(reverse);
        assertEquals(reverse, mapWithComparator.comparator());
    }

    /*** 2. put/get/size/containsKey/containsValue basic functionality ***/
    @Test
    public void testBasicMapOperations() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        assertTrue(map.isEmpty());

        map.put("x", 10);
        map.put(null, 20);
        map.put("y", null);

        assertEquals(3, map.size());
        assertTrue(map.containsKey("x"));
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(10));
        assertTrue(map.containsValue(null));

        assertEquals(Integer.valueOf(10), map.get("x"));
        assertEquals(Integer.valueOf(20), map.get(null));
        assertNull(map.get("y"));
    }

    /*** 3. Ordering – null key is last in ascending view ***/
    @Test
    public void testOrderingWithNullKeyAscending() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createSampleMap();

        // firstKey should be "a" (null is last)
        assertEquals("a", map.firstKey());
        // lastKey should be null (null considered greatest)
        assertNull(map.lastKey());

        // navigableKeySet iterator order: a, b, c, null
        Iterator<String> it = map.navigableKeySet().iterator();
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertEquals("c", it.next());
        assertNull(it.next());
        assertFalse(it.hasNext());
    }

    /*** 4. Ordering – descending view puts null first ***/
    @Test
    public void testOrderingWithNullKeyDescending() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createSampleMap();

        ConcurrentNavigableMap<String, Integer> desc = map.descendingMap();

        // In descending map the first key should be null
        assertNull(desc.firstKey());
        // last key should be "a"
        assertEquals("a", desc.lastKey());

        // descendingKeySet iterator order: null, c, b, a
        Iterator<String> it = desc.descendingKeySet().iterator();
        assertNull(it.next());
        assertEquals("c", it.next());
        assertEquals("b", it.next());
        assertEquals("a", it.next());
        assertFalse(it.hasNext());
    }

    /*** 5. subMap, headMap, tailMap with inclusive flags ***/
    @Test
    public void testSubMapInclusiveFlags() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createSampleMap();

        // subMap from "a" (inclusive) to "b" (exclusive) should contain only "a"
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("a", true, "b", false);
        assertEquals(1, sub.size());
        assertTrue(sub.containsKey("a"));
        assertFalse(sub.containsKey("b"));

        // headMap up to "b" inclusive should contain "a", "b"
        ConcurrentNavigableMap<String, Integer> head = map.headMap("b", true);
        assertEquals(2, head.size());
        assertTrue(head.containsKey("a"));
        assertTrue(head.containsKey("b"));

        // tailMap from "b" exclusive should contain "c" and null
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap("b", false);
        assertEquals(2, tail.size());
        assertTrue(tail.containsKey("c"));
        assertTrue(tail.containsKey(null));
        assertFalse(tail.containsKey("b"));
    }

    /*** 6. subMap with null keys ***/
    @Test
    public void testSubMapWithNullKey() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createSampleMap();

        // subMap from "b" (inclusive) to null (exclusive) => should contain b and c
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("b", true, null, false);
        assertEquals(2, sub.size());
        assertTrue(sub.containsKey("b"));
        assertTrue(sub.containsKey("c"));
        assertFalse(sub.containsKey(null));
    }

    /*** 7. lowerEntry / lowerKey, floorEntry / floorKey, ceilingEntry / ceilingKey, higherEntry / higherKey ***/
    @Test
    public void testNavigationalEntryMethods() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createSampleMap();

        // lower of "b" should be "a"
        assertEquals("a", map.lowerKey("b"));
        Map.Entry<String, Integer> lowerEntry = map.lowerEntry("b");
        assertEquals("a", lowerEntry.getKey());
        assertEquals(Integer.valueOf(1), lowerEntry.getValue());

        // floor of "b" is "b"
        assertEquals("b", map.floorKey("b"));
        Map.Entry<String, Integer> floorEntry = map.floorEntry("b");
        assertEquals("b", floorEntry.getKey());
        assertEquals(Integer.valueOf(2), floorEntry.getValue());

        // ceiling of "b" is "b"
        assertEquals("b", map.ceilingKey("b"));
        Map.Entry<String, Integer> ceilingEntry = map.ceilingEntry("b");
        assertEquals("b", ceilingEntry.getKey());

        // higher of "b" is "c"
        assertEquals("c", map.higherKey("b"));
        Map.Entry<String, Integer> higherEntry = map.higherEntry("b");
        assertEquals("c", higherEntry.getKey());

        // For null key (greatest), lower should be "c"
        assertEquals("c", map.lowerKey(null));
        assertEquals("c", map.lowerEntry(null).getKey());

        // floor of null is null
        assertNull(map.floorKey(null));
        assertNull(map.floorEntry(null).getKey());

        // ceiling of null is null
        assertNull(map.ceilingKey(null));
        assertNull(map.ceilingEntry(null).getKey());

        // higher of null is null (no higher)
        assertNull(map.higherKey(null));
        assertNull(map.higherEntry(null));
    }

    /*** 8. firstEntry / lastEntry and pollFirstEntry / pollLastEntry ***/
    @Test
    public void testFirstLastAndPollEntries() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createSampleMap();

        // firstEntry should be "a"
        Map.Entry<String, Integer> first = map.firstEntry();
        assertEquals("a", first.getKey());
        assertEquals(Integer.valueOf(1), first.getValue());

        // lastEntry should be null key
        Map.Entry<String, Integer> last = map.lastEntry();
        assertNull(last.getKey());
        assertEquals(Integer.valueOf(0), last.getValue());

        // pollFirstEntry removes "a"
        Map.Entry<String, Integer> polledFirst = map.pollFirstEntry();
        assertEquals("a", polledFirst.getKey());
        assertEquals(3, map.size());
        assertFalse(map.containsKey("a"));

        // pollLastEntry removes null key
        Map.Entry<String, Integer> polledLast = map.pollLastEntry();
        assertNull(polledLast.getKey());
        assertEquals(2, map.size());
        assertFalse(map.containsKey(null));
    }

    /*** 9. KeyNavigableSet operations (lower, floor, ceiling, higher, pollFirst, pollLast) ***/
    @Test
    public void testKeyNavigableSetOperations() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createSampleMap();
        NavigableSet<String> keySet = map.navigableKeySet();

        // lower of "b" => "a"
        assertEquals("a", keySet.lower("b"));
        // floor of "b" => "b"
        assertEquals("b", keySet.floor("b"));
        // ceiling of "b" => "b"
        assertEquals("b", keySet.ceiling("b"));
        // higher of "b" => "c"
        assertEquals("c", keySet.higher("b"));

        // pollFirst removes "a"
        assertEquals("a", keySet.pollFirst());
        assertFalse(keySet.contains("a"));
        // pollLast removes null key
        assertNull(keySet.pollLast());
        assertFalse(keySet.contains(null));
    }

    /*** 10. descendingSet and descendingIterator ***/
    @Test
    public void testDescendingSetAndIterator() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createSampleMap();
        NavigableSet<String> descSet = map.descendingKeySet();

        // first element in descending set should be null
        assertNull(descSet.first());
        // last element should be "a"
        assertEquals("a", descSet.last());

        // iterator order: null, c, b, a
        Iterator<String> it = descSet.iterator();
        assertNull(it.next());
        assertEquals("c", it.next());
        assertEquals("b", it.next());
        assertEquals("a", it.next());
        assertFalse(it.hasNext());

        // descending iterator (reverse of descending set) => a, b, c, null
        Iterator<String> dit = descSet.descendingIterator();
        assertEquals("a", dit.next());
        assertEquals("b", dit.next());
        assertEquals("c", dit.next());
        assertNull(dit.next());
        assertFalse(dit.hasNext());
    }

    /*** 11. SubSet, headSet, tailSet views ***/
    @Test
    public void testSubsetViews() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createSampleMap();

        NavigableSet<String> subSet = map.navigableKeySet().subSet("a", true, "c", false);
        assertEquals(2, subSet.size());
        assertTrue(subSet.contains("a"));
        assertTrue(subSet.contains("b"));
        assertFalse(subSet.contains("c"));

        NavigableSet<String> headSet = map.navigableKeySet().headSet("b", true);
        assertEquals(2, headSet.size());
        assertTrue(headSet.contains("a"));
        assertTrue(headSet.contains("b"));

        NavigableSet<String> tailSet = map.navigableKeySet().tailSet("b", false);
        assertEquals(2, tailSet.size());
        assertTrue(tailSet.contains("c"));
        assertTrue(tailSet.contains(null));
        assertFalse(tailSet.contains("b"));
    }

    /*** 12. Exception scenarios: non‑comparable key without comparator ***/
    @Test(expected = ClassCastException.class)
    public void testPutNonComparableKeyThrowsException() {
        ConcurrentNavigableMapNullSafe<Object, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(new Object(), 1); // Object does not implement Comparable
    }

    /*** 13. Exception scenario: subMap with fromKey > toKey ***/
    @Test(expected = IllegalArgumentException.class)
    public void testSubMapInvalidRangeThrowsException() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createSampleMap();
        map.subMap("c", true, "a", true); // "c" > "a"
    }

    /*** 14. Custom comparator respects ordering and null handling ***/
    @Test
    public void testCustomComparatorReverseOrder() {
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>(reverse);
        map.put("a", 1);
        map.put("b", 2);
        map.put(null, 0);

        // With reverse order, null is still considered greatest (last in ascending view)
        assertEquals("b", map.firstKey()); // highest according to reverse comparator
        assertNull(map.lastKey());

        // descendingMap now yields natural order (because we reverse twice)
        NavigableSet<String> descSet = map.descendingKeySet();
        Iterator<String> it = descSet.iterator(); // natural order a, b, null
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertNull(it.next());
    }

    /*** 15. Verify that clear() empties map and keySet ***/
    @Test
    public void testClearEmptiesMap() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createSampleMap();
        assertFalse(map.isEmpty());
        map.clear();
        assertTrue(map.isEmpty());
        assertTrue(map.navigableKeySet().isEmpty());
    }

    /*** 16. Verify entrySet reflects changes ***/
    @Test
    public void testEntrySetReflectsUpdates() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("x", 5);
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        assertEquals(1, entrySet.size());

        Map.Entry<String, Integer> e = entrySet.iterator().next();
        assertEquals("x", e.getKey());
        assertEquals(Integer.valueOf(5), e.getValue());

        // modify via entry set
        e.setValue(10);
        assertEquals(Integer.valueOf(10), map.get("x"));
    }

    /*** 17. Verify containsKey/containsValue with nulls ***/
    @Test
    public void testContainsWithNulls() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(null, null);
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));
    }
}
