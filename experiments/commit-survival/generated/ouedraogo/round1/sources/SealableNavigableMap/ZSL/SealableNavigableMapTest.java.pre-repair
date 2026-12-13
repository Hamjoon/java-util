package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

/**
 * Comprehensive JUnit‑4 tests for {@link SealableNavigableMap}.
 * The tests cover:
 * <ul>
 *   <li>All immutable (read‑only) APIs – they should delegate to the underlying map.</li>
 *   <li>All mutable APIs – they should work when the map is unsealed and throw
 *       {@link UnsupportedOperationException} when sealed.</li>
 *   <li>Views returned by {@code keySet()}, {@code entrySet()}, {@code values()},
 *       {@code descendingMap()}, {@code subMap()}, {@code headMap()}, {@code tailMap()},
 *       {@code navigableKeySet()}, {@code descendingKeySet()} – they must honor the
 *       current sealed state.</li>
 *   <li>Standard {@code equals}, {@code hashCode} and {@code toString} contracts.</li>
 * </ul>
 */
public class SealableNavigableMapTest {

    /** Helper to create a mutable/immutable supplier that can be toggled at runtime. */
    private static Supplier<Boolean> supplierFromFlag(final AtomicBoolean flag) {
        return flag::get;
    }

    /** Populate a map with a deterministic set of entries. */
    private static void populateMap(NavigableMap<Integer, String> map) {
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        map.put(4, "four");
        map.put(5, "five");
    }

    @Test
    public void testImmutableOperationsReflectUnderlyingMap() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        Supplier<Boolean> supplier = supplierFromFlag(sealed);
        NavigableMap<Integer, String> backing = new TreeMap<>();
        populateMap(backing);

        SealableNavigableMap<Integer, String> sealable = new SealableNavigableMap<>(backing, supplier);

        // Size / empty
        assertEquals(5, sealable.size());
        assertFalse(sealable.isEmpty());

        // Contains / get
        assertTrue(sealable.containsKey(3));
        assertTrue(sealable.containsValue("four"));
        assertEquals("three", sealable.get(3));
        assertNull(sealable.get(99));

        // First / last
        assertEquals(Integer.valueOf(1), sealable.firstKey());
        assertEquals(Integer.valueOf(5), sealable.lastKey());

        // Navigation methods
        assertEquals(Integer.valueOf(2), sealable.higherKey(1));
        assertEquals(Integer.valueOf(1), sealable.lowerKey(2));
        assertEquals(Integer.valueOf(3), sealable.ceilingKey(3));
        assertEquals(Integer.valueOf(3), sealable.floorKey(3));

        // Entry navigation
        assertEquals("two", sealable.higherEntry(1).getValue());
        assertEquals("four", sealable.lowerEntry(5).getValue());

        // Comparator (TreeMap uses natural ordering, so comparator is null)
        assertNull(sealable.comparator());

