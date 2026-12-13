package com.cedarsoftware.util;

import org.junit.Test;
import java.util.*;
import java.util.concurrent.ConcurrentNavigableMap;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafeTest {

    /** ------------------------------------------------------------
     *  List of public methods (including inherited ones) that are
     *  exercised in this test class.
     *  ------------------------------------------------------------
     *
     *  Comparator<? super K> comparator()
     *  ConcurrentNavigableMap<K,V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive)
     *  ConcurrentNavigableMap<K,V> headMap(K toKey, boolean inclusive)
     *  ConcurrentNavigableMap<K,V> tailMap(K fromKey, boolean inclusive)
     *  ConcurrentNavigableMap<K,V> subMap(K fromKey, K toKey)
     *  ConcurrentNavigableMap<K,V> headMap(K toKey)
     *  ConcurrentNavigableMap<K,V> tailMap(K fromKey)
     *  Map.Entry<K,V> lowerEntry(K key)
     *  K lowerKey(K key)
     *  Map.Entry<K,V> floorEntry(K key)
     *  K floorKey(K key)
     *  Map.Entry<K,V> ceilingEntry(K key)
     *  K ceilingKey(K key)
     *  Map.Entry<K,V> higherEntry(K key)
     *  K higherKey(K key)
     *  Map.Entry<K,V> firstEntry()
     *  Map.Entry<K,V> lastEntry()
     *  Map.Entry<K,V> pollFirstEntry()
     *  Map.Entry<K,V> pollLastEntry()
     *  K firstKey()
     *  K lastKey()
     *  NavigableSet<K> navigableKeySet()
     *  NavigableSet<K> descendingKeySet()
     *  ConcurrentNavigableMap<K,V> descendingMap()
     *  NavigableSet<K> keySet()
     *
     *  Plus all methods from AbstractConcurrentNullSafeMap such as
     *  put, get, size, isEmpty, containsKey, clear, etc.
     */

    /** Helper to create a map with some sample data */
    private ConcurrentNavigableMapNullSafe<String, Integer> createSampleMap() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        return map;
    }

    /** ------------------------------------------------------------
     *  Basic functionality tests
     *  ------------------------------------------------------------ */

    @Test
    public void testPutAndGet() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        assertNull(map.put("x", 10));
        assertEquals(Integer.valueOf(10), map.get("x"));
        assertEquals(1, map.size());
    }

    @Test
    public void testNullKeyHandling() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(null, 99);
        map.put("a", 1);
        map.put("b", 2);

        // In ascending view null key is last
        assertEquals("b", map.lastKey());
        assertEquals(Integer.valueOf(2), map.lastEntry().getValue());

        // In descending view null key is first
        NavigableSet<String> descending = map.descendingKeySet();
        Iterator<String> it = descending.iterator();
        assertTrue(it.hasNext());
        assertNull(it.next()); // null key first
    }

    @Test
    public void testComparatorPreserved() {
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>(reverse);
        map.put("a", 1);
        map.put("b", 2);
        map.put(null, 0);

        // Comparator should be the one we supplied
        assertEquals(reverse, map.comparator());

        // Because of reverse order, 'b' is first (null is still considered greater than any real key)
        assertEquals("b", map.firstKey());
        assertNull(map.lastKey()); // null is last in reverse order as per sentinel handling
    }

    @Test
    public void testNavigationalMethodsWithNonNullKeys() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createSampleMap();

        assertEquals(Integer.valueOf(1), map.lowerEntry("b").getValue());
        assertEquals("a", map.lowerKey("b"));

        assertEquals(Integer.valueOf(2), map.floorEntry("b").getValue());
        assertEquals("b", map.floorKey("b"));

        assertEquals(Integer.valueOf(2), map.ceilingEntry("b").getValue());
        assertEquals("b", map.ceilingKey("b"));

        assertEquals(Integer.valueOf(3), map.higherEntry("b").getValue());
        assertEquals("c", map.higherKey("b"));
    }

    @Test
    public void testFirstAndLastEntries() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createSampleMap();

        assertEquals("a", map.firstKey());
        assertEquals(Integer.valueOf(1), map.firstEntry().getValue());

        assertEquals("c", map.lastKey());
        assertEquals(Integer.valueOf(3), map.lastEntry().getValue());
    }

    @Test
    public void testPollFirstAndLastEntry() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createSampleMap();

        Map.Entry<String,Integer> first = map.pollFirstEntry();
        assertEquals("a", first.getKey());
        assertEquals(Integer.valueOf(1), first.getValue());
        assertFalse(map.containsKey("a"));

        Map.Entry<String,Integer> last = map.pollLastEntry();
        assertEquals("c", last.getKey());
        assertEquals(Integer.valueOf(3), last.getValue());
        assertFalse(map.containsKey("c"));
    }

    @Test
    public void testSubMapInclusiveExclusive() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createSampleMap();
        ConcurrentNavigableMap<String,Integer> sub = map.subMap("a", true, "c", false);
        assertTrue(sub.containsKey("a"));
        assertTrue(sub.containsKey("b"));
        assertFalse(sub.containsKey("c"));
        assertEquals(2, sub.size());
    }

    @Test
    public void testHeadMapAndTailMap() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createSampleMap();

        ConcurrentNavigableMap<String,Integer> head = map.headMap("b", true);
        assertTrue(head.containsKey("a"));
        assertTrue(head.containsKey("b"));
        assertFalse(head.containsKey("c"));
        assertEquals(2, head.size());

        ConcurrentNavigableMap<String,Integer> tail = map.tailMap("b", false);
        assertTrue(tail.containsKey("c"));
        assertFalse(tail.containsKey("a"));
        assertFalse(tail.containsKey("b"));
        assertEquals(1, tail.size());
    }

    @Test
    public void testDescendingMapOrdering() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createSampleMap();
        map.put(null, 0); // add null key

        ConcurrentNavigableMap<String,Integer> desc = map.descendingMap();
        Iterator<String> it = desc.keySet().iterator();

        // In descending view null key should be first
        assertTrue(it.hasNext());
        assertNull(it.next());

        // then c, b, a
        assertEquals("c", it.next());
        assertEquals("b", it.next());
        assertEquals("a", it.next());
        assertFalse(it.hasNext());
    }

    /** ------------------------------------------------------------
     *  Edge‑case and exception tests
     *  ------------------------------------------------------------ */

    @Test(expected = IllegalArgumentException.class)
    public void testSubMapInvalidRangeThrows() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createSampleMap();
        // fromKey > toKey should cause IllegalArgumentException in the underlying SkipListMap
        map.subMap("c", true, "a", false);
    }

    @Test
    public void testKeySetContainsAndRemove() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createSampleMap();
        map.put(null, 99);
        NavigableSet<String> ks = map.navigableKeySet();

        assertTrue(ks.contains("a"));
        assertTrue(ks.contains(null));
        assertFalse(ks.contains("z"));

        // remove a key via the set
        assertTrue(ks.remove("b"));
        assertFalse(map.containsKey("b"));
        assertEquals(3, map.size()); // a, c, null remain
    }

    @Test
    public void testKeySetIteratorRemove() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createSampleMap();
        NavigableSet<String> ks = map.navigableKeySet();
        Iterator<String> it = ks.iterator();

        // remove first element ("a")
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        it.remove();

        assertFalse(map.containsKey("a"));
        assertEquals(2, map.size());
    }

    @Test
    public void testDescendingKeySetIteratorOrder() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createSampleMap();
        map.put(null, 0);
        NavigableSet<String> descSet = map.descendingKeySet();
        Iterator<String> it = descSet.iterator();

        // Expected order: null, c, b, a
        List<String> expected = Arrays.asList(null, "c", "b", "a");
        List<String> actual = new ArrayList<>();
        while (it.hasNext()) {
            actual.add(it.next());
        }
        assertEquals(expected, actual);
    }

    @Test
    public void testEntryEqualityAndHashCode() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createSampleMap();
        Map.Entry<String,Integer> entry1 = map.firstEntry(); // ("a",1)
        Map.Entry<String,Integer> entry2 = map.lowerEntry("b"); // also ("a",1)

        assertEquals(entry1, entry2);
        assertEquals(entry1.hashCode(), entry2.hashCode());
        assertEquals("a=1", entry1.toString());
    }

    @Test
    public void testNullValueHandling() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("x", null);
        map.put(null, null);

        assertTrue(map.containsKey("x"));
        assertTrue(map.containsKey(null));
        assertNull(map.get("x"));
        assertNull(map.get(null));

        // Navigational queries with null values should still work
        assertNull(map.firstEntry().getValue());
        assertNull(map.lastEntry().getValue());
    }

    @Test
    public void testClearAndIsEmpty() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createSampleMap();
        assertFalse(map.isEmpty());
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testContainsValueWithNull() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("k1", null);
        assertTrue(map.containsValue(null));
        assertFalse(map.containsValue(5));
    }

    @Test
    public void testPutIfAbsentAndReplace() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        assertNull(map.putIfAbsent("k", 1));
        assertEquals(Integer.valueOf(1), map.get("k"));
        assertEquals(Integer.valueOf(1), map.putIfAbsent("k", 2)); // existing value returned

        // replace existing
        assertTrue(map.replace("k", 1, 3));
        assertEquals(Integer.valueOf(3), map.get("k"));

        // replace non‑existing
        assertFalse(map.replace("missing", 0, 1));
    }

    @Test
    public void testComputeIfAbsentAndMerge() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.computeIfAbsent("a", k -> 10);
        assertEquals(Integer.valueOf(10), map.get("a"));

        map.merge("a", 5, Integer::sum);
        assertEquals(Integer.valueOf(15), map.get("a"));
    }

    @Test
    public void testNavigableSetSubSetHeadSetTailSet() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createSampleMap();
        map.put(null, 0);
        NavigableSet<String> ks = map.navigableKeySet();

        NavigableSet<String> sub = ks.subSet("a", true, "c", false);
        assertTrue(sub.contains("a"));
        assertTrue(sub.contains("b"));
        assertFalse(sub.contains("c"));
        assertEquals(2, sub.size());

        NavigableSet<String> head = ks.headSet("b", false);
        assertTrue(head.contains("a"));
        assertFalse(head.contains("b"));
        assertEquals(1, head.size());

        NavigableSet<String> tail = ks.tailSet("b", true);
        assertTrue(tail.contains("b"));
        assertTrue(tail.contains("c"));
        assertTrue(tail.contains(null));
        assertEquals(3, tail.size());
    }
}
