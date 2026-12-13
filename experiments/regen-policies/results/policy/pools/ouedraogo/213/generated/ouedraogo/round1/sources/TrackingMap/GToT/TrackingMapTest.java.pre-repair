package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class TrackingMapTest {

    /* -------------------------------------------------
     *  1. List of public methods (including signatures)
     * ------------------------------------------------- */
    // Constructor
    // public TrackingMap(Map<K,V> map)

    // Map‑like operations
    // public V get(Object key)
    // public V put(K key, V value)
    // public boolean containsKey(Object key)
    // public void putAll(Map<? extends K, ? extends V> m)
    // public V remove(Object key)
    // public int size()
    // public boolean isEmpty()
    // public boolean equals(Object other)
    // public int hashCode()
    // public String toString()
    // public void clear()
    // public boolean containsValue(Object value)
    // public Collection<V> values()
    // public Set<K> keySet()
    // public Set<Entry<K,V>> entrySet()

    // Tracking‑specific operations
    // public void expungeUnused()
    // public void informAdditionalUsage(Collection<K> additional)
    // public void informAdditionalUsage(TrackingMap<K,V> additional)
    // public Set<K> keysUsed()
    // public Map<K,V> getWrappedMap()
    // public void setWrappedMap(Map<K,V> map)

    /* -------------------------------------------------
     *  2. Basic functionality tests for each method
     * ------------------------------------------------- */

    @Test
    public void testConstructorAndBasicMapOperations() {
        Map<String,Integer> base = new HashMap<>();
        base.put("a", 1);
        base.put("b", 2);
        TrackingMap<String,Integer> tm = new TrackingMap<>(base);

        assertEquals(2, tm.size());
        assertFalse(tm.isEmpty());
        assertTrue(tm.containsKey("a"));
        assertTrue(tm.containsValue(2));
        assertEquals(Integer.valueOf(1), tm.get("a"));
        assertEquals(Integer.valueOf(2), tm.put("c", 3));
        assertEquals(Integer.valueOf(3), tm.get("c"));
        assertTrue(tm.keySet().containsAll(Arrays.asList("a","b","c")));
    }

    @Test
    public void testGetMarksKeyAsRead() {
        TrackingMap<String,Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put("x", 10);
        assertTrue(tm.keysUsed().isEmpty());

        tm.get("x");
        assertTrue(tm.keysUsed().contains("x"));
    }

    @Test
    public void testContainsKeyMarksKeyAsRead() {
        TrackingMap<String,Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put("y", 20);
        assertFalse(tm.keysUsed().contains("y"));

        assertTrue(tm.containsKey("y"));
        assertTrue(tm.keysUsed().contains("y"));
    }

    @Test
    public void testPutAllCopiesAllEntries() {
        Map<String,Integer> src = new HashMap<>();
        src.put("p", 5);
        src.put("q", 6);

        TrackingMap<String,Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.putAll(src);

        assertEquals(Integer.valueOf(5), tm.get("p"));
        assertEquals(Integer.valueOf(6), tm.get("q"));
        assertEquals(2, tm.size());
    }

    @Test
    public void testRemoveDeletesFromMapAndReadKeys() {
        TrackingMap<String,Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put("z", 100);
        tm.get("z"); // mark as read
        assertTrue(tm.keysUsed().contains("z"));

        Integer old = tm.remove("z");
        assertEquals(Integer.valueOf(100), old);
        assertFalse(tm.containsKey("z"));
        assertFalse(tm.keysUsed().contains("z"));
    }

    @Test
    public void testClearEmptiesMapAndReadKeys() {
        TrackingMap<String,Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put("a",1);
        tm.get("a");
        tm.clear();

        assertTrue(tm.isEmpty());
        assertTrue(tm.keysUsed().isEmpty());
    }

    @Test
    public void testEqualsAndHashCodeDelegateToInternalMap() {
        Map<String,Integer> m1 = new HashMap<>();
        m1.put("k1",10);
        TrackingMap<String,Integer> tm = new TrackingMap<>(m1);

        Map<String,Integer> m2 = new HashMap<>(m1);
        assertTrue(tm.equals(m2));
        assertEquals(m1.hashCode(), tm.hashCode());
    }

    @Test
    public void testToStringMatchesInternalMap() {
        Map<String,Integer> base = new HashMap<>();
        base.put("x",1);
        TrackingMap<String,Integer> tm = new TrackingMap<>(base);
        assertEquals(base.toString(), tm.toString());
    }

    @Test
    public void testExpungeUnusedKeepsOnlyReadKeys() {
        TrackingMap<String,Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put("keep", 1);
        tm.put("drop", 2);
        tm.get("keep"); // mark as read
        tm.expungeUnused();

        assertTrue(tm.containsKey("keep"));
        assertFalse(tm.containsKey("drop"));
        assertEquals(1, tm.size());
    }

    @Test
    public void testInformAdditionalUsageCollectionAddsReadKeys() {
        TrackingMap<String,Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put("a", 1);
        tm.put("b", 2);
        // no reads yet
        tm.informAdditionalUsage(Arrays.asList("b", "c"));
        // after expunge, both b (read via inform) and a (never read) should be dropped
        tm.expungeUnused();
        assertFalse(tm.containsKey("a"));
        assertTrue(tm.containsKey("b"));
        assertFalse(tm.containsKey("c")); // c not present in map, just in readKeys
    }

    @Test
    public void testInformAdditionalUsageTrackingMapMergesReadKeys() {
        TrackingMap<String,Integer> tm1 = new TrackingMap<>(new HashMap<>());
        tm1.put("x", 1);
        tm1.get("x"); // read

        TrackingMap<String,Integer> tm2 = new TrackingMap<>(new HashMap<>());
        tm2.put("y", 2);
        tm2.get("y"); // read

        tm1.informAdditionalUsage(tm2);
        tm1.expungeUnused();

        // both x and y should survive because y was added via informAdditionalUsage
        assertTrue(tm1.containsKey("x"));
        assertTrue(tm1.containsKey("y"));
    }

    @Test
    public void testKeysUsedReturnsLiveSet() {
        TrackingMap<String,Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put("k", 9);
        tm.get("k");
        Set<String> used = tm.keysUsed();
        assertTrue(used.contains("k"));
        // modify the returned set should affect internal state
        used.remove("k");
        assertFalse(tm.keysUsed().contains("k"));
    }

    @Test
    public void testGetWrappedMapReturnsOriginalReference() {
        Map<String,Integer> original = new HashMap<>();
        original.put("a", 1);
        TrackingMap<String,Integer> tm = new TrackingMap<>(original);
        assertSame(original, tm.getWrappedMap());
    }

    @Test
    public void testSetWrappedMapReplacesContentAndClearsReadKeys() {
        Map<String,Integer> first = new HashMap<>();
        first.put("old", 0);
        TrackingMap<String,Integer> tm = new TrackingMap<>(first);
        tm.get("old"); // mark as read

        Map<String,Integer> second = new HashMap<>();
        second.put("new", 1);
        tm.setWrappedMap(second);

        assertEquals(1, tm.size());
        assertTrue(tm.containsKey("new"));
        assertFalse(tm.containsKey("old"));
        assertTrue(tm.keysUsed().isEmpty()); // read keys cleared
    }

    /* -------------------------------------------------
     *  3. Edge‑case & exception tests
     * ------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsNullMap() {
        new TrackingMap<String,Integer>(null);
    }

    @Test(expected = NullPointerException.class)
    public void testSetWrappedMapRejectsNull() {
        TrackingMap<String,Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.setWrappedMap(null); // Convention.throwIfNull should throw NPE
    }

    @Test
    public void testGetWithNullKey() {
        TrackingMap<String,Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put(null, 42);
        assertEquals(Integer.valueOf(42), tm.get(null));
        assertTrue(tm.keysUsed().contains(null));
    }

    @Test
    public void testContainsKeyWithNullKey() {
        TrackingMap<String,Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put(null, 99);
        assertTrue(tm.containsKey(null));
        assertTrue(tm.keysUsed().contains(null));
    }

    @Test
    public void testPutNullKeyAndValue() {
        TrackingMap<String,Integer> tm = new TrackingMap<>(new HashMap<>());
        Integer previous = tm.put(null, null);
        assertNull(previous);
        assertNull(tm.get(null));
        assertTrue(tm.containsKey(null));
    }

    @Test
    public void testExpungeUnusedWhenNoReadKeys() {
        TrackingMap<String,Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put("a",1);
        tm.put("b",2);
        // no reads
        tm.expungeUnused();
        assertTrue(tm.isEmpty());
    }

    @Test
    public void testInformAdditionalUsageWithEmptyCollectionDoesNotAffectExpunge() {
        TrackingMap<String,Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put("a",1);
        tm.put("b",2);
        tm.informAdditionalUsage(Collections.emptyList());
        tm.expungeUnused();
        // both entries removed because none were read nor added via inform
        assertTrue(tm.isEmpty());
    }

    @Test
    public void testRemoveNonExistingKeyDoesNotThrow() {
        TrackingMap<String,Integer> tm = new TrackingMap<>(new HashMap<>());
        assertNull(tm.remove("nonexistent"));
        // also ensure readKeys stays unchanged
        assertTrue(tm.keysUsed().isEmpty());
    }

    @Test
    public void testPutAllWithNullMapThrowsNPE() {
        TrackingMap<String,Integer> tm = new TrackingMap<>(new HashMap<>());
        try {
            tm.putAll(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testContainsValueDelegatesCorrectly() {
        TrackingMap<String,Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put("x", 5);
        assertTrue(tm.containsValue(5));
        assertFalse(tm.containsValue(10));
    }

    @Test
    public void testValuesCollectionReflectsMapChanges() {
        TrackingMap<String,Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put("a",1);
        tm.put("b",2);
        Collection<Integer> vals = tm.values();
        assertThat(vals, containsInAnyOrder(1,2));
        tm.remove("a");
        assertThat(vals, contains(2));
    }

    @Test
    public void testEntrySetReflectsMapChanges() {
        TrackingMap<String,Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put("k", 10);
        Set<Map.Entry<String,Integer>> entries = tm.entrySet();
        assertEquals(1, entries.size());
        Map.Entry<String,Integer> e = entries.iterator().next();
        assertEquals("k", e.getKey());
        assertEquals(Integer.valueOf(10), e.getValue());

        tm.put("k", 20);
        // entry set should reflect updated value
        e = entries.iterator().next();
        assertEquals(Integer.valueOf(20), e.getValue());
    }
}