        // toString, equals, hashCode delegations
        assertEquals(backing.toString(), sealable.toString());
        assertEquals(backing.hashCode(), sealable.hashCode());
        assertTrue(sealable.equals(backing));
        assertTrue(sealable.equals(new SealableNavigableMap<>(backing, supplier)));
    }

    @Test
    public void testMutableOperationsWhenUnsealed() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        Supplier<Boolean> supplier = supplierFromFlag(sealed);
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(new TreeMap<>(), supplier);

        // put
        map.put(10, "ten");
        map.put(20, "twenty");
        assertEquals(2, map.size());
        assertEquals("ten", map.get(10));

        // putAll
        Map<Integer, String> extra = new HashMap<>();
        extra.put(30, "thirty");
        extra.put(40, "forty");
        map.putAll(extra);
        assertEquals(4, map.size());
        assertEquals("thirty", map.get(30));

        // remove
        String removed = map.remove(20);
        assertEquals("twenty", removed);
        assertFalse(map.containsKey(20));

        // pollFirstEntry / pollLastEntry
        Map.Entry<Integer, String> first = map.pollFirstEntry();
        assertEquals(Integer.valueOf(10), first.getKey());
        assertEquals("ten", first.getValue());

        Map.Entry<Integer, String> last = map.pollLastEntry();
        assertEquals(Integer.valueOf(40), last.getKey());
        assertEquals("forty", last.getValue());

        // clear
        map.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testMutableOperationsWhenSealedThrowException() {
        AtomicBoolean sealed = new AtomicBoolean(true); // start sealed
        Supplier<Boolean> supplier = supplierFromFlag(sealed);
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(new TreeMap<>(), supplier);

        // pre‑populate via reflection (or via constructor that copies a SortedMap)
        // Using the constructor that copies a SortedMap to avoid calling put while sealed.
        SortedMap<Integer, String> init = new TreeMap<>();
        init.put(1, "one");
        init.put(2, "two");
        map = new SealableNavigableMap<>(init, supplier);

        // All mutable methods must throw
        try {
            map.put(3, "three");
            fail("Expected UnsupportedOperationException on put when sealed");
        } catch (UnsupportedOperationException expected) {}

        try {
            map.remove(1);
            fail("Expected UnsupportedOperationException on remove when sealed");
        } catch (UnsupportedOperationException expected) {}

        try {
            map.putAll(Collections.singletonMap(4, "four"));
            fail("Expected UnsupportedOperationException on putAll when sealed");
        } catch (UnsupportedOperationException expected) {}

        try {
            map.clear();
            fail("Expected UnsupportedOperationException on clear when sealed");
        } catch (UnsupportedOperationException expected) {}

        try {
            map.pollFirstEntry();
            fail("Expected UnsupportedOperationException on pollFirstEntry when sealed");
        } catch (UnsupportedOperationException expected) {}

        try {
            map.pollLastEntry();
            fail("Expected UnsupportedOperationException on pollLastEntry when sealed");
        } catch (UnsupportedOperationException expected) {}
    }

    @Test
    public void testKeySetAndEntrySetRespectSealState() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        Supplier<Boolean> supplier = supplierFromFlag(sealed);
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(new TreeMap<>(), supplier);
        map.put(1, "one");
        map.put(2, "two");

        // keySet is mutable when unsealed
        Set<Integer> keys = map.keySet();
        assertTrue(keys.add(3));
        assertTrue(map.containsKey(3));

        // entrySet mutable when unsealed
        Set<Map.Entry<Integer, String>> entries = map.entrySet();
        Map.Entry<Integer, String> newEntry = new AbstractMap.SimpleEntry<>(4, "four");
        assertTrue(entries.add(newEntry));
        assertEquals("four", map.get(4));

        // Seal the map and verify that modifications through the views now fail
        sealed.set(true);

        try {
            keys.add(5);
            fail("Expected UnsupportedOperationException on keySet.add when sealed");
        } catch (UnsupportedOperationException expected) {}

        try {
            entries.remove(newEntry);
            fail("Expected UnsupportedOperationException on entrySet.remove when sealed");
        } catch (UnsupportedOperationException expected) {}
    }

    @Test
    public void testNavigableViewsRespectSealState() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        Supplier<Boolean> supplier = supplierFromFlag(sealed);
        NavigableMap<Integer, String> backing = new TreeMap<>();
        populateMap(backing);
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(backing, supplier);

        // descendingMap
        NavigableMap<Integer, String> desc = map.descendingMap();
        assertEquals(Integer.valueOf(5), desc.firstKey());
        assertEquals(Integer.valueOf(1), desc.lastKey());

        // subMap (inclusive)
        NavigableMap<Integer, String> sub = map.subMap(2, true, 4, true);
        assertEquals(3, sub.size());
        assertTrue(sub.containsKey(2));
        assertTrue(sub.containsKey(4));
        assertFalse(sub.containsKey(1));

        // headMap (exclusive)
        NavigableMap<Integer, String> head = map.headMap(3, false);
        assertEquals(2, head.size());
        assertTrue(head.containsKey(1));
        assertTrue(head.containsKey(2));
        assertFalse(head.containsKey(3));

        // tailMap (inclusive)
        NavigableMap<Integer, String> tail = map.tailMap(3, true);
        assertEquals(3, tail.size());
        assertTrue(tail.containsKey(3));
        assertTrue(tail.containsKey(5));

        // Seal the map and ensure that mutable operations on the views throw
        sealed.set(true);

        try {
            desc.put(6, "six");
            fail("Expected UnsupportedOperationException on descendingMap.put when sealed");
        } catch (UnsupportedOperationException expected) {}

        try {
            sub.clear();
            fail("Expected UnsupportedOperationException on subMap.clear when sealed");
        } catch (UnsupportedOperationException expected) {}

        try {
            head.remove(1);
            fail("Expected UnsupportedOperationException on headMap.remove when sealed");
        } catch (UnsupportedOperationException expected) {}

        try {
            tail.pollFirstEntry();
            fail("Expected UnsupportedOperationException on tailMap.pollFirstEntry when sealed");
        } catch (UnsupportedOperationException expected) {}
    }

    @Test
    public void testNavigableKeySetAndDescendingKeySet() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        Supplier<Boolean> supplier = supplierFromFlag(sealed);
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(new TreeMap<>(), supplier);
        map.put(10, "ten");
        map.put(20, "twenty");
        map.put(30, "thirty");

        NavigableSet<Integer> navKeys = map.navigableKeySet();
        assertEquals(Integer.valueOf(10), navKeys.first());
        assertEquals(Integer.valueOf(30), navKeys.last());

        NavigableSet<Integer> descKeys = map.descendingKeySet();
        assertEquals(Integer.valueOf(30), descKeys.first());
        assertEquals(Integer.valueOf(10), descKeys.last());

        // Mutate via navigableKeySet while unsealed
        assertTrue(navKeys.remove(20));
        assertFalse(map.containsKey(20));

        // Seal and verify mutation attempts fail
        sealed.set(true);
        try {
            navKeys.add(40);
            fail("Expected UnsupportedOperationException on navigableKeySet.add when sealed");
        } catch (UnsupportedOperationException expected) {}

        try {
            descKeys.pollFirst(); // removes highest key in descending order
            fail("Expected UnsupportedOperationException on descendingKeySet.pollFirst when sealed");
        } catch (UnsupportedOperationException expected) {}
    }

    @Test
    public void testValuesCollectionIsSealedAware() {
        AtomicBoolean sealed = new AtomicBoolean(false);
        Supplier<Boolean> supplier = supplierFromFlag(sealed);
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(new TreeMap<>(), supplier);
        map.put(1, "one");
        map.put(2, "two");

        Collection<String> values = map.values();
        assertTrue(values.contains("one"));
        assertTrue(values.remove("one"));
        assertFalse(map.containsKey(1));

        // Re‑add a value via the collection (the underlying collection is a SealableList)
        assertTrue(values.add("three"));
        assertEquals("three", map.get(3)); // The list adds at the end, which maps to a new key (implementation detail)
        // Since we cannot guarantee the key, just assert the map now contains the new value
        assertTrue(map.containsValue("three"));

        // Seal and ensure mutation attempts throw
        sealed.set(true);
        try {
            values.add("four");
            fail("Expected UnsupportedOperationException on values.add when sealed");
        } catch (UnsupportedOperationException expected) {}

        try {
            values.remove("two");
            fail("Expected UnsupportedOperationException on values.remove when sealed");
        } catch (UnsupportedOperationException expected) {}
    }
}
