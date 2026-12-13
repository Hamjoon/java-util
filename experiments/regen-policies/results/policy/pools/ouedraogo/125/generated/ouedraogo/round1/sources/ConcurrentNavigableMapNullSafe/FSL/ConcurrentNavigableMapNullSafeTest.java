package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.*;

public class ConcurrentNavigableMapNullSafeTest {

    /** Helper to create a map with natural ordering */
    private <K, V> ConcurrentNavigableMapNullSafe<K, V> newMap() {
        return new ConcurrentNavigableMapNullSafe<>();
    }

    /** Helper to create a map with a supplied comparator */
    private <K, V> ConcurrentNavigableMapNullSafe<K, V> newMap(Comparator<? super K> comp) {
        return new ConcurrentNavigableMapNullSafe<>(comp);
    }

    @Test
    public void testPutAndGetWithNullKeyAndNullValue() {
        ConcurrentNavigableMapNullSafe<String, String> map = newMap();

        map.put(null, "nullValue");
        map.put("a", null);
        map.put("b", "B");

        // Retrieval
        assertEquals("nullValue", map.get(null));
        assertNull(map.get("a"));
        assertEquals("B", map.get("b"));

        // Contains checks
        assertTrue(map.containsKey(null));
        assertTrue(map.containsKey("a"));
        assertTrue(map.containsValue(null));
        assertTrue(map.containsValue("B"));

        // Size and emptiness
        assertEquals(3, map.size());
        assertFalse(map.isEmpty());

        // keySet contains the null key
        Set<String> ks = map.keySet();
        assertTrue(ks.contains(null));
        assertTrue(ks.contains("a"));
        assertTrue(ks.contains("b"));
    }

    @Test
    public void testComparatorPreserved() {
        Comparator<String> reverse = Comparator.<String>reverseOrder();
        ConcurrentNavigableMapNullSafe<String, Integer> map = newMap(reverse);
        assertSame(reverse, map.comparator());

        // natural ordering comparator (null) should be returned as null
        ConcurrentNavigableMapNullSafe<String, Integer> natural = newMap();
        assertNull(natural.comparator());
    }

    @Test
    public void testOrderingWithNullKey_NaturalOrder() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = newMap();

        map.put("a", 1);
        map.put("c", 3);
        map.put("b", 2);
        map.put(null, 0);

        // Ascending keySet: null should be last
        Iterator<String> ascIt = map.keySet().iterator();
        assertEquals("a", ascIt.next());
        assertEquals("b", ascIt.next());
        assertEquals("c", ascIt.next());
        assertNull(ascIt.next());

        // Descending keySet: null should be first
        Iterator<String> descIt = map.descendingKeySet().iterator();
        assertNull(descIt.next());
        assertEquals("c", descIt.next());
        assertEquals("b", descIt.next());
        assertEquals("a", descIt.next());

