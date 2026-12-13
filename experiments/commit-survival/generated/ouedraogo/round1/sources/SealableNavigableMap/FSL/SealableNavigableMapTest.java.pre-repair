package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

/**
 * Comprehensive JUnit‑4 tests for {@link SealableNavigableMap}.
 * The tests exercise every public method, both the immutable side
 * (read‑only operations) and the mutable side (operations that should be
 * blocked when the map is sealed).  A mutable {@link AtomicBoolean}
 * supplier is used so the sealed state can be toggled during a test.
 */
public class SealableNavigableMapTest {

    /** Helper that creates a supplier backed by an {@link AtomicBoolean}. */
    private static Supplier<Boolean> sealedSupplier(AtomicBoolean flag) {
        return flag::get;
    }

    /** Creates a pre‑populated map for reuse in many tests. */
    private static SealableNavigableMap<Integer, String> createMap(AtomicBoolean sealedFlag) {
        SortedMap<Integer, String> init = new TreeMap<>();
        init.put(1, "one");
        init.put(2, "two");
        init.put(3, "three");
        return new SealableNavigableMap<>(init, sealedSupplier(sealedFlag));
    }

    /* ----------------------------------------------------------------------
     * Immutable (read‑only) API tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testReadOnlyOperationsReflectUnderlyingData() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableMap<Integer, String> map = createMap(sealed);

        assertEquals(3, map.size());
        assertFalse(map.isEmpty());
        assertTrue(map.containsKey(2));
        assertFalse(map.containsKey(99));
        assertTrue(map.containsValue("three"));
        assertEquals("two", map.get(2));
        assertEquals(Integer.valueOf(1), map.firstKey());
        assertEquals(Integer.valueOf(3), map.lastKey());

        // lower / floor / ceiling / higher
        assertEquals(Integer.valueOf(1), map.lowerKey(2));
        assertEquals(Integer.valueOf(2), map.floorKey(2));
        assertEquals(Integer.valueOf(2), map.ceilingKey(2));
        assertEquals(Integer.valueOf(3), map.higherKey(2));

        // entry navigation
        assertEquals(2, map.lowerEntry(3).getKey().intValue());
        assertEquals(2, map.floorEntry(2).getKey().intValue());
        assertEquals(2, map.ceilingEntry(2).getKey().intValue());
        assertEquals(3, map.higherEntry(2).getKey().intValue());

        // first / last entry
        assertEquals(Integer.valueOf(1), map.firstEntry().getKey());
        assertEquals(Integer.valueOf(3), map.lastEntry().getKey());

        // toString / equals / hashCode
        String expected = "{1=one, 2=two, 3=three}";
        assertEquals(expected, map.toString());
        assertEquals(expected.hashCode(), map.hashCode());
        assertTrue(map.equals(new TreeMap<>(initMap())));
    }

    @Test
    public void testViewsRespectSealedState() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableMap<Integer, String> map = createMap(sealed);

        // keySet view
        Set<Integer> ks = map.keySet();
        assertTrue(ks.remove(1));
        assertFalse(map.containsKey(1)); // removal reflected

        // entrySet view
        Set<Map.Entry<Integer, String>> es = map.entrySet();
        Iterator<Map.Entry<Integer, String>> it = es.iterator();
        Map.Entry<Integer, String> entry = it.next();
        it.remove(); // remove via iterator
        assertFalse(map.containsKey(entry.getKey()));

        // values view (list)
        Collection<String> vals = map.values();
        assertTrue(vals.remove("two"));
        assertFalse(map.containsValue("two"));
    }

    @Test
    public void testSubMapAndHeadMapAndTailMapBehaveLikeParent() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableMap<Integer, String> map = createMap(sealed);

        // subMap 2 (inclusive) .. 3 (exclusive) => only key 2
        NavigableMap<Integer, String> sub = map.subMap(2, true, 3, false);
        assertEquals(1, sub.size());
        assertTrue(sub.containsKey(2));
        assertFalse(sub.containsKey(3));

        // headMap up to 2 (exclusive) => only key 1
        NavigableMap<Integer, String> head = map.headMap(2, false);
        assertEquals(1, head.size());
        assertTrue(head.containsKey(1));

        // tailMap from 2 (inclusive) => keys 2 and 3
        NavigableMap<Integer, String> tail = map.tailMap(2, true);
        assertEquals(2, tail.size());
        assertTrue(tail.containsKey(2));
        assertTrue(tail.containsKey(3));

        // descending map reverses order
        NavigableMap<Integer, String> desc = map.descendingMap();
        Iterator<Integer> it = desc.keySet().iterator();
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(1), it.next());
    }

    @Test
    public void testNavigableKeySetAndDescendingKeySetAreSealable() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableMap<Integer, String> map = createMap(sealed);

        NavigableSet<Integer> navSet = map.navigableKeySet();
        assertTrue(navSet.remove(1));
        assertFalse(map.containsKey(1));

        NavigableSet<Integer> descSet = map.descendingKeySet();
        assertEquals(Integer.valueOf(3), descSet.first());
        // remove via descending set should affect parent
        assertTrue(descSet.remove(3));
        assertFalse(map.containsKey(3));
    }

    /* ----------------------------------------------------------------------
     * Mutable API tests – unsealed (should succeed)
     * ---------------------------------------------------------------------- */

