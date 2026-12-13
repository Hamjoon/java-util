package com.cedarsoftware.util;

import org.junit.Test;
import java.util.*;
import java.util.concurrent.ConcurrentNavigableMap;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafeTest {

    /** Helper to create a map with natural ordering (String keys). */
    private ConcurrentNavigableMapNullSafe<String, String> createNaturalMap() {
        return new ConcurrentNavigableMapNullSafe<>();
    }

    /** Helper to create a map with a reverse‑order comparator. */
    private ConcurrentNavigableMapNullSafe<String, String> createReverseMap() {
        Comparator<String> reverse = Comparator.<String>reverseOrder();
        return new ConcurrentNavigableMapNullSafe<>(reverse);
    }

    @Test
    public void testConstructorAndComparator() {
        ConcurrentNavigableMapNullSafe<String, String> natural = createNaturalMap();
        assertNull("Natural ordering should return null comparator", natural.comparator());

        ConcurrentNavigableMapNullSafe<String, String> reverse = createReverseMap();
        assertNotNull("Reverse map should have a comparator", reverse.comparator());
        assertEquals("Comparator must be the one supplied", Comparator.<String>reverseOrder(), reverse.comparator());
    }

    @Test
    public void testBasicPutGetRemoveAndNullHandling() {
        ConcurrentNavigableMapNullSafe<String, String> map = createNaturalMap();

        // normal keys
        assertNull(map.put("a", "A"));
        assertNull(map.put("b", "B"));
        // null key
        assertNull(map.put(null, "NULL"));
        // null value
        assertNull(map.put("c", null));

        assertEquals(4, map.size());
        assertEquals("A", map.get("a"));
        assertEquals("B", map.get("b"));
        assertEquals("NULL", map.get(null));
        assertNull(map.get("c"));

        // remove key
        assertEquals("A", map.remove("a"));
        assertFalse(map.containsKey("a"));
        assertEquals(3, map.size());

        // clear
        map.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testContainsKeyAndValue() {
        ConcurrentNavigableMapNullSafe<String, String> map = createNaturalMap();
        map.put("x", "X");
        map.put(null, null);

        assertTrue(map.containsKey("x"));
        assertTrue(map.containsKey(null));
        assertFalse(map.containsKey("y"));

        assertTrue(map.containsValue("X"));
        assertTrue(map.containsValue(null));
        assertFalse(map.containsValue("Y"));
    }

    @Test
    public void testPutAllAndEntrySet() {
        ConcurrentNavigableMapNullSafe<String, String> map = createNaturalMap();
        Map<String, String> src = new HashMap<>();
        src.put("k1", "v1");
        src.put(null, "nullV");
        src.put("k2", null);
        map.putAll(src);

        assertEquals(3, map.size());
        assertEquals("v1", map.get("k1"));
        assertEquals("nullV", map.get(null));
        assertNull(map.get("k2"));

        Set<Map.Entry<String, String>> entries = map.entrySet();
        assertEquals(3, entries.size());

        // Verify that entry equals / hashCode work as expected
        for (Map.Entry<String, String> e : entries) {
            Map.Entry<String, String> same = map.entrySet().stream()
                    .filter(x -> Objects.equals(x.getKey(), e.getKey()))
                    .findFirst().orElse(null);
            assertNotNull(same);
            assertEquals(e, same);
            assertEquals(e.hashCode(), same.hashCode());
        }
    }

    @Test
    public void testGetOrDefaultAndPutIfAbsent() {
        ConcurrentNavigableMapNullSafe<String, String> map = createNaturalMap();
        map.put("a", "A");

        assertEquals("A", map.getOrDefault("a", "default"));
        assertEquals("default", map.getOrDefault("b", "default"));

        assertEquals("default", map.putIfAbsent("b", "B"));
        assertEquals("B", map.get("b"));
        // existing key does not change
        assertEquals("A", map.putIfAbsent("a", "newA"));
        assertEquals("A", map.get("a"));
    }

    @Test
    public void testRemoveKeyValueAndReplace() {
        ConcurrentNavigableMapNullSafe<String, String> map = createNaturalMap();
        map.put("k", "v1");
        map.put("k2", null);

        assertFalse(map.remove("k", "wrong"));
        assertTrue(map.remove("k", "v1"));
        assertFalse(map.containsKey("k"));

        // replace with old value check
        assertFalse(map.replace("k2", "notNull", "new"));
        assertTrue(map.replace("k2", null, "new"));
        assertEquals("new", map.get("k2"));

        // replace without old value
        map.put("k3", "old");
        assertEquals("old", map.replace("k3", "new"));
        assertEquals("new", map.get("k3"));
    }

    @Test
    public void testComputeIfAbsentComputeAndMerge() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();

        // computeIfAbsent
        Integer val = map.computeIfAbsent("cnt", k -> 1);
        assertEquals(Integer.valueOf(1), val);
        assertEquals(Integer.valueOf(1), map.get("cnt"));

        // compute (increment)
        Integer newVal = map.compute("cnt", (k, v) -> v + 1);
        assertEquals(Integer.valueOf(2), newVal);
        assertEquals(Integer.valueOf(2), map.get("cnt"));

        // merge (add)
        Integer merged = map.merge("cnt", 3, Integer::sum);
        assertEquals(Integer.valueOf(5), merged);
        assertEquals(Integer.valueOf(5), map.get("cnt"));

        // merge with null existing value
        map.put("nullKey", null);
        Integer mergedNull = map.merge("nullKey", 10, Integer::sum);
        assertEquals(Integer.valueOf(10), mergedNull);
        assertEquals(Integer.valueOf(10), map.get("nullKey"));
    }

    @Test
    public void testNavigationalMethodsAscending() {
        ConcurrentNavigableMapNullSafe<String, String> map = createNaturalMap();
        map.put("a", "A");
        map.put("c", "C");
        map.put("e", "E");
        map.put(null, "NULL");

        // lower / floor / ceiling / higher
        assertNull(map.lowerKey("a"));        // nothing lower than first
        assertEquals("a", map.floorKey("a"));
        assertEquals("a", map.ceilingKey("a"));
        assertEquals("c", map.higherKey("a"));

        assertEquals("c", map.lowerKey("e"));
        assertEquals("e", map.floorKey("e"));
        assertEquals("e", map.ceilingKey("e"));
        assertNull(map.higherKey("e"));      // e is highest non‑null

        // null key handling: null is last
        assertEquals("e", map.lowerKey(null));
        assertEquals(null, map.floorKey(null));
        assertEquals(null, map.ceilingKey(null));
        assertNull(map.higherKey(null));

        // first / last entry
        assertEquals("a", map.firstKey());
        assertEquals(null, map.lastKey());

        Map.Entry<String, String> first = map.firstEntry();
        assertEquals("a", first.getKey());
        assertEquals("A", first.getValue());

        Map.Entry<String, String> last = map.lastEntry();
        assertEquals(null, last.getKey());
        assertEquals("NULL", last.getValue());

        // pollFirst / pollLast
        Map.Entry<String, String> polledFirst = map.pollFirstEntry();
        assertEquals("a", polledFirst.getKey());
        assertEquals("A", polledFirst.getValue());
        assertEquals(3, map.size());

        Map.Entry<String, String> polledLast = map.pollLastEntry();
        assertEquals(null, polledLast.getKey());
        assertEquals("NULL", polledLast.getValue());
        assertEquals(2, map.size());
    }

    @Test
    public void testDescendingMapAndKeySetOrdering() {
        ConcurrentNavigableMapNullSafe<String, String> map = createNaturalMap();
        map.put("a", "A");
        map.put("b", "B");
        map.put(null, "NULL");

        ConcurrentNavigableMap<String, String> desc = map.descendingMap();

        // In descending view null key should be first
        assertEquals(null, desc.firstKey());
        assertEquals("b", desc.lastKey());

        // descending key set iterator order
        Iterator<String> it = desc.navigableKeySet().iterator();
        List<String> keys = new ArrayList<>();
        while (it.hasNext()) keys.add(it.next());
        assertEquals(Arrays.asList(null, "b", "a"), keys);
    }

    @Test
    public void testSubMapHeadMapTailMapBoundariesIncludingNull() {
        ConcurrentNavigableMapNullSafe<String, String> map = createNaturalMap();
        map.put("a", "A");
        map.put("c", "C");
        map.put("e", "E");
        map.put(null, "NULL");

        // subMap a..e (inclusive a, exclusive e)
        ConcurrentNavigableMap<String, String> sub = map.subMap("a", true, "e", false);
        assertTrue(sub.containsKey("a"));
        assertTrue(sub.containsKey("c"));
        assertFalse(sub.containsKey("e"));
        assertFalse(sub.containsKey(null));

        // headMap up to null (exclusive) – should contain all non‑null keys
        ConcurrentNavigableMap<String, String> head = map.headMap(null, false);
        assertEquals(3, head.size());
        assertTrue(head.containsKey("a"));
        assertTrue(head.containsKey("c"));
        assertTrue(head.containsKey("e"));
        assertFalse(head.containsKey(null));

        // tailMap from null (inclusive) – should contain only the null key
        ConcurrentNavigableMap<String, String> tail = map.tailMap(null, true);
        assertEquals(1, tail.size());
        assertTrue(tail.containsKey(null));
    }

    @Test
    public void testKeyNavigableSetOperations() {
        ConcurrentNavigableMapNullSafe<String, String> map = createNaturalMap();
        map.put("a", "A");
        map.put("c", "C");
        map.put("e", "E");
        map.put(null, "NULL");

        NavigableSet<String> keySet = map.navigableKeySet();

        // size and contains
        assertEquals(4, keySet.size());
        assertTrue(keySet.contains("c"));
        assertTrue(keySet.contains(null));
        assertFalse(keySet.contains("z"));

        // lower / floor / ceiling / higher
        assertEquals("c", keySet.lower("e"));
        assertEquals("e", keySet.floor("e"));
        assertEquals("e", keySet.ceiling("e"));
        assertNull(keySet.higher("e")); // e is highest non‑null

        // null key behavior
        assertEquals("e", keySet.lower(null));
        assertNull(keySet.floor(null));
        assertNull(keySet.ceiling(null));
        assertNull(keySet.higher(null));

        // pollFirst removes the smallest (a)
        assertEquals("a", keySet.pollFirst());
        assertFalse(keySet.contains("a"));
        assertEquals(3, keySet.size());

        // pollLast removes null key (last in ascending)
        assertEquals(null, keySet.pollLast());
        assertFalse(keySet.contains(null));
        assertEquals(2, keySet.size());

        // descending iterator order after removals
        Iterator<String> descIt = keySet.descendingIterator();
        List<String> descKeys = new ArrayList<>();
        while (descIt.hasNext()) descKeys.add(descIt.next());
        assertEquals(Arrays.asList("e", "c"), descKeys);
    }

    @Test
    public void testKeySetSubSetHeadSetTailSetViews() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = createNaturalMap();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        map.put("d", 4);
        map.put(null, 5);

        NavigableSet<String> ks = map.navigableKeySet();

        // subSet from "b" (inclusive) to "d" (exclusive) -> b, c
        NavigableSet<String> sub = ks.subSet("b", true, "d", false);
        assertEquals(new HashSet<>(Arrays.asList("b", "c")), new HashSet<>(sub));

        // headSet up to "c" (exclusive) -> a, b
        NavigableSet<String> head = ks.headSet("c", false);
        assertEquals(new HashSet<>(Arrays.asList("a", "b")), new HashSet<>(head));

        // tailSet from "c" (inclusive) -> c, d, null
        NavigableSet<String> tail = ks.tailSet("c", true);
        assertTrue(tail.containsAll(Arrays.asList("c", "d", null)));
        assertEquals(3, tail.size());
    }

    @Test
    public void testEqualsHashCodeAndToString() {
        ConcurrentNavigableMapNullSafe<String, String> map1 = createNaturalMap();
        ConcurrentNavigableMapNullSafe<String, String> map2 = createNaturalMap();

        map1.put("x", "X");
        map1.put(null, "NULL");
        map2.put("x", "X");
        map2.put(null, "NULL");

        assertEquals(map1, map2);
        assertEquals(map1.hashCode(), map2.hashCode());

        String str = map1.toString();
        assertTrue(str.contains("x=X"));
        assertTrue(str.contains("null=NULL"));
    }

    @Test
    public void testCustomComparatorInfluencesOrdering() {
        Comparator<String> lengthComp = Comparator.comparingInt(String::length);
        ConcurrentNavigableMapNullSafe<String, String> map = new ConcurrentNavigableMapNullSafe<>(lengthComp);

        map.put("aa", "two");
        map.put("b", "one");
        map.put("ccc", "three");
        map.put(null, "null");

        // According to length comparator: b (1), aa (2), ccc (3), null (last)
        assertEquals("b", map.firstKey());
        assertEquals(null, map.lastKey());

        // descending map should reverse that order, null first
        ConcurrentNavigableMap<String, String> desc = map.descendingMap();
        assertEquals(null, desc.firstKey());
        assertEquals("ccc", desc.lastKey());
    }
}
