package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Comparator;
import java.util.Iterator;
import java.util.Map;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentNavigableMap;

/**
 * JUnit‑4 test suite for {@link ConcurrentNavigableMapNullSafe}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods declared in the class (including the overloaded variants).</li>
 *   <li>Basic map operations (put / get / remove) with null keys and values.</li>
 *   <li>Ordering semantics for null keys (last in ascending view, first in descending view).</li>
 *   <li>Comparator handling (natural ordering and a custom comparator).</li>
 *   <li>Sub‑map, head‑map and tail‑map boundaries (inclusive / exclusive) and illegal‑argument cases.</li>
 *   <li>KeyNavigableSet navigation methods (lower, floor, ceiling, higher, pollFirst, pollLast).</li>
 *   <li>Entry wrapper behaviour (correct un‑masking and setValue).</li>
 * </ul>
 */
public class ConcurrentNavigableMapNullSafeTest {

    // -------------------------------------------------------------------------
    // Helper methods
    // -------------------------------------------------------------------------

    /** Creates a map pre‑populated with three entries, the last one using a null key. */
    private ConcurrentNavigableMapNullSafe<String, String> createSampleMap() {
        ConcurrentNavigableMapNullSafe<String, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", "A");
        map.put("b", "B");
        map.put(null, "NULL");
        return map;
    }

    // -------------------------------------------------------------------------
    // 1.  Constructor & basic map operations
    // -------------------------------------------------------------------------

