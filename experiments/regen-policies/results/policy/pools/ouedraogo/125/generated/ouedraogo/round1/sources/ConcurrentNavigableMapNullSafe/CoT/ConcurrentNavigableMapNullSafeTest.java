package com.cedarsoftware.util;

import org.junit.Test;
import java.util.*;
import java.util.concurrent.ConcurrentNavigableMap;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafeTest {

    /*** 1. Public method signatures extracted from ConcurrentNavigableMapNullSafe ***/
    // Constructors
    //   ConcurrentNavigableMapNullSafe()
    //   ConcurrentNavigableMapNullSafe(Comparator<? super K> comparator)
    // Methods
    //   Comparator<? super K> comparator()
    //   ConcurrentNavigableMap<K,V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive)
    //   ConcurrentNavigableMap<K,V> headMap(K toKey, boolean inclusive)
    //   ConcurrentNavigableMap<K,V> tailMap(K fromKey, boolean inclusive)
    //   ConcurrentNavigableMap<K,V> subMap(K fromKey, K toKey)
    //   ConcurrentNavigableMap<K,V> headMap(K toKey)
    //   ConcurrentNavigableMap<K,V> tailMap(K fromKey)
    //   Map.Entry<K,V> lowerEntry(K key)
    //   K lowerKey(K key)
    //   Map.Entry<K,V> floorEntry(K key)
    //   K floorKey(K key)
    //   Map.Entry<K,V> ceilingEntry(K key)
    //   K ceilingKey(K key)
    //   Map.Entry<K,V> higherEntry(K key)
    //   K higherKey(K key)
    //   Map.Entry<K,V> firstEntry()
    //   Map.Entry<K,V> lastEntry()
    //   Map.Entry<K,V> pollFirstEntry()
    //   Map.Entry<K,V> pollLastEntry()
    //   K firstKey()
    //   K lastKey()
    //   NavigableSet<K> navigableKeySet()
    //   NavigableSet<K> descendingKeySet()
    //   ConcurrentNavigableMap<K,V> descendingMap()
    //   NavigableSet<K> keySet()
    // (Inherited map methods are also available but are not the focus of these tests.)

    /*** 2. Basic functionality tests ***/

    @Test
    public void testPutAndGetWithNullKeyAndValue() {
        ConcurrentNavigableMapNullSafe<String, String> map = new ConcurrentNavigableMapNullSafe<>();
        assertNull(map.put(null, "nullValue"));
        assertEquals("nullValue", map.get(null));
        assertEquals("nullValue", map.remove(null));
        assertTrue(map.isEmpty());
    }

    @Test
    public void testNaturalOrderingWithNullKeyPlacedLast() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(2, "two");
        map.put(1, "one");
        map.put(null, "null");
        // firstKey should be 1, lastKey should be null (null keys are considered last)
        assertEquals(Integer.valueOf(1), map.firstKey());
        assertNull(map.lastKey());

        // firstEntry should correspond to key 1
        assertEquals(Integer.valueOf(1), map.firstEntry().getKey());
        // lastEntry should have null key
        assertNull(map.lastEntry().getKey());
    }

    @Test
    public void testComparatorPreserved() {
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>(reverse);
        assertEquals(reverse, map.comparator());

        map.put("a", 1);
        map.put("b", 2);
        map.put(null, 3);

        // With reverse comparator, "b" is first, "a" is higher, null is still last
        assertEquals("b", map.firstKey());
        assertEquals("a", map.higherKey("b"));
        assertNull(map.lastKey());
    }

    @Test
    public void testNavigableKeySetIterationOrder() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("c", 3);
        map.put("a", 1);
        map.put("b", 2);
        map.put(null, 0);

        List<String> keys = new ArrayList<>();
        for (String k : map.navigableKeySet()) {
            keys.add(k);
        }
        // Expected order: a, b, c, null (null last)
        assertEquals(Arrays.asList("a", "b", "c", null), keys);
    }

    @Test
    public void testDescendingKeySetIterationOrder() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("c", 3);
        map.put("a", 1);
        map.put("b", 2);
        map.put(null, 0);

        List<String> keys = new ArrayList<>();
        for (String k : map.descendingKeySet()) {
            keys.add(k);
        }
        // Expected order: null, c, b, a (null first in descending view)
        assertEquals(Arrays.asList(null, "c", "b", "a"), keys);
    }

    @Test
    public void testSubMapInclusiveExclusiveBoundaries() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        map.put(4, "four");
        map.put(null, "null");

        // subMap from 2 (inclusive) to 4 (exclusive) should contain 2 and 3
        ConcurrentNavigableMap<Integer, String> sub = map.subMap(2, true, 4, false);
        assertEquals(2, sub.size());
        assertTrue(sub.containsKey(2));
        assertTrue(sub.containsKey(3));
        assertFalse(sub.containsKey(4));
        assertFalse(sub.containsKey(null));
    }

    @Test
    public void testHeadMapAndTailMapWithNullKey() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(10, "ten");
        map.put(20, "twenty");
        map.put(null, "null");

        // headMap(toKey = 20, inclusive = false) should contain only 10
        ConcurrentNavigableMap<Integer, String> head = map.headMap(20, false);
        assertEquals(1, head.size());
        assertTrue(head.containsKey(10));
        assertFalse(head.containsKey(20));
        assertFalse(head.containsKey(null));

        // tailMap(fromKey = 20, inclusive = true) should contain 20 and null
        ConcurrentNavigableMap<Integer, String> tail = map.tailMap(20, true);
        assertEquals(2, tail.size());
        assertTrue(tail.containsKey(20));
        assertTrue(tail.containsKey(null));
    }

    @Test
    public void testEntryNavigationMethodsWithNullKey() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put(null, 99);

        // lowerEntry(null) should be the entry for "b"
        assertEquals("b", map.lowerEntry(null).getKey());
        // floorEntry(null) should be the entry for null
        assertNull(map.floorEntry(null).getKey());

        // ceilingEntry("a") should be "a"
        assertEquals("a", map.ceilingEntry("a").getKey());
        // higherEntry("b") should be null (null key is considered higher)
        assertNull(map.higherEntry("b").getKey());
    }

    @Test
    public void testPollFirstAndLastEntryRemovesElements() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "one");
        map.put(2, "two");
        map.put(null, "null");

        Map.Entry<Integer, String> first = map.pollFirstEntry();
        assertEquals(Integer.valueOf(1), first.getKey());
        assertEquals("one", first.getValue());
        assertFalse(map.containsKey(1));

        Map.Entry<Integer, String> last = map.pollLastEntry();
        assertNull(last.getKey());
        assertEquals("null", last.getValue());
        assertFalse(map.containsKey(null));

        assertEquals(1, map.size());
        assertEquals(Integer.valueOf(2), map.firstKey());
    }

    /*** 3. Edge‑case and exception tests ***/

    @Test
    public void testEmptyMapNavigationalMethodsReturnNull() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        assertNull(map.firstEntry());
        assertNull(map.lastEntry());
        assertNull(map.lowerEntry("any"));
        assertNull(map.higherEntry("any"));
        assertNull(map.floorEntry("any"));
        assertNull(map.ceilingEntry("any"));
        assertNull(map.pollFirstEntry());
        assertNull(map.pollLastEntry());
        assertNull(map.firstKey());
        assertNull(map.lastKey());
    }

    @Test
    public void testSubMapWhenFromKeyIsNull() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "one");
        map.put(2, "two");
        map.put(null, "null");

        // subMap from null (inclusive) to 2 (exclusive) – null is considered greater, so result should be empty
        ConcurrentNavigableMap<Integer, String> sub = map.subMap(null, true, 2, false);
        assertTrue(sub.isEmpty());
    }

    @Test
    public void testHeadMapWhenToKeyIsNull() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "one");
        map.put(null, "null");

        // headMap(toKey = null, inclusive = false) – null is last, so should contain only key 1
        ConcurrentNavigableMap<Integer, String> head = map.headMap(null, false);
        assertEquals(1, head.size());
        assertTrue(head.containsKey(1));
        assertFalse(head.containsKey(null));
    }

    @Test
    public void testTailMapWhenFromKeyIsNull() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "one");
        map.put(null, "null");

        // tailMap(fromKey = null, inclusive = true) – should contain only the null key
        ConcurrentNavigableMap<Integer, String> tail = map.tailMap(null, true);
        assertEquals(1, tail.size());
        assertTrue(tail.containsKey(null));
        assertFalse(tail.containsKey(1));
    }

    @Test
    public void testKeySetRemoveAndClear() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("x", 10);
        map.put(null, 0);
        map.put("y", 20);

        NavigableSet<String> keySet = map.keySet();
        assertTrue(keySet.remove("x"));
        assertFalse(keySet.contains("x"));
        assertEquals(2, map.size());

        keySet.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testDescendingMapReflectsChanges() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put(null, 99);

        ConcurrentNavigableMap<String, Integer> desc = map.descendingMap();
        // In descending view, firstKey should be null
        assertNull(desc.firstKey());
        assertEquals("b", desc.lastKey());

        // Remove via descending map and verify original map updates
        desc.remove(null);
        assertFalse(map.containsKey(null));
        assertEquals(2, map.size());
    }

    @Test
    public void testKeyNavigableSetBoundaryMethods() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(10, "ten");
        map.put(20, "twenty");
        map.put(30, "thirty");
        map.put(null, "null");

        NavigableSet<Integer> ks = map.keySet();

        // lower, floor, ceiling, higher with null key
        assertEquals(Integer.valueOf(30), ks.lower(null));
        assertEquals(null, ks.floor(null));
        assertEquals(null, ks.ceiling(null));
        assertEquals(null, ks.higher(null));

        // lower, floor, ceiling, higher with ordinary keys
        assertEquals(Integer.valueOf(10), ks.lower(20));
        assertEquals(Integer.valueOf(20), ks.floor(20));
        assertEquals(Integer.valueOf(20), ks.ceiling(20));
        assertEquals(Integer.valueOf(30), ks.higher(20));
    }

    @Test
    public void testPollFirstAndPollLastOnKeySet() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(5, "five");
        map.put(10, "ten");
        map.put(null, "null");

        NavigableSet<Integer> ks = map.keySet();

        Integer first = ks.pollFirst();
        assertEquals(Integer.valueOf(5), first);
        assertFalse(map.containsKey(5));

        Integer last = ks.pollLast();
        assertNull(last); // null key is last in ascending set
        assertFalse(map.containsKey(null));
        assertEquals(1, map.size());
        assertTrue(map.containsKey(10));
    }

    @Test
    public void testComparatorOnKeySetMatchesMapComparator() {
        Comparator<String> comp = Comparator.naturalOrder();
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>(comp);
        map.put("b", 2);
        map.put("a", 1);
        map.put(null, 0);

        NavigableSet<String> ks = map.keySet();
        assertEquals(comp, ks.comparator());
    }
}
