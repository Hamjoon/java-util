package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentNavigableMapNullSafeTest {

    /** Helper to create a map with natural ordering */
    private <K, V> ConcurrentNavigableMapNullSafe<K, V> createMap() {
        return new ConcurrentNavigableMapNullSafe<>();
    }

    /** Helper to create a map with a supplied comparator */
    private <K, V> ConcurrentNavigableMapNullSafe<K, V> createMap(Comparator<? super K> cmp) {
        return new ConcurrentNavigableMapNullSafe<>(cmp);
    }

    @Test
    public void testPutAndGetNullKey() {
        ConcurrentNavigableMapNullSafe<String, String> map = createMap();
        assertNull(map.get(null));

        map.put(null, "nullValue");
        assertEquals("nullValue", map.get(null));
        assertEquals(1, map.size());

        // Overwrite null key value
        map.put(null, "newNullValue");
        assertEquals("newNullValue", map.get(null));
        assertEquals(1, map.size());
    }

    @Test
    public void testOrderingWithNullKey_NaturalOrder() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createMap();
        map.put("b", 2);
        map.put("a", 1);
        map.put(null, 99);

        // natural order: a, b, null
        assertEquals("a", map.firstKey());
        assertEquals(null, map.lastKey());

        // keySet iteration order should reflect the same ordering
        Iterator<String> it = map.keySet().iterator();
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertEquals(null, it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testDescendingMapNullKeyFirst() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createMap();
        map.put("x", 10);
        map.put("y", 20);
        map.put(null, 0);

        ConcurrentNavigableMap<String, Integer> desc = map.descendingMap();

        // In descending view null is first
        assertEquals(null, desc.firstKey());
        assertEquals("y", desc.lastKey());

        // descendingKeySet iterator order: null, y, x
        Iterator<String> dit = desc.navigableKeySet().iterator();
        assertEquals(null, dit.next());
        assertEquals("y", dit.next());
        assertEquals("x", dit.next());
        assertFalse(dit.hasNext());
    }

    @Test
    public void testNavigationalMethodsWithNullKey() {
        ConcurrentNavigableMapNullSafe<String, String> map = createMap();
        map.put("a", "A");
        map.put("c", "C");
        map.put(null, "NULL");

        // lower/ floor / ceiling / higher for existing keys
        assertNull(map.lowerKey("a"));               // nothing lower than first key
        assertEquals("a", map.floorKey("a"));
        assertEquals("a", map.ceilingKey("a"));
        assertEquals("c", map.higherKey("a"));

        // for a key between a and c
        assertEquals("a", map.lowerKey("b"));
        assertEquals("a", map.floorKey("b"));
        assertEquals("c", map.ceilingKey("b"));
        assertEquals("c", map.higherKey("b"));

        // for null key (considered last)
        assertEquals("c", map.lowerKey(null));
        assertEquals(null, map.floorKey(null));
        assertEquals(null, map.ceilingKey(null));
        assertNull(map.higherKey(null));
    }

    @Test
    public void testSubMapExcludingNullKey() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createMap();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        map.put(null, 99);

        // subMap from "a" inclusive to "c" exclusive -> should contain a and b
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("a", true, "c", false);
        assertEquals(2, sub.size());
        assertTrue(sub.containsKey("a"));
        assertTrue(sub.containsKey("b"));
        assertFalse(sub.containsKey("c"));
        assertFalse(sub.containsKey(null));
    }

    @Test
    public void testHeadMapIncludingNullKey() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createMap();
        map.put("a", 1);
        map.put("b", 2);
        map.put(null, 99);

        // headMap up to null inclusive should contain a, b, null
        ConcurrentNavigableMap<String, Integer> head = map.headMap(null, true);
        assertEquals(3, head.size());
        assertTrue(head.containsKey("a"));
        assertTrue(head.containsKey("b"));
        assertTrue(head.containsKey(null));
    }

    @Test
    public void testTailMapStartingAtNullKey() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createMap();
        map.put("a", 1);
        map.put(null, 99);
        map.put("b", 2); // natural order places null after b, but we still add it

        // tailMap from null inclusive should contain only null (since null is last)
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap(null, true);
        assertEquals(1, tail.size());
        assertTrue(tail.containsKey(null));
        assertFalse(tail.containsKey("a"));
        assertFalse(tail.containsKey("b"));
        assertEquals(Integer.valueOf(99), tail.get(null));
    }

    @Test
    public void testKeySetContainsAndRemoveNullKey() {
        ConcurrentNavigableMapNullSafe<String, String> map = createMap();
        map.put("x", "X");
        map.put(null, "NULL");

        NavigableSet<String> ks = map.navigableKeySet();
        assertTrue(ks.contains(null));
        assertTrue(ks.contains("x"));

        assertTrue(ks.remove(null));
        assertFalse(ks.contains(null));
        assertEquals(1, map.size());
        assertNull(map.get(null));
    }

    @Test
    public void testKeySetNavigableOperations() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createMap();
        map.put("a", 1);
        map.put("c", 3);
        map.put(null, 99);

        NavigableSet<String> ks = map.navigableKeySet();

        // lower/floor/ceiling/higher relative to "b"
        assertEquals("a", ks.lower("b"));
        assertEquals("a", ks.floor("b"));
        assertEquals("c", ks.ceiling("b"));
        assertEquals("c", ks.higher("b"));

        // null handling
        assertEquals("c", ks.lower(null));
        assertEquals(null, ks.floor(null));
        assertEquals(null, ks.ceiling(null));
        assertNull(ks.higher(null));
    }

    @Test
    public void testPollFirstAndLastEntry() {
        ConcurrentNavigableMapNullSafe<String, String> map = createMap();
        map.put("b", "B");
        map.put("a", "A");
        map.put(null, "NULL");

        // pollFirstEntry should return entry for "a"
        Map.Entry<String, String> first = map.pollFirstEntry();
        assertEquals("a", first.getKey());
        assertEquals("A", first.getValue());
        assertFalse(map.containsKey("a"));

        // pollLastEntry should return entry for null
        Map.Entry<String, String> last = map.pollLastEntry();
        assertEquals(null, last.getKey());
        assertEquals("NULL", last.getValue());
        assertFalse(map.containsKey(null));
    }

    @Test
    public void testEntrySetSetValueUnmasking() {
        ConcurrentNavigableMapNullSafe<String, String> map = createMap();
        map.put(null, "old");
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        assertEquals(1, entrySet.size());

        Map.Entry<String, String> entry = entrySet.iterator().next();
        assertNull(entry.getKey());
        assertEquals("old", entry.getValue());

        // change value via entry.setValue
        entry.setValue("new");
        assertEquals("new", map.get(null));
    }

    @Test
    public void testCustomComparatorReverseOrder() {
        Comparator<Integer> reverse = Collections.reverseOrder();
        ConcurrentNavigableMapNullSafe<Integer, String> map = createMap(reverse);
        map.put(1, "one");
        map.put(2, "two");
        map.put(null, "null");

        // reverse order: 2,1,null
        assertEquals(Integer.valueOf(2), map.firstKey());
        assertEquals(null, map.lastKey());

        // descending map should flip reverse order, yielding null first, then 1, then 2
        NavigableSet<Integer> descKeys = map.descendingKeySet();
        Iterator<Integer> dit = descKeys.iterator();
        assertEquals(null, dit.next());
        assertEquals(Integer.valueOf(1), dit.next());
        assertEquals(Integer.valueOf(2), dit.next());
        assertFalse(dit.hasNext());
    }

    @Test
    public void testMixedKeyTypesOrderingByClassName() {
        // No comparator supplied; keys of different classes ordered by class name then identity hash.
        ConcurrentNavigableMapNullSafe<Object, String> map = createMap();
        map.put("string", "S");
        map.put(10, "I");
        map.put(null, "NULL");

        // Class name of Integer ("java.lang.Integer") < String ("java.lang.String")
        // So natural ordering: 10, "string", null
        Iterator<Object> it = map.keySet().iterator();
        assertEquals(Integer.valueOf(10), it.next());
        assertEquals("string", it.next());
        assertEquals(null, it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testSubSetViaKeySet() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createMap();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        map.put(null, 99);

        NavigableSet<String> ks = map.navigableKeySet();
        NavigableSet<String> sub = ks.subSet("a", true, "c", false);
        assertEquals(2, sub.size());
        assertTrue(sub.contains("a"));
        assertTrue(sub.contains("b"));
        assertFalse(sub.contains("c"));
        assertFalse(sub.contains(null));
    }

    @Test
    public void testHeadSetAndTailSetViaKeySet() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createMap();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        map.put(null, 99);

        NavigableSet<String> ks = map.navigableKeySet();

        NavigableSet<String> head = ks.headSet("b", false);
        assertEquals(1, head.size());
        assertTrue(head.contains("a"));

        NavigableSet<String> tail = ks.tailSet("b", true);
        assertEquals(3, tail.size());
        assertTrue(tail.contains("b"));
        assertTrue(tail.contains("c"));
        assertTrue(tail.contains(null));
    }

    @Test
    public void testClearAndIsEmpty() {
        ConcurrentNavigableMapNullSafe<String, String> map = createMap();
        map.put("x", "X");
        map.put(null, "NULL");
        assertFalse(map.isEmpty());

        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertFalse(map.containsKey("x"));
        assertFalse(map.containsKey(null));
    }
}