    @Test
    public void testMutableOperationsWhenUnsealed() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableMap<Integer, String> map = createMap(sealed);

        // put
        map.put(4, "four");
        assertEquals("four", map.get(4));
        assertEquals(4, map.size());

        // remove
        map.remove(2);
        assertFalse(map.containsKey(2));
        assertEquals(3, map.size());

        // pollFirstEntry / pollLastEntry
        Map.Entry<Integer, String> first = map.pollFirstEntry();
        assertEquals(Integer.valueOf(1), first.getKey());
        assertFalse(map.containsKey(1));

        Map.Entry<Integer, String> last = map.pollLastEntry();
        assertEquals(Integer.valueOf(4), last.getKey());
        assertFalse(map.containsKey(4));

        // clear
        map.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testPutAllWorksWhenUnsealed() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableMap<Integer, String> map = createMap(sealed);

        Map<Integer, String> extra = new HashMap<>();
        extra.put(5, "five");
        extra.put(6, "six");
        map.putAll(extra);

        assertEquals("five", map.get(5));
        assertEquals("six", map.get(6));
        assertEquals(5, map.size());
    }

    /* ----------------------------------------------------------------------
     * Mutable API tests – sealed (should throw)
     * ---------------------------------------------------------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testPutThrowsWhenSealed() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableNavigableMap<Integer, String> map = createMap(sealed);
        map.put(10, "ten");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveThrowsWhenSealed() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableNavigableMap<Integer, String> map = createMap(sealed);
        map.remove(1);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearThrowsWhenSealed() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableNavigableMap<Integer, String> map = createMap(sealed);
        map.clear();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPollFirstEntryThrowsWhenSealed() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableNavigableMap<Integer, String> map = createMap(sealed);
        map.pollFirstEntry();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPollLastEntryThrowsWhenSealed() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableNavigableMap<Integer, String> map = createMap(sealed);
        map.pollLastEntry();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPutAllThrowsWhenSealed() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableNavigableMap<Integer, String> map = createMap(sealed);
        map.putAll(Collections.singletonMap(7, "seven"));
    }

    @Test
    public void testSealedViewsBlockMutations() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableNavigableMap<Integer, String> map = createMap(sealed);

        // keySet mutation must fail
        Set<Integer> ks = map.keySet();
        try {
            ks.remove(1);
            fail("Expected UnsupportedOperationException from sealed keySet");
        } catch (UnsupportedOperationException ignored) {}

        // entrySet mutation must fail
        Set<Map.Entry<Integer, String>> es = map.entrySet();
        try {
            Iterator<Map.Entry<Integer, String>> it = es.iterator();
            it.next();
            it.remove();
            fail("Expected UnsupportedOperationException from sealed entrySet iterator");
        } catch (UnsupportedOperationException ignored) {}

        // values mutation must fail
        Collection<String> vals = map.values();
        try {
            vals.remove("one");
            fail("Expected UnsupportedOperationException from sealed values collection");
        } catch (UnsupportedOperationException ignored) {}
    }

    /* ----------------------------------------------------------------------
     * Dynamic sealed state change tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testChangingSealStateAffectsSubsequentMutations() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableMap<Integer, String> map = createMap(sealed);

        // Initially mutable – add a value
        map.put(10, "ten");
        assertEquals("ten", map.get(10));

        // Seal the map
        sealed.set(true);
        try {
            map.put(11, "eleven");
            fail("Should have thrown when sealed");
        } catch (UnsupportedOperationException expected) {}

        // Unseal again
        sealed.set(false);
        map.put(11, "eleven");
        assertEquals("eleven", map.get(11));
    }

    @Test
    public void testSubMapReflectsSealChangesFromParent() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableNavigableMap<Integer, String> map = createMap(sealed);
        NavigableMap<Integer, String> sub = map.subMap(1, true, 3, true);

        // mutable now
        sub.put(2, "TWO");
        assertEquals("TWO", map.get(2));

        // seal parent
        sealed.set(true);
        try {
            sub.put(1, "ONE");
            fail("Expected exception after parent sealed");
        } catch (UnsupportedOperationException ignored) {}

        // unseal parent again
        sealed.set(false);
        sub.put(1, "ONE");
        assertEquals("ONE", map.get(1));
    }

    /* ----------------------------------------------------------------------
     * Helper utilities
     * ---------------------------------------------------------------------- */

    private static SortedMap<Integer, String> initMap() {
        SortedMap<Integer, String> m = new TreeMap<>();
        m.put(1, "one");
        m.put(2, "two");
        m.put(3, "three");
        return m;
    }
}
