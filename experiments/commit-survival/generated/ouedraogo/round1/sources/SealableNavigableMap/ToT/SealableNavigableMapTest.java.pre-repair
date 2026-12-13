package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Comprehensive JUnit‑4 test suite for {@link SealableNavigableMap}.
 *
 * The tests cover:
 * <ul>
 *   <li>Mutable operations when the map is *unsealed* (the supplier returns {@code false})</li>
 *   <li>Immutable behaviour when the map is *sealed* (the supplier returns {@code true})</li>
 *   <li>Read‑only APIs – they must delegate directly to the wrapped map</li>
 *   <li>All view‑producing methods (keySet, values, entrySet, descendingMap, …) – the returned
 *       collections/maps must honour the same sealed state.</li>
 *   <li>Edge cases such as empty maps and range‑view boundaries.</li>
 * </ul>
 *
 * No mocking frameworks or external libraries are used – only the classes that appear in the
 * supplied source file (or their standard‑library equivalents) are instantiated.
 */
public class SealableNavigableMapTest {

    /** Helper to create a mutable/immutable {@link SealableNavigableMap}. */
    private SealableNavigableMap<Integer, String> createMap(boolean sealed) {
        AtomicBoolean flag = new AtomicBoolean(sealed);
        // Use a TreeMap as the source SortedMap – it will be copied into the internal ConcurrentNavigableMapNullSafe.
        SortedMap<Integer, String> source = new TreeMap<>();
        source.put(1, "one");
        source.put(2, "two");
        source.put(3, "three");
        return new SealableNavigableMap<>(source, flag::get);
    }

    /** Helper that returns a mutable map and also exposes the underlying flag for toggling. */
    private static class MutableMapHolder {
        final AtomicBoolean sealedFlag = new AtomicBoolean(false);
        final SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(new TreeMap<>(),
                sealedFlag::get);
    }

    /* --------------------------------------------------------------
     *  Immutable APIs – they must simply delegate to the wrapped map.
     * -------------------------------------------------------------- */
    @Test
    public void testReadOnlyOperationsDelegateCorrectly() {
        SealableNavigableMap<Integer, String> map = createMap(false);
        assertEquals(3, map.size());
        assertFalse(map.isEmpty());
        assertTrue(map.containsKey(2));
        assertTrue(map.containsValue("three"));
        assertEquals("two", map.get(2));
        assertEquals(Integer.valueOf(1), map.firstKey());
        assertEquals(Integer.valueOf(3), map.lastKey());
        assertEquals(Integer.valueOf(1), map.lowerKey(2));
        assertEquals(Integer.valueOf(2), map.floorKey(2));
        assertEquals(Integer.valueOf(2), map.ceilingKey(2));
        assertEquals(Integer.valueOf(3), map.higherKey(2));
        assertEquals(Integer.valueOf(1), map.lowerKey(1)); // null expected
        assertNull(map.lowerKey(1));
    }

    @Test
    public void testEqualsHashCodeAndToString() {
        SealableNavigableMap<Integer, String> map1 = createMap(false);
        SealableNavigableMap<Integer, String> map2 = createMap(false);
        assertEquals(map1, map2);
        assertEquals(map1.hashCode(), map2.hashCode());
        assertThat(map1.toString(), containsString("one"));
        assertThat(map1.toString(), containsString("two"));
    }

