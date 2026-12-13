package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class TrackingMapTest {

    /* ----------------------------------------------------------------------
     * List of public methods (including constructor) in TrackingMap
     * ---------------------------------------------------------------------- */
    // public TrackingMap(Map<K,V> map)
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
    // public void expungeUnused()
    // public void informAdditionalUsage(Collection<K> additional)
    // public void informAdditionalUsage(TrackingMap<K,V> additional)
    // public Set<K> keysUsed()
    // public Map<K,V> getWrappedMap()

    /* ----------------------------------------------------------------------
     * Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsNullMap() {
        new TrackingMap<>(null);
    }

    @Test
    public void testPutAndGet() {
        Map<String, Integer> base = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        assertNull(tm.put("a", 1));          // first put returns null
        assertEquals(Integer.valueOf(1), tm.get("a"));
        assertTrue(tm.keysUsed().contains("a"));
    }

    @Test
    public void testGetWithNullKey() {
        Map<String, String> base = new HashMap<>();
        base.put(null, "nullValue");
        TrackingMap<String, String> tm = new TrackingMap<>(base);

        assertEquals("nullValue", tm.get(null));
        assertTrue(tm.keysUsed().contains(null));
    }

    @Test
    public void testContainsKeyTracksRead() {
        Map<String, String> base = new HashMap<>();
        base.put("x", "y");
        TrackingMap<String, String> tm = new TrackingMap<>(base);

        assertTrue(tm.containsKey("x"));
        assertTrue(tm.keysUsed().contains("x"));
    }

    @Test
    public void testContainsKeyWithNull() {
        Map<String, String> base = new HashMap<>();
        base.put(null, "v");
        TrackingMap<String, String> tm = new TrackingMap<>(base);

        assertTrue(tm.containsKey(null));
        assertTrue(tm.keysUsed().contains(null));
    }

    @Test
    public void testPutAll() {
        Map<String, Integer> base = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        Map<String, Integer> toPut = new HashMap<>();
        toPut.put("one", 1);
        toPut.put("two", 2);
        tm.putAll(toPut);

        assertEquals(Integer.valueOf(1), tm.get("one"));
        assertEquals(Integer.valueOf(2), tm.get("two"));
    }

    @Test
    public void testRemoveUpdatesReadKeys() {
        Map<String, String> base = new HashMap<>();
        base.put("k", "v");
        TrackingMap<String, String> tm = new TrackingMap<>(base);

        // Access the key first so it is recorded as read
        tm.get("k");
        assertTrue(tm.keysUsed().contains("k"));

        // Remove should delete the key from readKeys
        tm.remove("k");
        assertFalse(tm.keysUsed().contains("k"));
        assertNull(tm.getWrappedMap().get("k"));
    }

    @Test
    public void testSizeAndIsEmpty() {
        Map<Integer, String> base = new HashMap<>();
        TrackingMap<Integer, String> tm = new TrackingMap<>(base);

        assertTrue(tm.isEmpty());
        assertEquals(0, tm.size());

        tm.put(1, "one");
        assertFalse(tm.isEmpty());
        assertEquals(1, tm.size());
    }

    @Test
    public void testEqualsAndHashCode() {
        Map<String, Integer> base1 = new HashMap<>();
        base1.put("a", 10);
        TrackingMap<String, Integer> tm1 = new TrackingMap<>(base1);

        Map<String, Integer> base2 = new HashMap<>();
        base2.put("a", 10);
        TrackingMap<String, Integer> tm2 = new TrackingMap<>(base2);

        assertTrue(tm1.equals(tm2));
        assertEquals(tm1.hashCode(), tm2.hashCode());

        // Different content
        tm2.put("b", 20);
        assertFalse(tm1.equals(tm2));
    }

    @Test
    public void testEqualsWithNonMap() {
        Map<String, String> base = new HashMap<>();
        TrackingMap<String, String> tm = new TrackingMap<>(base);
        assertFalse(tm.equals("not a map"));
    }

    @Test
    public void testToStringReflectsWrappedMap() {
        Map<String, Integer> base = new HashMap<>();
        base.put("x", 5);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);
        assertEquals(base.toString(), tm.toString());
    }

    @Test
    public void testClearResetsBothMaps() {
        Map<String, String> base = new HashMap<>();
        base.put("k1", "v1");
        TrackingMap<String, String> tm = new TrackingMap<>(base);
        tm.get("k1"); // mark as read
        assertFalse(tm.isEmpty());

        tm.clear();
        assertTrue(tm.isEmpty());
        assertTrue(tm.keysUsed().isEmpty());
        assertTrue(tm.getWrappedMap().isEmpty());
    }

    @Test
    public void testContainsValue() {
        Map<String, Integer> base = new HashMap<>();
        base.put("a", 100);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);
        assertTrue(tm.containsValue(100));
        assertFalse(tm.containsValue(200));
    }

    @Test
    public void testValuesKeySetEntrySet() {
        Map<String, Integer> base = new HashMap<>();
        base.put("k", 1);
        base.put("m", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        Collection<Integer> values = tm.values();
        assertThat(values, containsInAnyOrder(1, 2));

        Set<String> keys = tm.keySet();
        assertThat(keys, containsInAnyOrder("k", "m"));

        Set<Map.Entry<String, Integer>> entries = tm.entrySet();
        Map<String, Integer> reconstructed = new HashMap<>();
        for (Map.Entry<String, Integer> e : entries) {
            reconstructed.put(e.getKey(), e.getValue());
        }
        assertEquals(base, reconstructed);
    }

    /* ----------------------------------------------------------------------
     * Edge‑case and exception handling tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testExpungeUnusedRemovesUnaccessedEntries() {
        Map<String, Integer> base = new HashMap<>();
        base.put("used", 1);
        base.put("unused", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        // Only "used" is accessed
        tm.get("used");
        assertTrue(tm.keysUsed().contains("used"));
        assertFalse(tm.keysUsed().contains("unused"));

        tm.expungeUnused();

        assertTrue(tm.containsKey("used"));
        assertFalse(tm.containsKey("unused"));
        assertEquals(1, tm.size());
    }

    @Test
    public void testExpungeUnusedWhenAllKeysRead() {
        Map<String, String> base = new HashMap<>();
        base.put("a", "A");
        base.put("b", "B");
        TrackingMap<String, String> tm = new TrackingMap<>(base);

        tm.get("a");
        tm.get("b");
        tm.expungeUnused();

        assertEquals(2, tm.size());
    }

    @Test
    public void testInformAdditionalUsageWithCollection() {
        Map<String, Integer> base = new HashMap<>();
        base.put("present", 1);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        List<String> extra = Arrays.asList("present", "absent");
        tm.informAdditionalUsage(extra);

        // Both keys should now be considered "used"
        assertTrue(tm.keysUsed().containsAll(extra));
        // expungeUnused should keep only "present" because "absent" is not in the wrapped map
        tm.expungeUnused();
        assertTrue(tm.containsKey("present"));
        assertFalse(tm.containsKey("absent"));
        assertEquals(1, tm.size());
    }

    @Test
    public void testInformAdditionalUsageWithAnotherTrackingMap() {
        Map<String, String> base1 = new HashMap<>();
        base1.put("x", "X");
        TrackingMap<String, String> tm1 = new TrackingMap<>(base1);
        tm1.get("x"); // mark x as used

        Map<String, String> base2 = new HashMap<>();
        base2.put("y", "Y");
        TrackingMap<String, String> tm2 = new TrackingMap<>(base2);
        tm2.get("y"); // mark y as used

        tm1.informAdditionalUsage(tm2);
        assertTrue(tm1.keysUsed().containsAll(Arrays.asList("x", "y")));

        // After expungeUnused, only "x" (which exists in tm1's wrapped map) should stay
        tm1.expungeUnused();
        assertTrue(tm1.containsKey("x"));
        assertFalse(tm1.containsKey("y"));
        assertEquals(1, tm1.size());
    }

    @Test(expected = NullPointerException.class)
    public void testInformAdditionalUsageCollectionNullThrowsNPE() {
        Map<String, Integer> base = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);
        tm.informAdditionalUsage(null);
    }

    @Test(expected = NullPointerException.class)
    public void testInformAdditionalUsageTrackingMapNullThrowsNPE() {
        Map<String, Integer> base = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);
        tm.informAdditionalUsage((TrackingMap<String,Integer>) null);
    }

    @Test
    public void testRemoveNonExistingKeyDoesNotAffectReadKeys() {
        Map<String, String> base = new HashMap<>();
        base.put("a", "A");
        TrackingMap<String, String> tm = new TrackingMap<>(base);

        // No prior read of "b"
        assertNull(tm.remove("b"));
        // keysUsed should still be empty because "b" was never read
        assertTrue(tm.keysUsed().isEmpty());
    }

    @Test
    public void testPutNullKeyAndValue() {
        Map<String, String> base = new HashMap<>();
        TrackingMap<String, String> tm = new TrackingMap<>(base);

        tm.put(null, null);
        assertTrue(tm.containsKey(null));
        assertNull(tm.get(null));
        // Accessing null key records it as used
        assertTrue(tm.keysUsed().contains(null));
    }

    @Test
    public void testGetWrappedMapReturnsOriginalReference() {
        Map<String, Integer> original = new HashMap<>();
        original.put("one", 1);
        TrackingMap<String, Integer> tm = new TrackingMap<>(original);
        assertSame(original, tm.getWrappedMap());
    }

    @Test
    public void testKeysUsedIsIndependentCopy() {
        Map<String, Integer> base = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);
        tm.put("a", 1);
        tm.get("a");

        Set<String> used = tm.keysUsed();
        used.clear(); // modify the returned set

        // The internal readKeys set should NOT be cleared by external modification
        assertTrue(tm.keysUsed().contains("a"));
    }
}
