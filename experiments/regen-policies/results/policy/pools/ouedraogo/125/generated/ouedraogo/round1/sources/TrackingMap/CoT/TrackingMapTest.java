package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class TrackingMapTest {

    /*** 1. Public methods extracted ***/
    // Constructor: TrackingMap(Map<K,V> map)
    // V get(Object key)
    // V put(K key, V value)
    // boolean containsKey(Object key)
    // void putAll(Map<? extends K, ? extends V> m)
    // V remove(Object key)
    // int size()
    // boolean isEmpty()
    // boolean equals(Object other)
    // int hashCode()
    // String toString()
    // void clear()
    // boolean containsValue(Object value)
    // Collection<V> values()
    // Set<K> keySet()
    // Set<Entry<K,V>> entrySet()
    // void expungeUnused()
    // void informAdditionalUsage(Collection<K> additional)
    // void informAdditionalUsage(TrackingMap<K,V> additional)
    // Set<K> keysUsed()
    // Map<K,V> getWrappedMap()

    /*** 2. Basic functionality tests ***/

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorNullMapThrows() {
        new TrackingMap<>(null);
    }

    @Test
    public void testPutGetContainsKeyAndSize() {
        Map<String, Integer> base = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        assertTrue(tm.isEmpty());
        assertEquals(0, tm.size());

        // put entries
        assertNull(tm.put("a", 1));
        assertNull(tm.put("b", 2));
        assertEquals(Integer.valueOf(1), tm.get("a"));
        assertEquals(Integer.valueOf(2), tm.get("b"));
        assertTrue(tm.containsKey("a"));
        assertTrue(tm.containsKey("b"));
        assertEquals(2, tm.size());
        assertFalse(tm.isEmpty());
    }

    @Test
    public void testGetMarksKeyAsRead() {
        Map<String, String> base = new HashMap<>();
        base.put("x", "value");
        TrackingMap<String, String> tm = new TrackingMap<>(base);

        assertFalse(tm.keysUsed().contains("x"));
        tm.get("x");
        assertTrue(tm.keysUsed().contains("x"));
    }

    @Test
    public void testContainsKeyMarksKeyAsRead() {
        Map<String, String> base = new HashMap<>();
        base.put("y", "val");
        TrackingMap<String, String> tm = new TrackingMap<>(base);

        assertFalse(tm.keysUsed().contains("y"));
        tm.containsKey("y");
        assertTrue(tm.keysUsed().contains("y"));
    }

    @Test
    public void testRemoveUpdatesReadKeys() {
        Map<String, Integer> base = new HashMap<>();
        base.put("k1", 10);
        base.put("k2", 20);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        tm.get("k1"); // mark as read
        assertTrue(tm.keysUsed().contains("k1"));
        assertTrue(tm.keysUsed().contains("k2") == false);

        tm.remove("k1"); // should also remove from readKeys
        assertFalse(tm.keysUsed().contains("k1"));
        assertFalse(tm.containsKey("k1"));
        assertEquals(1, tm.size());
    }

    @Test
    public void testPutNullKeyAndValue() {
        Map<String, String> base = new HashMap<>();
        TrackingMap<String, String> tm = new TrackingMap<>(base);

        // HashMap permits null keys and values
        tm.put(null, "nullKey");
        tm.put("nullValue", null);

        assertEquals("nullKey", tm.get(null));
        assertNull(tm.get("nullValue"));
        assertTrue(tm.containsKey(null));
        assertTrue(tm.containsKey("nullValue"));
    }

    @Test
    public void testExpungeUnusedRemovesUnaccessed() {
        Map<String, Integer> base = new HashMap<>();
        base.put("a", 1);
        base.put("b", 2);
        base.put("c", 3);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        // Access only "a" and "b"
        tm.get("a");
        tm.containsKey("b");

        tm.expungeUnused();

        // "c" should be gone
        assertFalse(tm.containsKey("c"));
        assertEquals(2, tm.size());
        assertTrue(tm.containsKey("a"));
        assertTrue(tm.containsKey("b"));
    }

    @Test
    public void testExpungeUnusedKeepsAllWhenAllAccessed() {
        Map<String, String> base = new HashMap<>();
        base.put("one", "1");
        base.put("two", "2");
        TrackingMap<String, String> tm = new TrackingMap<>(base);

        tm.get("one");
        tm.containsKey("two");

        tm.expungeUnused();

        assertEquals(2, tm.size());
        assertTrue(tm.containsKey("one"));
        assertTrue(tm.containsKey("two"));
    }

    @Test
    public void testInformAdditionalUsageCollection() {
        Map<String, Integer> base = new HashMap<>();
        base.put("x", 100);
        base.put("y", 200);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        // No keys accessed yet
        assertTrue(tm.keysUsed().isEmpty());

        // Inform that "y" was used elsewhere
        List<String> external = Arrays.asList("y", "z"); // "z" not present in map
        tm.informAdditionalUsage(external);

        // After expunge, only "y" should remain
        tm.expungeUnused();
        assertEquals(1, tm.size());
        assertTrue(tm.containsKey("y"));
        assertFalse(tm.containsKey("x"));
        // "z" does not affect the map because it wasn't a key
        assertFalse(tm.containsKey("z"));
    }

    @Test
    public void testInformAdditionalUsageTrackingMap() {
        Map<String, Integer> base1 = new HashMap<>();
        base1.put("a", 1);
        base1.put("b", 2);
        TrackingMap<String, Integer> tm1 = new TrackingMap<>(base1);
        tm1.get("a"); // mark "a"

        Map<String, Integer> base2 = new HashMap<>();
        base2.put("c", 3);
        base2.put("d", 4);
        TrackingMap<String, Integer> tm2 = new TrackingMap<>(base2);
        tm2.get("c"); // mark "c"

        tm1.informAdditionalUsage(tm2); // merge read keys

        // tm1 should now consider "c" as read even though it is not in its map
        tm1.expungeUnused(); // only keys that are both in map and readKeys survive
        assertEquals(1, tm1.size());
        assertTrue(tm1.containsKey("a"));
        assertFalse(tm1.containsKey("b"));
        // "c" is not a key in tm1, so map stays unchanged
    }

    @Test
    public void testKeysUsedReturnsLiveSet() {
        Map<String, String> base = new HashMap<>();
        base.put("k", "v");
        TrackingMap<String, String> tm = new TrackingMap<>(base);

        Set<String> used = tm.keysUsed();
        assertTrue(used.isEmpty());

        tm.get("k");
        assertTrue(used.contains("k")); // live view

        used.remove("k");
        assertFalse(tm.keysUsed().contains("k")); // removal reflected back
    }

    @Test
    public void testClearEmptiesMapAndReadKeys() {
        Map<String, Integer> base = new HashMap<>();
        base.put("p", 5);
        base.put("q", 6);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        tm.get("p");
        assertFalse(tm.isEmpty());
        assertEquals(2, tm.size());
        assertFalse(tm.keysUsed().isEmpty());

        tm.clear();

        assertTrue(tm.isEmpty());
        assertEquals(0, tm.size());
        assertTrue(tm.keysUsed().isEmpty());
        assertTrue(tm.getWrappedMap().isEmpty());
    }

    @Test
    public void testEqualsAndHashCode() {
        Map<String, Integer> mapA = new HashMap<>();
        mapA.put("x", 1);
        mapA.put("y", 2);
        TrackingMap<String, Integer> tmA = new TrackingMap<>(mapA);

        Map<String, Integer> mapB = new HashMap<>();
        mapB.put("x", 1);
        mapB.put("y", 2);
        TrackingMap<String, Integer> tmB = new TrackingMap<>(mapB);

        // Equality based on underlying map
        assertTrue(tmA.equals(tmB));
        assertEquals(tmA.hashCode(), tmB.hashCode());

        // Different content
        tmB.put("z", 3);
        assertFalse(tmA.equals(tmB));
    }

    @Test
    public void testToStringMatchesInternalMap() {
        Map<String, String> base = new HashMap<>();
        base.put("alpha", "a");
        base.put("beta", "b");
        TrackingMap<String, String> tm = new TrackingMap<>(base);

        assertEquals(base.toString(), tm.toString());
    }

    @Test
    public void testPutAllAndViews() {
        Map<String, Integer> base = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        Map<String, Integer> other = new HashMap<>();
        other.put("one", 1);
        other.put("two", 2);
        tm.putAll(other);

        assertEquals(2, tm.size());
        assertTrue(tm.keySet().containsAll(Arrays.asList("one", "two")));
        assertTrue(tm.values().containsAll(Arrays.asList(1, 2)));
        assertEquals(2, tm.entrySet().size());
    }

    @Test
    public void testContainsValue() {
        Map<String, String> base = new HashMap<>();
        base.put("k1", "v1");
        base.put("k2", "v2");
        TrackingMap<String, String> tm = new TrackingMap<>(base);

        assertTrue(tm.containsValue("v1"));
        assertFalse(tm.containsValue("v3"));
    }

    @Test
    public void testGetWrappedMapReturnsOriginalReference() {
        Map<String, Integer> original = new HashMap<>();
        original.put("a", 10);
        TrackingMap<String, Integer> tm = new TrackingMap<>(original);

        Map<String, Integer> wrapped = tm.getWrappedMap();
        assertSame(original, wrapped);
        // Mutate through wrapped map and see effect
        wrapped.put("b", 20);
        assertEquals(Integer.valueOf(20), tm.get("b"));
    }

    /*** 3. Edge case & exception handling tests ***/

    @Test
    public void testGetWithNullKeyDoesNotThrow() {
        Map<String, String> base = new HashMap<>();
        base.put(null, "nullKeyValue");
        TrackingMap<String, String> tm = new TrackingMap<>(base);

        assertEquals("nullKeyValue", tm.get(null));
        assertTrue(tm.keysUsed().contains(null));
    }

    @Test
    public void testContainsKeyWithNullKey() {
        Map<String, String> base = new HashMap<>();
        base.put(null, "nullKeyValue");
        TrackingMap<String, String> tm = new TrackingMap<>(base);

        assertTrue(tm.containsKey(null));
        assertTrue(tm.keysUsed().contains(null));
    }

    @Test
    public void testRemoveWithNullKey() {
        Map<String, String> base = new HashMap<>();
        base.put(null, "nullKeyValue");
        TrackingMap<String, String> tm = new TrackingMap<>(base);

        assertEquals("nullKeyValue", tm.remove(null));
        assertFalse(tm.containsKey(null));
        assertFalse(tm.keysUsed().contains(null));
    }

    @Test
    public void testExpungeUnusedAfterClearLeavesMapEmpty() {
        Map<String, Integer> base = new HashMap<>();
        base.put("a", 1);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);
        tm.get("a");
        tm.clear(); // clears both map and readKeys
        tm.expungeUnused(); // should not throw and map stays empty
        assertTrue(tm.isEmpty());
    }
}
