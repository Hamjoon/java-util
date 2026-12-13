package com.cedarsoftware.util;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConcurrentNavigableMapNullSafe}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction with natural ordering and with a custom comparator.</li>
 *   <li>Correct handling of {@code null} keys and values (sentinel logic).</li>
 *   <li>All navigational methods (subMap, headMap, tailMap, lower/ floor/ ceiling/ higher, first/last, poll).</li>
 *   <li>Key set view (including {@code NavigableSet} operations such as lower, floor, pollFirst, descendingIterator, etc.).</li>
 *   <li>Descending map view and its ordering.</li>
 *   <li>Edge cases: empty map, single element map, inclusive/exclusive bounds, and mixed key types.</li>
 * </ul>
 *
 * No mocking is used – only the public API of {@code ConcurrentNavigableMapNullSafe}
 * and the methods inherited from {@link AbstractConcurrentNullSafeMap}.
 */
public class ConcurrentNavigableMapNullSafeTest {

    /* ---------------------------------------------------------------------- */
    /*  Helper factories                                                     */
    /* ---------------------------------------------------------------------- */

    /** Natural‑ordering map (keys must be {@link Comparable}). */
    private <K extends Comparable<K>, V> ConcurrentNavigableMapNullSafe<K, V> naturalMap() {
        return new ConcurrentNavigableMapNullSafe<>();
    }

    /** Map with a custom comparator that orders integers in reverse. */
    private ConcurrentNavigableMapNullSafe<Integer, String> reverseIntMap() {
        Comparator<Integer> reverse = Comparator.<Integer>reverseOrder();
        return new ConcurrentNavigableMapNullSafe<>(reverse);
    }

