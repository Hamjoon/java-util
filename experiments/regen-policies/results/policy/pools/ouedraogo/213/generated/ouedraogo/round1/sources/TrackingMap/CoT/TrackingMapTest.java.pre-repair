package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class TrackingMapTest {

    /* -------------------------------------------------
     *  List of public methods extracted from TrackingMap
     * -------------------------------------------------
     *
     *  public TrackingMap(Map<K,V> map)
     *  public V get(Object key)
     *  public V put(K key, V value)
     *  public boolean containsKey(Object key)
     *  public void putAll(Map<? extends K, ? extends V> m)
     *  public V remove(Object key)
     *  public int size()
     *  public boolean isEmpty()
     *  public boolean equals(Object other)
     *  public int hashCode()
     *  public String toString()
     *  public void clear()
     *  public boolean containsValue(Object value)
     *  public Collection<V> values()
     *  public Set<K> keySet()
     *  public Set<Entry<K,V>> entrySet()
     *  public void expungeUnused()
     *  public void informAdditionalUsage(Collection<K> additional)
     *  public void informAdditionalUsage(TrackingMap<K,V> additional)
     *  public Set<K> keysUsed()
     *  public Map<K,V> getWrappedMap()
     *  public void setWrappedMap(Map<K,V> map)
     */

    // ----------------------------------------------------------------------
    //  Basic functionality tests
    // ----------------------------------------------------------------------

    @Test(expected = IllegalArgumentException.class)
    public void testConstructor_nullMapThrows() {
        new TrackingMap<String, Integer>(null);
    }

    @Test
    public void testGet_marksKeyAsUsed() {
        Map<String, Integer> base = new HashMap<>();
        base.put("a", 1);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        assertEquals(Integer.valueOf(1), tm.get("a"));
        assertTrue(tm.keysUsed().contains("a"));
    }

    @Test
    public void testPut_returnsPreviousValue() {
        Map<String, Integer> base = new HashMap<>();
        base.put("x", 10);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        Integer prev = tm.put("x", 20);
        assertEquals(Integer.valueOf(10), prev);
        assertEquals(Integer.valueOf(20), tm.getWrappedMap().get("x"));
    }

    @Test
    public void testContainsKey_marksKeyAsUsed() {
        Map<String, Integer> base = new HashMap<>();
        base.put("key", 5);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        assertTrue(tm.containsKey("key"));
        assertTrue(tm.keysUsed().contains("key"));
    }

    @Test(expected = NullPointerException.class)
    public void testPutAll_nullMapThrows() {
        Map<String, Integer> base = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);
        tm.putAll(null);
    }

    @Test
    public void testRemove_removesEntryAndUnmarksKey() {
        Map<String, Integer> base = new HashMap<>();
        base.put("rem", 99);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        // Access the key first so it becomes "read"
        tm.get("rem");
        assertTrue(tm.keysUsed().contains("rem"));

        Integer removed = tm.remove("rem");
        assertEquals(Integer.valueOf(99), removed);
        assertFalse(tm.getWrappedMap().containsKey("rem"));
        assertFalse(tm.keysUsed().contains("rem"));
    }

    @Test
    public void testSize_and_isEmpty() {
        Map<String, Integer> base = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);
        assertTrue(tm.isEmpty());
        assertEquals(0, tm.size());

        tm.put("one", 1);
        assertFalse(tm.isEmpty());
        assertEquals(1, tm.size());
    }

    @Test
    public void testEquals_and_hashCode() {
        Map<String, Integer> map1 = new HashMap<>();
        map1.put("a", 1);
        map1.put("b", 2);
        TrackingMap<String, Integer> tm1 = new TrackingMap<>(map1);

        Map<String, Integer> map2 = new HashMap<>(map1);
        TrackingMap<String, Integer> tm2 = new TrackingMap<>(map2);

        assertTrue(tm1.equals(map2));
        assertTrue(tm1.equals(tm2));
        assertEquals(tm1.hashCode(), tm2.hashCode());
    }

    @Test
    public void testToString_matchesUnderlyingMap() {
        Map<String, Integer> base = new HashMap<>();
        base.put("x", 42);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);
        assertEquals(base.toString(), tm.toString());
    }

    @Test
    public void testClear_resetsMapAndReadKeys() {
        Map<String, Integer> base = new HashMap<>();
        base.put("a", 1);
        base.put("b", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        // Access a key to populate readKeys
        tm.get("a");
        assertFalse(tm.isEmpty());
        assertFalse(tm.keysUsed().isEmpty());

        tm.clear();
        assertTrue(tm.isEmpty());
        assertTrue(tm.keysUsed().isEmpty());
    }

    @Test
    public void testContainsValue() {
        Map<String, Integer> base = new HashMap<>();
        base.put("alpha", 100);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);
        assertTrue(tm.containsValue(100));
        assertFalse(tm.containsValue(999));
    }

    @Test
    public void testValues_collectionReflectsMap() {
        Map<String, Integer> base = new HashMap<>();
        base.put("one", 1);
        base.put("two", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);
        Collection<Integer> vals = tm.values();
        assertTrue(vals.containsAll(Arrays.asList(1, 2)));
        assertEquals(2, vals.size());
    }

    @Test
    public void testKeySet_and_entrySet() {
        Map<String, Integer> base = new HashMap<>();
        base.put("k1", 10);
        base.put("k2", 20);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        Set<String> keys = tm.keySet();
        assertTrue(keys.containsAll(Arrays.asList("k1", "k2")));
        assertEquals(2, keys.size());

        Set<Map.Entry<String, Integer>> entries = tm.entrySet();
        for (Map.Entry<String, Integer> e : entries) {
            assertEquals(base.get(e.getKey()), e.getValue());
        }
    }

    @Test
    public void testExpungeUnused_removesOnlyUnusedEntries() {
        Map<String, Integer> base = new HashMap<>();
        base.put("used", 1);
        base.put("unused", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        // Access only "used"
        tm.get("used");
        assertTrue(tm.keysUsed().contains("used"));
        assertFalse(tm.keysUsed().contains("unused"));

        tm.expungeUnused();

        assertTrue(tm.getWrappedMap().containsKey("used"));
        assertFalse(tm.getWrappedMap().containsKey("unused"));
        assertEquals(1, tm.size());
    }

    @Test
    public void testInformAdditionalUsage_collectionAddsKeys() {
        Map<String, Integer> base = new HashMap<>();
        base.put("a", 1);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        Collection<String> extra = Arrays.asList("extra1", "extra2");
        tm.informAdditionalUsage(extra);

        assertTrue(tm.keysUsed().containsAll(extra));
    }

    @Test
    public void testInformAdditionalUsage_TrackingMapAddsKeys() {
        Map<String, Integer> base1 = new HashMap<>();
        base1.put("x", 9);
        TrackingMap<String, Integer> tm1 = new TrackingMap<>(base1);
        tm1.get("x"); // mark "x" as used

        Map<String, Integer> base2 = new HashMap<>();
        base2.put("y", 8);
        TrackingMap<String, Integer> tm2 = new TrackingMap<>(base2);
        tm2.get("y"); // mark "y" as used

        tm1.informAdditionalUsage(tm2);
        assertTrue(tm1.keysUsed().containsAll(Arrays.asList("x", "y")));
    }

    @Test
    public void testKeysUsed_returnsUnderlyingReadSet() {
        Map<String, Integer> base = new HashMap<>();
        base.put("k", 5);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);
        tm.get("k");
        Set<String> used = tm.keysUsed();
        assertEquals(1, used.size());
        assertTrue(used.contains("k"));
    }

    @Test
    public void testGetWrappedMap_returnsOriginalMapReference() {
        Map<String, Integer> base = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);
        assertSame(base, tm.getWrappedMap());
    }

    @Test
    public void testSetWrappedMap_replacesContentsAndClearsReadKeys() {
        Map<String, Integer> original = new HashMap<>();
        original.put("old", 1);
        TrackingMap<String, Integer> tm = new TrackingMap<>(original);
        tm.get("old"); // mark "old" as used

        Map<String, Integer> newMap = new HashMap<>();
        newMap.put("new", 2);
        tm.setWrappedMap(newMap);

        // underlying map should now be the new one
        assertEquals(1, tm.size());
        assertTrue(tm.getWrappedMap().containsKey("new"));
        assertFalse(tm.getWrappedMap().containsKey("old"));

        // read keys should be cleared by setWrappedMap (clear() is called internally)
        assertTrue(tm.keysUsed().isEmpty());
    }

    // ----------------------------------------------------------------------
    //  Edge‑case and exception handling tests
    // ----------------------------------------------------------------------

    @Test
    public void testGet_nullKeyWhenMapAllowsNulls() {
        Map<String, Integer> base = new HashMap<>();
        base.put(null, 123);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        Integer val = tm.get(null);
        assertEquals(Integer.valueOf(123), val);
        assertTrue(tm.keysUsed().contains(null));
    }

    @Test
    public void testContainsKey_nullKeyWhenMapAllowsNulls() {
        Map<String, Integer> base = new HashMap<>();
        base.put(null, 555);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        assertTrue(tm.containsKey(null));
        assertTrue(tm.keysUsed().contains(null));
    }

    @Test
    public void testPut_nullKeyAndNullValue() {
        Map<String, Integer> base = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        // HashMap permits null keys and values
        tm.put(null, null);
        assertTrue(tm.getWrappedMap().containsKey(null));
        assertNull(tm.get(null));
    }

    @Test
    public void testExpungeUnused_whenAllKeysAccessedKeepsAll() {
        Map<String, Integer> base = new HashMap<>();
        base.put("a", 1);
        base.put("b", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        tm.get("a");
        tm.containsKey("b");

        tm.expungeUnused();
        assertEquals(2, tm.size());
        assertTrue(tm.getWrappedMap().containsKey("a"));
        assertTrue(tm.getWrappedMap().containsKey("b"));
    }

    @Test
    public void testInformAdditionalUsage_withEmptyCollectionDoesNotAlterReadKeys() {
        Map<String, Integer> base = new HashMap<>();
        base.put("k", 9);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);
        tm.get("k");

        Set<String> before = new HashSet<>(tm.keysUsed());
        tm.informAdditionalUsage(Collections.emptyList());
        assertEquals(before, tm.keysUsed());
    }

    @Test
    public void testRemove_nonExistingKeyReturnsNullAndDoesNotAffectReadKeys() {
        Map<String, Integer> base = new HashMap<>();
        base.put("present", 1);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);
        tm.get("present");

        assertNull(tm.remove("absent"));
        // readKeys should still contain "present" only
        assertTrue(tm.keysUsed().contains("present"));
        assertFalse(tm.keysUsed().contains("absent"));
    }

    @Test
    public void testClear_onAlreadyEmptyMapLeavesReadKeysEmpty() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.clear(); // should not throw
        assertTrue(tm.isEmpty());
        assertTrue(tm.keysUsed().isEmpty());
    }
}