    @Test
    public void testEmptyMapAndNullKeyHandling() {
        ConcurrentNavigableMapNullSafe<String, String> map = new ConcurrentNavigableMapNullSafe<>();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        // put a null key/value and retrieve it
        map.put(null, null);
        assertFalse(map.isEmpty());
        assertEquals(1, map.size());
        assertNull(map.get(null));
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));

        // remove null key
        assertNull(map.remove(null));
        assertTrue(map.isEmpty());
    }

    @Test
    public void testPutGetRemoveWithNonNullKeys() {
        ConcurrentNavigableMapNullSafe<String, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("x", "X");
        map.put("y", "Y");
        assertEquals("X", map.get("x"));
        assertEquals("Y", map.get("y"));
        assertEquals("X", map.remove("x"));
        assertNull(map.get("x"));
        assertEquals(1, map.size());
    }

    // -------------------------------------------------------------------------
    // 2.  Comparator handling
    // -------------------------------------------------------------------------

    @Test
    public void testNaturalOrderingComparatorIsNull() {
        ConcurrentNavigableMapNullSafe<String, String> map = new ConcurrentNavigableMapNullSafe<>();
        assertNull("Natural ordering should return a null comparator", map.comparator());
    }

    @Test
    public void testCustomComparatorIsReturned() {
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<String, String> map = new ConcurrentNavigableMapNullSafe<>(reverse);
        assertSame("The original comparator must be returned", reverse, map.comparator());

        // With reverse order, the smallest key according to the comparator is the "largest" string.
        map.put("a", "A");
        map.put("b", "B");
        map.put("c", "C");
        assertEquals("c", map.firstKey()); // reverse order -> "c" is first
        assertEquals("a", map.lastKey());  // reverse order -> "a" is last
    }

    // -------------------------------------------------------------------------
    // 3.  Navigational methods (ascending view – null key is last)
    // -------------------------------------------------------------------------

    @Test
    public void testNavigationalMethodsWithNullKey_LastInAscendingOrder() {
        ConcurrentNavigableMapNullSafe<String, String> map = createSampleMap();

        // lower / floor / ceiling / higher with ordinary keys
        assertEquals("a", map.lowerKey("b"));
        assertEquals("b", map.higherKey("a"));
        assertEquals("b", map.floorKey("b"));
        assertEquals("b", map.ceilingKey("b"));

        // null key is considered greater than any non‑null key
        assertEquals("b", map.lowerKey(null));
        assertNull(map.higherKey(null)); // there is no key greater than null
        assertEquals(null, map.floorKey(null));
        assertEquals(null, map.ceilingKey(null));

        // first / last keys
        assertEquals("a", map.firstKey());
        assertEquals(null, map.lastKey());

        // entry based methods
        Map.Entry<String, String> lowerEntry = map.lowerEntry(null);
        assertNotNull(lowerEntry);
        assertEquals("b", lowerEntry.getKey());
        assertEquals("B", lowerEntry.getValue());

        // pollFirst / pollLast
        Map.Entry<String, String> polledFirst = map.pollFirstEntry();
        assertEquals("a", polledFirst.getKey());
        assertEquals("A", polledFirst.getValue());

        Map.Entry<String, String> polledLast = map.pollLastEntry();
        assertEquals(null, polledLast.getKey());
        assertEquals("NULL", polledLast.getValue());

        // After polling, map should contain only the remaining entry ("b")
        assertEquals(1, map.size());
        assertTrue(map.containsKey("b"));
        assertFalse(map.containsKey(null));
    }

    // -------------------------------------------------------------------------
    // 4.  Sub‑map / head‑map / tail‑map boundaries and illegal arguments
    // -------------------------------------------------------------------------

    @Test
    public void testSubMapInclusiveExclusiveBoundaries() {
        ConcurrentNavigableMapNullSafe<String, String> map = createSampleMap();

        // subMap from "a" (inclusive) to "b" (exclusive) → only "a"
        ConcurrentNavigableMap<String, String> sub = map.subMap("a", true, "b", false);
        assertEquals(1, sub.size());
        assertTrue(sub.containsKey("a"));
        assertFalse(sub.containsKey("b"));
        assertFalse(sub.containsKey(null));

        // subMap that includes the null key (using null as the upper bound)
        ConcurrentNavigableMap<String, String> subWithNull = map.subMap("b", true, null, true);
        assertEquals(2, subWithNull.size());
        assertTrue(subWithNull.containsKey("b"));
        assertTrue(subWithNull.containsKey(null));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSubMapFromKeyGreaterThanToKeyThrowsException() {
        ConcurrentNavigableMapNullSafe<String, String> map = createSampleMap();
        // "b" > "a" in natural order, so this should fail
        map.subMap("b", true, "a", true);
    }

    @Test
    public void testHeadMapAndTailMapInclusiveFlags() {
        ConcurrentNavigableMapNullSafe<String, String> map = createSampleMap();

        // headMap up to "b" exclusive → contains "a"
        ConcurrentNavigableMap<String, String> head = map.headMap("b", false);
        assertEquals(1, head.size());
        assertTrue(head.containsKey("a"));
        assertFalse(head.containsKey("b"));
        assertFalse(head.containsKey(null));

        // tailMap from "b" inclusive → contains "b" and null
        ConcurrentNavigableMap<String, String> tail = map.tailMap("b", true);
        assertEquals(2, tail.size());
        assertTrue(tail.containsKey("b"));
        assertTrue(tail.containsKey(null));
    }

    // -------------------------------------------------------------------------
    // 5.  Descending map view – null key becomes first
    // -------------------------------------------------------------------------

    @Test
    public void testDescendingMapOrdering() {
        ConcurrentNavigableMapNullSafe<String, String> map = createSampleMap();
        ConcurrentNavigableMap<String, String> descending = map.descendingMap();

        // In descending view, null key is first
        assertEquals(null, descending.firstKey());
        assertEquals("b", descending.lastKey());

        // Verify iterator order of descendingKeySet()
        NavigableSet<String> descKeySet = map.descendingKeySet();
        Iterator<String> it = descKeySet.iterator();
        assertEquals(null, it.next());
        assertEquals("b", it.next());
        assertEquals("a", it.next());
        assertFalse(it.hasNext());
    }

    // -------------------------------------------------------------------------
    // 6.  KeyNavigableSet navigation methods
    // -------------------------------------------------------------------------

    @Test
    public void testKeyNavigableSetNavigationMethods() {
        ConcurrentNavigableMapNullSafe<String, String> map = createSampleMap();
        NavigableSet<String> keySet = map.navigableKeySet();

        // lower / floor / ceiling / higher with normal keys
        assertEquals("a", keySet.lower("b"));
        assertEquals("b", keySet.higher("a"));
        assertEquals("b", keySet.floor("b"));
        assertEquals("b", keySet.ceiling("b"));

        // null key handling (null is last in the forward set)
        assertEquals("b", keySet.lower(null));
        assertNull(keySet.higher(null));
        assertEquals(null, keySet.floor(null));
        assertEquals(null, keySet.ceiling(null));

        // first / last
        assertEquals("a", keySet.first());
        assertEquals(null, keySet.last());
    }

    @Test
    public void testKeyNavigableSetPollOperations() {
        ConcurrentNavigableMapNullSafe<String, String> map = createSampleMap();
        NavigableSet<String> keySet = map.navigableKeySet();

        // pollFirst should remove "a"
        assertEquals("a", keySet.pollFirst());
        assertFalse(map.containsKey("a"));
        assertEquals(2, map.size());

        // pollLast should remove null key (which is last in forward order)
        assertEquals(null, keySet.pollLast());
        assertFalse(map.containsKey(null));
        assertEquals(1, map.size());

        // remaining key should be "b"
        assertTrue(map.containsKey("b"));
    }

    // -------------------------------------------------------------------------
    // 7.  Entry wrapper – unmasking and setValue behaviour
    // -------------------------------------------------------------------------

    @Test
    public void testEntryWrapperUnmaskingAndSetValue() {
        ConcurrentNavigableMapNullSafe<String, String> map = createSampleMap();

        // Get an entry for a non‑null key
        Map.Entry<String, String> entry = map.ceilingEntry("a");
        assertNotNull(entry);
        assertEquals("a", entry.getKey());
        assertEquals("A", entry.getValue());

        // Change the value via the entry
        String old = entry.setValue("AA");
        assertEquals("A", old);
        assertEquals("AA", map.get("a"));

        // Get an entry for the null key
        Map.Entry<String, String> nullEntry = map.ceilingEntry(null);
        assertNotNull(nullEntry);
        assertNull(nullEntry.getKey());
        assertEquals("NULL", nullEntry.getValue());

        // Update the null‑key value
        String oldNull = nullEntry.setValue("NULL2");
        assertEquals("NULL", oldNull);
        assertEquals("NULL2", map.get(null));
    }

    // -------------------------------------------------------------------------
    // 8.  containsKey / remove with null key via KeyNavigableSet
    // -------------------------------------------------------------------------

    @Test
    public void testContainsAndRemoveThroughKeySet() {
        ConcurrentNavigableMapNullSafe<String, String> map = createSampleMap();
        NavigableSet<String> keySet = map.navigableKeySet();

        assertTrue(keySet.contains(null));
        assertTrue(keySet.remove(null));
        assertFalse(keySet.contains(null));
        assertFalse(map.containsKey(null));
        assertEquals(2, map.size());
    }

    // -------------------------------------------------------------------------
    // 9.  Clear and size after various operations
    // -------------------------------------------------------------------------

    @Test
    public void testClearResetsMap() {
        ConcurrentNavigableMapNullSafe<String, String> map = createSampleMap();
        assertEquals(3, map.size());
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertFalse(map.containsKey("a"));
        assertFalse(map.containsKey(null));
    }
}