    /* ---------------------------------------------------------------------- */
    /*  Construction & Comparator                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorUsesNaturalOrdering() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        // natural ordering – put keys out of order and verify iteration order
        map.put("c", 3);
        map.put("a", 1);
        map.put("b", 2);
        Iterator<String> it = map.keySet().iterator();
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertEquals("c", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testConstructorWithCustomComparator() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = reverseIntMap();
        map.put(1, "one");
        map.put(3, "three");
        map.put(2, "two");
        // reverse order: 3,2,1
        Iterator<Integer> it = map.keySet().iterator();
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(1), it.next());
        assertFalse(it.hasNext());
        // comparator() must return the original comparator (reverse order)
        assertEquals(Comparator.<Integer>reverseOrder(), map.comparator());
    }

    /* ---------------------------------------------------------------------- */
    /*  Null‑key handling                                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testNullKeyIsStoredAndReturnedCorrectly() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = naturalMap();
        map.put(null, 42);                     // null key, non‑null value
        map.put("a", 1);
        map.put("b", 2);

        // Null key should be considered the *largest* key in ascending view
        assertEquals(Integer.valueOf(1), map.firstEntry().getValue());
        assertEquals(Integer.valueOf(42), map.lastEntry().getValue());

        // Retrieval by null works
        assertEquals(Integer.valueOf(42), map.get(null));

        // NavigableKeySet ordering – null key last
        List<String> keys = new ArrayList<>(map.keySet());
        assertEquals(Arrays.asList("a", "b", null), keys);
    }

    @Test
    public void testNullValueIsStoredAndReturnedCorrectly() {
        ConcurrentNavigableMapNullSafe<String, String> map = naturalMap();
        map.put("x", null);
        assertTrue(map.containsKey("x"));
        assertNull(map.get("x"));
        // firstEntry should expose null value
        assertNull(map.firstEntry().getValue());
    }

    /* ---------------------------------------------------------------------- */
    /*  Navigational methods – basic scenarios                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testLowerAndHigherEntries() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = naturalMap();
        map.put(10, "ten");
        map.put(20, "twenty");
        map.put(30, "thirty");

        // lower of 20 is 10
        assertEquals(Integer.valueOf(10), map.lowerKey(20));
        assertEquals("ten", map.lowerEntry(20).getValue());

        // higher of 20 is 30
        assertEquals(Integer.valueOf(30), map.higherKey(20));
        assertEquals("thirty", map.higherEntry(20).getValue());

        // edge cases
        assertNull(map.lowerKey(10));
        assertNull(map.higherKey(30));
    }

    @Test
    public void testFloorAndCeilingEntries() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = naturalMap();
        map.put(5, "five");
        map.put(15, "fifteen");
        map.put(25, "twenty‑five");

        // floor of 15 is 15 itself
        assertEquals(Integer.valueOf(15), map.floorKey(15));
        assertEquals("fifteen", map.floorEntry(15).getValue());

        // ceiling of 15 is 15 itself
        assertEquals(Integer.valueOf(15), map.ceilingKey(15));
        assertEquals("fifteen", map.ceilingEntry(15).getValue());

        // floor of 12 is 5
        assertEquals(Integer.valueOf(5), map.floorKey(12));
        // ceiling of 12 is 15
        assertEquals(Integer.valueOf(15), map.ceilingKey(12));
    }

    @Test
    public void testFirstAndLastEntriesAndKeys() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = naturalMap();
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put(null, 99);   // null key should be last

        assertEquals("alpha", map.firstKey());
        assertEquals("beta", map.lastKey());   // because null is last, "beta" is the last *non‑null* key

        // pollFirst removes "alpha"
        Map.Entry<String, Integer> first = map.pollFirstEntry();
        assertEquals("alpha", first.getKey());
        assertEquals(Integer.valueOf(1), first.getValue());
        assertFalse(map.containsKey("alpha"));

        // pollLast removes null key entry
        Map.Entry<String, Integer> last = map.pollLastEntry();
        assertNull(last.getKey()); // null key unmasked
        assertEquals(Integer.valueOf(99), last.getValue());
        assertFalse(map.containsKey(null));
    }

    /* ---------------------------------------------------------------------- */
    /*  Sub‑map, head‑map, tail‑map (including inclusive / exclusive bounds)  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSubMapInclusiveExclusive() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = naturalMap();
        for (int i = 1; i <= 5; i++) {
            map.put(i, "v" + i);
        }

        // subMap 2 (inclusive) .. 4 (exclusive) => 2,3
        ConcurrentNavigableMap<Integer, String> sub = map.subMap(2, true, 4, false);
        assertEquals(2, sub.size());
        assertTrue(sub.containsKey(2));
        assertTrue(sub.containsKey(3));
        assertFalse(sub.containsKey(4));

        // headMap up to 3 (exclusive) => 1,2
        ConcurrentNavigableMap<Integer, String> head = map.headMap(3, false);
        assertEquals(2, head.size());
        assertTrue(head.containsKey(1));
        assertTrue(head.containsKey(2));
        assertFalse(head.containsKey(3));

        // tailMap from 3 (inclusive) => 3,4,5
        ConcurrentNavigableMap<Integer, String> tail = map.tailMap(3, true);
        assertEquals(3, tail.size());
        assertTrue(tail.containsKey(3));
        assertTrue(tail.containsKey(5));
    }

    @Test
    public void testSubMapWithNullBoundaries() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = naturalMap();
        map.put("a", 1);
        map.put("b", 2);
        map.put(null, 99); // null is last

        // subMap from "a" (inclusive) to null (exclusive) => "a","b"
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("a", true, null, false);
        assertEquals(2, sub.size());
        assertTrue(sub.containsKey("a"));
        assertTrue(sub.containsKey("b"));
        assertFalse(sub.containsKey(null));

        // headMap to null (exclusive) should contain all non‑null keys
        ConcurrentNavigableMap<String, Integer> head = map.headMap(null, false);
        assertEquals(2, head.size());
        assertTrue(head.containsKey("a"));
        assertTrue(head.containsKey("b"));
        assertFalse(head.containsKey(null));

        // tailMap from null (inclusive) should contain only the null key
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap(null, true);
        assertEquals(1, tail.size());
        assertTrue(tail.containsKey(null));
    }

    /* ---------------------------------------------------------------------- */
    /*  Descending map and descending key set                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDescendingMapOrdering() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = naturalMap();
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        map.put(null, "null"); // null key should appear *first* in descending view

        ConcurrentNavigableMap<Integer, String> desc = map.descendingMap();
        Iterator<Integer> it = desc.keySet().iterator();

        // null first
        assertNull(it.next());
        // then descending numeric order
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(1), it.next());
        assertFalse(it.hasNext());

        // descendingKeySet should be identical to desc.keySet()
        NavigableSet<Integer> descendingKeySet = map.descendingKeySet();
        List<Integer> dkList = new ArrayList<>(descendingKeySet);
        assertEquals(Arrays.asList(null, 3, 2, 1), dkList);
    }

    /* ---------------------------------------------------------------------- */
    /*  KeyNavigableSet behavior (exposed via keySet())                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testKeySetBasicOperations() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = naturalMap();
        map.put("x", 10);
        map.put("y", 20);
        map.put(null, 30);

        NavigableSet<String> ks = map.keySet(); // actually a KeyNavigableSet

        // contains / remove
        assertTrue(ks.contains("x"));
        assertTrue(ks.remove("x"));
        assertFalse(ks.contains("x"));
        assertEquals(2, ks.size());

        // lower / floor / ceiling / higher
        assertNull(ks.lower("y"));          // only "y" and null remain; "y" is highest
        assertEquals("y", ks.lower(null));  // null is considered greatest, so lower(null) == "y"
        assertEquals("y", ks.floor("y"));
        assertEquals(null, ks.ceiling(null));
        assertEquals("y", ks.higher("x")); // "x" removed; higher of "x" is "y"

        // pollFirst removes the smallest (which is "y" after "x" removed)
        assertEquals("y", ks.pollFirst());
        assertFalse(ks.contains("y"));
        // pollLast removes the null key (last in ascending view)
        assertNull(ks.pollLast());
        assertFalse(ks.contains(null));
        assertTrue(ks.isEmpty());
    }

    @Test
    public void testKeySetNavigableOperationsWithSubSets() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = naturalMap();
        for (int i = 1; i <= 5; i++) {
            map.put(i, "v" + i);
        }

        NavigableSet<Integer> ks = map.keySet();

        // subSet 2..4 (inclusive both) => 2,3,4
        NavigableSet<Integer> sub = ks.subSet(2, true, 4, true);
        assertEquals(Arrays.asList(2, 3, 4), new ArrayList<>(sub));

        // headSet up to 3 (exclusive) => 1,2
        NavigableSet<Integer> head = ks.headSet(3, false);
        assertEquals(Arrays.asList(1, 2), new ArrayList<>(head));

        // tailSet from 4 (inclusive) => 4,5
        NavigableSet<Integer> tail = ks.tailSet(4, true);
        assertEquals(Arrays.asList(4, 5), new ArrayList<>(tail));

        // descendingSet should iterate in reverse order
        NavigableSet<Integer> descSet = ks.descendingSet();
        assertEquals(Arrays.asList(5, 4, 3, 2, 1), new ArrayList<>(descSet));

        // descendingIterator must match descendingSet iterator
        Iterator<Integer> it = ks.descendingIterator();
        List<Integer> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        assertEquals(new ArrayList<>(descSet), iterated);
    }

    /* ---------------------------------------------------------------------- */
    /*  Mixed key types with natural ordering (fallback to class name)       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testMixedKeyTypesOrderingWithoutComparator() {
        // Keys: Integer, String – not comparable to each other, no comparator supplied.
        ConcurrentNavigableMapNullSafe<Object, String> map = naturalMap();
        map.put(10, "int10");
        map.put("a", "strA");
        map.put(null, "nullV");

        // Ordering: class name comparison, then sentinel for null.
        // "java.lang.Integer" < "java.lang.String", so Integer first, then String, then null.
        List<Object> order = new ArrayList<>(map.keySet());
        assertEquals(Arrays.asList(10, "a", null), order);
    }

    /* ---------------------------------------------------------------------- */
    /*  Error scenarios – illegal arguments (where applicable)               */
    /* ---------------------------------------------------------------------- */