    /* --------------------------------------------------------------
     *  Mutable operations – unsealed state (should succeed)
     * -------------------------------------------------------------- */
    @Test
    public void testPutRemoveClearWhenMutable() {
        MutableMapHolder holder = new MutableMapHolder();
        SealableNavigableMap<Integer, String> map = holder.map;

        // put
        assertNull(map.put(10, "ten"));
        assertEquals("ten", map.get(10));

        // replace existing
        assertEquals("ten", map.put(10, "TEN"));
        assertEquals("TEN", map.get(10));

        // remove
        assertEquals("TEN", map.remove(10));
        assertNull(map.get(10));

        // putAll & clear
        Map<Integer, String> extra = new HashMap<>();
        extra.put(20, "twenty");
        extra.put(30, "thirty");
        map.putAll(extra);
        assertEquals(2, map.size());
        map.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testPollFirstAndLastEntryWhenMutable() {
        MutableMapHolder holder = new MutableMapHolder();
        SealableNavigableMap<Integer, String> map = holder.map;
        map.put(5, "five");
        map.put(6, "six");

        Map.Entry<Integer, String> first = map.pollFirstEntry();
        assertEquals(Integer.valueOf(1), first.getKey()); // from initial data
        assertEquals("one", first.getValue());

        Map.Entry<Integer, String> last = map.pollLastEntry();
        assertEquals(Integer.valueOf(6), last.getKey());
        assertEquals("six", last.getValue());

        // remaining keys are 2,3,5
        assertThat(map.keySet(), contains(2, 3, 5));
    }

    /* --------------------------------------------------------------
     *  Mutable operations – sealed state (must throw)
     * -------------------------------------------------------------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testPutWhenSealedThrows() {
        SealableNavigableMap<Integer, String> map = createMap(true);
        map.put(99, "ninety‑nine");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveWhenSealedThrows() {
        SealableNavigableMap<Integer, String> map = createMap(true);
        map.remove(1);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPutAllWhenSealedThrows() {
        SealableNavigableMap<Integer, String> map = createMap(true);
        Map<Integer, String> other = Collections.singletonMap(4, "four");
        map.putAll(other);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearWhenSealedThrows() {
        SealableNavigableMap<Integer, String> map = createMap(true);
        map.clear();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPollFirstEntryWhenSealedThrows() {
        SealableNavigableMap<Integer, String> map = createMap(true);
        map.pollFirstEntry();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPollLastEntryWhenSealedThrows() {
        SealableNavigableMap<Integer, String> map = createMap(true);
        map.pollLastEntry();
    }

    /* --------------------------------------------------------------
     *  View collections – they must follow the same sealed state.
     * -------------------------------------------------------------- */
    @Test
    public void testKeySetMutableBehaviour() {
        MutableMapHolder holder = new MutableMapHolder();
        SealableNavigableMap<Integer, String> map = holder.map;
        map.put(10, "ten");
        Set<Integer> ks = map.keySet(); // returns SealableSet

        assertTrue(ks.remove(2)); // remove existing key
        assertFalse(map.containsKey(2));
        assertTrue(ks.add(99)); // add new key via Set (delegates to map.put)
        assertEquals("ten", map.get(10));
        assertEquals("??", map.get(99)); // value is null because Set.add uses map.put(key, null)
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testKeySetImmutableBehaviour() {
        SealableNavigableMap<Integer, String> map = createMap(true);
        Set<Integer> ks = map.keySet();
        ks.remove(1); // must throw
    }

    @Test
    public void testValuesMutableBehaviour() {
        MutableMapHolder holder = new MutableMapHolder();
        SealableNavigableMap<Integer, String> map = holder.map;
        Collection<String> vals = map.values(); // returns SealableList
        assertTrue(vals.remove("two"));
        assertFalse(map.containsValue("two"));
        // Adding via values collection adds a null value because the list implementation adds null.
        assertTrue(vals.add("new"));
        assertTrue(map.containsValue(null));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testValuesImmutableBehaviour() {
        SealableNavigableMap<Integer, String> map = createMap(true);
        Collection<String> vals = map.values();
        vals.remove("one");
    }

    @Test
    public void testEntrySetMutableBehaviour() {
        MutableMapHolder holder = new MutableMapHolder();
        SealableNavigableMap<Integer, String> map = holder.map;
        Set<Map.Entry<Integer, String>> entries = map.entrySet();

        // Remove an entry via iterator
        Iterator<Map.Entry<Integer, String>> it = entries.iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, String> e = it.next();
            if (e.getKey().equals(2)) {
                it.remove();
                break;
            }
        }
        assertFalse(map.containsKey(2));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testEntrySetImmutableBehaviour() {
        SealableNavigableMap<Integer, String> map = createMap(true);
        Set<Map.Entry<Integer, String>> entries = map.entrySet();
        entries.iterator().next().setValue("changed");
    }

    @Test
    public void testDescendingMapRespectsSeal() {
        // mutable descending map
        MutableMapHolder holder = new MutableMapHolder();
        SealableNavigableMap<Integer, String> map = holder.map;
        NavigableMap<Integer, String> desc = map.descendingMap();
        assertEquals(Integer.valueOf(3), desc.firstKey());
        desc.put(0, "zero");
        assertEquals("zero", map.get(0));

        // sealed descending map
        SealableNavigableMap<Integer, String> sealed = createMap(true);
        NavigableMap<Integer, String> descSealed = sealed.descendingMap();
        assertEquals(Integer.valueOf(3), descSealed.firstKey());
        try {
            descSealed.put(0, "zero");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testNavigableKeySetAndDescendingKeySet() {
        MutableMapHolder holder = new MutableMapHolder();
        SealableNavigableMap<Integer, String> map = holder.map;
        NavigableSet<Integer> nks = map.navigableKeySet();
        assertTrue(nks.contains(2));
        nks.remove(2);
        assertFalse(map.containsKey(2));

        NavigableSet<Integer> dks = map.descendingKeySet();
        assertTrue(dks.contains(3));
        dks.remove(3);
        assertFalse(map.containsKey(3));
    }

    /* --------------------------------------------------------------
     *  Sub‑map, head‑map and tail‑map – range views must keep the sealed state.
     * -------------------------------------------------------------- */
    @Test
    public void testSubMapMutableBehaviour() {
        MutableMapHolder holder = new MutableMapHolder();
        SealableNavigableMap<Integer, String> map = holder.map;
        NavigableMap<Integer, String> sub = map.subMap(2, true, 3, true);
        assertEquals(2, sub.size());
        sub.put(2, "TWO");
        assertEquals("TWO", map.get(2));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testSubMapImmutableBehaviour() {
        SealableNavigableMap<Integer, String> map = createMap(true);
        NavigableMap<Integer, String> sub = map.subMap(1, true, 2, true);
        sub.put(1, "ONE");
    }

    @Test
    public void testHeadMapAndTailMapMutableBehaviour() {
        MutableMapHolder holder = new MutableMapHolder();
        SealableNavigableMap<Integer, String> map = holder.map;

        NavigableMap<Integer, String> head = map.headMap(2, false);
        assertTrue(head.isEmpty());

        NavigableMap<Integer, String> tail = map.tailMap(2, true);
        assertEquals(2, tail.size());
        tail.put(4, "four");
        assertEquals("four", map.get(4));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testHeadMapImmutableBehaviour() {
        SealableNavigableMap<Integer, String> map = createMap(true);
        NavigableMap<Integer, String> head = map.headMap(2, false);
        head.put(1, "ONE");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testTailMapImmutableBehaviour() {
        SealableNavigableMap<Integer, String> map = createMap(true);
        NavigableMap<Integer, String> tail = map.tailMap(2, true);
        tail.put(5, "FIVE");
    }

    /* --------------------------------------------------------------
     *  Dynamic toggling of the sealed flag – verify that the same instance
     *  reacts to state changes without needing to be recreated.
     * -------------------------------------------------------------- */
    @Test
    public void testToggleSealAtRuntime() {
        MutableMapHolder holder = new MutableMapHolder();
        SealableNavigableMap<Integer, String> map = holder.map;

        // initially mutable
        map.put(100, "hundred");
        assertEquals("hundred", map.get(100));

        // seal it
        holder.sealedFlag.set(true);
        try {
            map.put(101, "hundred‑one");
            fail("Expected UnsupportedOperationException after sealing");
        } catch (UnsupportedOperationException ignored) {
        }

        // unseal again
        holder.sealedFlag.set(false);
        map.put(101, "hundred‑one");
        assertEquals("hundred‑one", map.get(101));
    }
}
