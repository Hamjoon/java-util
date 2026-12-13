package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class TrackingMapTest {

    // ----------------------------------------------------------------------
    // Constructor validation
    // ----------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsNullMap() {
        new TrackingMap<>(null);
    }

    // ----------------------------------------------------------------------
    // Basic Map delegation (put, get, containsKey, size, isEmpty)
    // ----------------------------------------------------------------------
    @Test
    public void testPutAndGetDelegate() {
        Map<String, Integer> backing = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(backing);

        assertTrue(tm.isEmpty());
        assertEquals(0, tm.size());

        tm.put("a", 1);
        tm.put("b", 2);
        assertEquals(2, tm.size());
        assertFalse(tm.isEmpty());

        // get does not affect size but records usage
        assertEquals(Integer.valueOf(1), tm.get("a"));
        assertEquals(Integer.valueOf(2), tm.get("b"));
        assertEquals(Integer.valueOf(null), tm.get("c")); // missing key returns null

        // keysUsed should contain accessed keys (including the missing one)
        Set<String> used = tm.keysUsed();
        assertTrue(used.containsAll(Arrays.asList("a", "b", "c")));
    }

    @Test
    public void testContainsKeyRecordsUsage() {
        Map<String, String> backing = new HashMap<>();
        backing.put("x", "42");
        TrackingMap<String, String> tm = new TrackingMap<>(backing);

        assertTrue(tm.containsKey("x"));
        assertFalse(tm.containsKey("y"));

        Set<String> used = tm.keysUsed();
        assertTrue(used.containsAll(Arrays.asList("x", "y")));
    }

    // ----------------------------------------------------------------------
    // Removal semantics
    // ----------------------------------------------------------------------
    @Test
    public void testRemoveUpdatesReadKeys() {
        Map<String, String> backing = new HashMap<>();
        backing.put("k1", "v1");
        backing.put("k2", "v2");
        TrackingMap<String, String> tm = new TrackingMap<>(backing);

        // Access both keys first
        tm.get("k1");
        tm.get("k2");
        assertTrue(tm.keysUsed().containsAll(Arrays.asList("k1", "k2")));

        // Remove k1 – it should also disappear from keysUsed
        assertEquals("v1", tm.remove("k1"));
        assertFalse(tm.keysUsed().contains("k1"));
        assertTrue(tm.keysUsed().contains("k2"));

        // Removing a non‑existent key should be a no‑op on keysUsed
        assertNull(tm.remove("nope"));
        assertTrue(tm.keysUsed().contains("k2"));
    }

    // ----------------------------------------------------------------------
    // Expunge unused entries
    // ----------------------------------------------------------------------
    @Test
    public void testExpungeUnusedKeepsOnlyAccessedKeys() {
        Map<String, Integer> backing = new HashMap<>();
        backing.put("used1", 10);
        backing.put("used2", 20);
        backing.put("unused", 30);
        TrackingMap<String, Integer> tm = new TrackingMap<>(backing);

        // Access only used1 and used2 (via get and containsKey)
        tm.get("used1");
        tm.containsKey("used2");

        // Before expunge, map still contains all three entries
        assertEquals(3, tm.size());

        tm.expungeUnused();

        // After expunge, only the accessed keys should remain
        assertEquals(2, tm.size());
        assertTrue(tm.keySet().containsAll(Arrays.asList("used1", "used2")));
        assertFalse(tm.keySet().contains("unused"));
    }

    @Test
    public void testExpungeUnusedWhenNoAccessedKeysClearsMap() {
        Map<String, String> backing = new HashMap<>();
        backing.put("a", "A");
        backing.put("b", "B");
        TrackingMap<String, String> tm = new TrackingMap<>(backing);

        // No access at all
        tm.expungeUnused();

        assertTrue(tm.isEmpty());
    }

    // ----------------------------------------------------------------------
    // clear() resets both map and usage tracking
    // ----------------------------------------------------------------------
    @Test
    public void testClearEmptiesMapAndUsage() {
        Map<String, String> backing = new HashMap<>();
        backing.put("k", "v");
        TrackingMap<String, String> tm = new TrackingMap<>(backing);

        tm.get("k");
        assertFalse(tm.isEmpty());
        assertFalse(tm.keysUsed().isEmpty());

        tm.clear();
        assertTrue(tm.isEmpty());
        assertTrue(tm.keysUsed().isEmpty());
    }

    // ----------------------------------------------------------------------
    // informAdditionalUsage – collection overload
    // ----------------------------------------------------------------------
    @Test
    public void testInformAdditionalUsageWithCollection() {
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(backing);

        // No usage yet
        assertTrue(tm.keysUsed().isEmpty());

        List<String> extra = Arrays.asList("a", "c"); // "c" is not present in the map
        tm.informAdditionalUsage(extra);

        Set<String> used = tm.keysUsed();
        assertTrue(used.containsAll(Arrays.asList("a", "c")));
        // map itself is unchanged
        assertEquals(2, tm.size());
    }

    // ----------------------------------------------------------------------
    // informAdditionalUsage – TrackingMap overload
    // ----------------------------------------------------------------------
    @Test
    public void testInformAdditionalUsageWithAnotherTrackingMap() {
        Map<String, String> map1 = new HashMap<>();
        map1.put("x", "X");
        map1.put("y", "Y");
        TrackingMap<String, String> tm1 = new TrackingMap<>(map1);
        tm1.get("x"); // mark x as used

        Map<String, String> map2 = new HashMap<>();
        map2.put("y", "Y");
        map2.put("z", "Z");
        TrackingMap<String, String> tm2 = new TrackingMap<>(map2);
        tm2.get("z"); // mark z as used

        // Merge usage from tm2 into tm1
        tm1.informAdditionalUsage(tm2);

        Set<String> used = tm1.keysUsed();
        assertTrue(used.containsAll(Arrays.asList("x", "z"))); // x from tm1, z from tm2
        assertFalse(used.contains("y")); // y was never accessed in either map
    }

    // ----------------------------------------------------------------------
    // Delegated collection views and other Map methods
    // ----------------------------------------------------------------------
    @Test
    public void testDelegatedViewsAndUtilityMethods() {
        Map<String, Integer> backing = new HashMap<>();
        backing.put("k1", 100);
        backing.put("k2", 200);
        TrackingMap<String, Integer> tm = new TrackingMap<>(backing);

        // values()
        Collection<Integer> values = tm.values();
        assertTrue(values.containsAll(Arrays.asList(100, 200)));

        // entrySet()
        Set<Map.Entry<String, Integer>> entries = tm.entrySet();
        assertEquals(2, entries.size());
        for (Map.Entry<String, Integer> e : entries) {
            assertTrue(backing.containsKey(e.getKey()));
            assertEquals(backing.get(e.getKey()), e.getValue());
        }

        // containsValue()
        assertTrue(tm.containsValue(100));
        assertFalse(tm.containsValue(999));

        // equals and hashCode delegate to internal map
        Map<String, Integer> another = new HashMap<>(backing);
        assertTrue(tm.equals(another));
        assertEquals(backing.hashCode(), tm.hashCode());

        // toString mirrors internal map's toString
        assertEquals(backing.toString(), tm.toString());
    }

    // ----------------------------------------------------------------------
    // getWrappedMap and setWrappedMap (including null‑check)
    // ----------------------------------------------------------------------
    @Test
    public void testGetWrappedMapReturnsOriginalReference() {
        Map<String, String> original = new HashMap<>();
        original.put("one", "1");
        TrackingMap<String, String> tm = new TrackingMap<>(original);
        assertSame(original, tm.getWrappedMap());
    }

    @Test
    public void testSetWrappedMapReplacesContentAndResetsUsage() {
        Map<String, String> first = new HashMap<>();
        first.put("a", "A");
        TrackingMap<String, String> tm = new TrackingMap<>(first);
        tm.get("a"); // mark usage

        Map<String, String> second = new HashMap<>();
        second.put("b", "B");
        second.put("c", "C");

        tm.setWrappedMap(second);

        // The underlying map should now be the second map
        assertEquals(2, tm.size());
        assertTrue(tm.keySet().containsAll(Arrays.asList("b", "c")));
        assertFalse(tm.keySet().contains("a"));

        // Usage tracking must have been cleared by setWrappedMap
        assertTrue(tm.keysUsed().isEmpty());
    }

    // ----------------------------------------------------------------------
    // Edge cases: null key handling for get/containsKey/remove
    // ----------------------------------------------------------------------
    @Test
    public void testNullKeyIsHandledGracefully() {
        Map<String, String> backing = new HashMap<>();
        backing.put(null, "nullValue");
        TrackingMap<String, String> tm = new TrackingMap<>(backing);

        // get with null key
        assertEquals("nullValue", tm.get(null));
        assertTrue(tm.keysUsed().contains(null));

        // containsKey with null
        assertTrue(tm.containsKey(null));

        // remove with null
        assertEquals("nullValue", tm.remove(null));
        assertFalse(tm.keySet().contains(null));
        assertFalse(tm.keysUsed().contains(null));
    }

    // ----------------------------------------------------------------------
    // putAll delegates correctly
    // ----------------------------------------------------------------------
    @Test
    public void testPutAllAddsAllEntries() {
        Map<String, Integer> source = new HashMap<>();
        source.put("x", 1);
        source.put("y", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.putAll(source);
        assertEquals(2, tm.size());
        assertEquals(Integer.valueOf(1), tm.get("x"));
        assertEquals(Integer.valueOf(2), tm.get("y"));
    }
}