    @Test(expected = ClassCastException.class)
    public void testIncompatibleKeyTypeWithNaturalOrderingThrows() {
        // Natural ordering expects Comparable; inserting a non‑Comparable key without a comparator should fail
        ConcurrentNavigableMapNullSafe<Object, String> map = naturalMap();
        map.put(new Object(), "obj"); // Object does not implement Comparable
        // The failure surfaces when the internal map tries to compare keys (e.g., during a second insertion)
        map.put(1, "int"); // triggers comparison between Object and Integer → ClassCastException
    }

    @Test
    public void testPutAllCopiesAllEntriesIncludingNulls() {
        ConcurrentNavigableMapNullSafe<String, Integer> src = naturalMap();
        src.put("a", 1);
        src.put(null, 99);
        src.put("b", null);

        ConcurrentNavigableMapNullSafe<String, Integer> dst = naturalMap();
        dst.putAll(src);

        assertEquals(3, dst.size());
        assertEquals(Integer.valueOf(1), dst.get("a"));
        assertEquals(Integer.valueOf(99), dst.get(null));
        assertNull(dst.get("b"));
    }

    /* ---------------------------------------------------------------------- */
    /*  toString / equals / hashCode sanity checks (inherited)               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCodeConsistency() {
        ConcurrentNavigableMapNullSafe<String, Integer> m1 = naturalMap();
        ConcurrentNavigableMapNullSafe<String, Integer> m2 = naturalMap();

        m1.put("x", 5);
        m1.put(null, 10);
        m2.put("x", 5);
        m2.put(null, 10);

        assertEquals(m1, m2);
        assertEquals(m1.hashCode(), m2.hashCode());

        // modify one map – should break equality
        m2.put("y", 20);
        assertNotEquals(m1, m2);
    }

    @Test
    public void testToStringContainsAllEntries() {
        ConcurrentNavigableMapNullSafe<String, Integer> map = naturalMap();
        map.put("a", 1);
        map.put(null, 2);
        String s = map.toString();
        // Order: a first, then null
        assertTrue(s.contains("a=1"));
        assertTrue(s.contains("null=2"));
    }
}