        // firstKey / lastKey
        assertEquals("a", map.firstKey());
        assertNull(map.lastKey());
    }

    @Test
    public void testNavigationalMethods_NaturalOrder() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = newMap();

        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        map.put(null, "null"); // sentinel key

        // lower / floor / ceiling / higher for a normal key
        assertEquals(Integer.valueOf(1), map.lowerKey(2));
        assertEquals(Integer.valueOf(2), map.floorKey(2));
        assertEquals(Integer.valueOf(2), map.ceilingKey(2));
        assertEquals(Integer.valueOf(3), map.higherKey(2));

        // same for entries
        assertEquals("one", map.lowerEntry(2).getValue());
        assertEquals("two", map.floorEntry(2).getValue());
        assertEquals("two", map.ceilingEntry(2).getValue());
        assertEquals("three", map.higherEntry(2).getValue());

        // null key is considered greatest
        assertEquals(Integer.valueOf(3), map.lowerKey(null));
        assertEquals(null, map.floorKey(null));
        assertEquals(null, map.ceilingKey(null));
        assertEquals(null, map.higherKey(null));

        // first / last entries
        assertEquals(Integer.valueOf(1), map.firstKey());
        assertNull(map.lastKey());

        Entry<Integer, String> firstEntry = map.firstEntry();
        assertEquals(Integer.valueOf(1), firstEntry.getKey());
        assertEquals("one", firstEntry.getValue());

        Entry<Integer, String> lastEntry = map.lastEntry();
        assertNull(lastEntry.getKey());
        assertEquals("null", lastEntry.getValue());
    }

    @Test
    public void testPollFirstAndLastEntry_RemovesElements() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = newMap();

        map.put(10, "ten");
        map.put(20, "twenty");
        map.put(null, "null");

        Entry<Integer, String> polledFirst = map.pollFirstEntry();
        assertEquals(Integer.valueOf(10), polledFirst.getKey());
        assertEquals("ten", polledFirst.getValue());
        assertFalse(map.containsKey(10));

        Entry<Integer, String> polledLast = map.pollLastEntry();
        assertNull(polledLast.getKey());
        assertEquals("null", polledLast.getValue());
        assertFalse(map.containsKey(null));

        // remaining map should have only key 20
        assertEquals(1, map.size());
        assertEquals(Integer.valueOf(20), map.firstKey());
        assertEquals(Integer.valueOf(20), map.lastKey());
    }

    @Test
    public void testSubMapInclusiveExclusive() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = newMap();

        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        map.put(4, "four");
        map.put(null, "null");

        // SubMap from 2 (inclusive) to 4 (exclusive) => keys 2,3
        ConcurrentNavigableMap<Integer, String> sub = map.subMap(2, true, 4, false);
        assertEquals(2, sub.size());
        assertTrue(sub.containsKey(2));
        assertTrue(sub.containsKey(3));
        assertFalse(sub.containsKey(4));

        // SubMap that includes the null key (as upper bound)
        ConcurrentNavigableMap<Integer, String> subWithNull = map.subMap(3, true, null, true);
        assertEquals(2, subWithNull.size());
        assertTrue(subWithNull.containsKey(3));
        assertTrue(subWithNull.containsKey(null));
    }

    @Test
    public void testHeadMapAndTailMap() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = newMap();

        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        map.put(4, "four");
        map.put(null, "null");

        // headMap up to 3 (exclusive) => 1,2
        ConcurrentNavigableMap<Integer, String> head = map.headMap(3, false);
        assertEquals(2, head.size());
        assertTrue(head.containsKey(1));
        assertTrue(head.containsKey(2));
        assertFalse(head.containsKey(3));

        // tailMap from 3 (inclusive) => 3,4,null
        ConcurrentNavigableMap<Integer, String> tail = map.tailMap(3, true);
        assertEquals(3, tail.size());
        assertTrue(tail.containsKey(3));
        assertTrue(tail.containsKey(4));
        assertTrue(tail.containsKey(null));
    }

    @Test
    public void testKeyNavigableSetBasicOperations() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = newMap();

        map.put("a", 1);
        map.put("c", 3);
        map.put("b", 2);
        map.put(null, 0);

        NavigableSet<String> keySet = map.navigableKeySet();

        // size and contains
        assertEquals(4, keySet.size());
        assertTrue(keySet.contains("a"));
        assertTrue(keySet.contains(null));

        // lower / floor / ceiling / higher
        assertEquals("a", keySet.lower("b"));
        assertEquals("b", keySet.floor("b"));
        assertEquals("b", keySet.ceiling("b"));
        assertEquals("c", keySet.higher("b"));
        assertNull(keySet.lower("a"));
        assertEquals("a", keySet.higher(null)); // null is greatest, so higher(null) == null

        // pollFirst and pollLast
        assertEquals("a", keySet.pollFirst());
        assertFalse(keySet.contains("a"));
        assertEquals(null, keySet.pollLast());
        assertFalse(keySet.contains(null));

        // after polling, remaining keys are b and c
        assertEquals(2, keySet.size());
        assertTrue(keySet.contains("b"));
        assertTrue(keySet.contains("c"));
    }

    @Test
    public void testKeyNavigableSetDescendingSetAndIterator() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = newMap();

        map.put("x", 24);
        map.put("y", 25);
        map.put("z", 26);
        map.put(null, 0);

        NavigableSet<String> descSet = map.descendingKeySet();

        Iterator<String> it = descSet.iterator();
        assertNull(it.next());
        assertEquals("z", it.next());
        assertEquals("y", it.next());
        assertEquals("x", it.next());
        assertFalse(it.hasNext());

        // descendingSet should reflect changes in the original map
        map.remove("y");
        assertFalse(descSet.contains("y"));
        assertEquals(3, descSet.size());
    }

    @Test
    public void testKeyNavigableSetSubSetHeadSetTailSet() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = newMap();

        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        map.put(4, "four");
        map.put(null, "null");

        NavigableSet<Integer> ks = map.navigableKeySet();

        // subSet 2 (inclusive) .. 4 (exclusive) => 2,3
        NavigableSet<Integer> subset = ks.subSet(2, true, 4, false);
        assertEquals(2, subset.size());
        assertTrue(subset.contains(2));
        assertTrue(subset.contains(3));
        assertFalse(subset.contains(4));

        // headSet up to 3 (exclusive) => 1,2
        NavigableSet<Integer> headset = ks.headSet(3, false);
        assertEquals(2, headset.size());
        assertTrue(headset.contains(1));
        assertTrue(headset.contains(2));

        // tailSet from 3 (inclusive) => 3,4,null
        NavigableSet<Integer> tailset = ks.tailSet(3, true);
        assertEquals(3, tailset.size());
        assertTrue(tailset.contains(3));
        assertTrue(tailset.contains(4));
        assertTrue(tailset.contains(null));
    }

    @Test
    public void testEntrySetSetValueUpdatesMap() {
        ConcurrentNavigableMapNullSafe<String, String> map = newMap();

        map.put("key", "old");
        Entry<String, String> entry = map.firstEntry();
        assertEquals("key", entry.getKey());
        assertEquals("old", entry.getValue());

        // Update via setValue
        entry.setValue("new");
        assertEquals("new", map.get("key"));
        assertEquals("new", map.firstEntry().getValue());
    }

    @Test
    public void testDescendingMapViewsAndNullKeyPosition() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = newMap();

        map.put("a", 1);
        map.put("b", 2);
        map.put(null, 0);

        // descendingMap should have null first
        ConcurrentNavigableMap<String, Integer> desc = map.descendingMap();
        Iterator<String> it = desc.keySet().iterator();
        assertNull(it.next());
        assertEquals("b", it.next());
        assertEquals("a", it.next());

        // firstKey of descending map is null, lastKey is "a"
        assertNull(desc.firstKey());
        assertEquals("a", desc.lastKey());
    }

    @Test
    public void testClearAndIsEmptyBehaviors() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = newMap();

        map.put(1, "one");
        map.put(2, "two");
        map.put(null, "null");

        assertFalse(map.isEmpty());
        assertEquals(3, map.size());

        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        // keySet should also be empty
        assertTrue(map.keySet().isEmpty());
        assertTrue(map.navigableKeySet().isEmpty());
    }

    @Test
    public void testContainsValueWithNullSentinelValue() {
        ConcurrentNavigableMapNullSafe<String, String> map = newMap();

        map.put("k1", null);
        map.put(null, "vnullkey");

        // The map should report containing a null value
        assertTrue(map.containsValue(null));

        // And contain the specific non‑null value for the null key
        assertTrue(map.containsValue("vnullkey"));
    }

    @Test
    public void testPutIfAbsentAndReplaceOperations() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = newMap();

        map.putIfAbsent("x", 10);
        assertEquals(Integer.valueOf(10), map.get("x"));

        // putIfAbsent should not overwrite existing key
        map.putIfAbsent("x", 20);
        assertEquals(Integer.valueOf(10), map.get("x"));

        // replace with old value match
        boolean replaced = map.replace("x", 10, 30);
        assertTrue(replaced);
        assertEquals(Integer.valueOf(30), map.get("x"));

        // replace with wrong old value should fail
        boolean notReplaced = map.replace("x", 10, 40);
        assertFalse(notReplaced);
        assertEquals(Integer.valueOf(30), map.get("x"));

        // replace(key, newValue) unconditionally
        Integer old = map.replace("x", 50);
        assertEquals(Integer.valueOf(30), old);
        assertEquals(Integer.valueOf(50), map.get("x"));
    }

    @Test
    public void testComputeIfAbsentAndMerge() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = newMap();

        // computeIfAbsent should compute when missing
        Integer val = map.computeIfAbsent("alpha", k -> 100);
        assertEquals(Integer.valueOf(100), val);
        assertEquals(Integer.valueOf(100), map.get("alpha"));

        // computeIfAbsent should not recompute when present
        Integer same = map.computeIfAbsent("alpha", k -> 200);
        assertEquals(Integer.valueOf(100), same);

        // merge with existing key
        Integer merged = map.merge("alpha", 50, Integer::sum);
        assertEquals(Integer.valueOf(150), merged);
        assertEquals(Integer.valueOf(150), map.get("alpha"));

        // merge with absent key
        Integer mergedNew = map.merge("beta", 20, Integer::sum);
        assertEquals(Integer.valueOf(20), mergedNew);
        assertEquals(Integer.valueOf(20), map.get("beta"));
    }
}
