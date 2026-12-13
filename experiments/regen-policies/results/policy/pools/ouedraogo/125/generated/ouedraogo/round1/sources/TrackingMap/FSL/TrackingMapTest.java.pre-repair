package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class TrackingMapTest {

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorNullMap() {
        new TrackingMap<>(null);
    }

    @Test
    public void testBasicPutGetAndContainsKeyTracking() {
        Map<String, Integer> base = new HashMap<>();
        base.put("a", 1);
        base.put("b", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        // initially no keys are marked as used
        assertTrue(tm.keysUsed().isEmpty());

        // get marks the key
        assertEquals(Integer.valueOf(1), tm.get("a"));
        assertTrue(tm.keysUsed().contains("a"));
        assertFalse(tm.keysUsed().contains("b"));

        // containsKey also marks the key
        assertTrue(tm.containsKey("b"));
        assertTrue(tm.keysUsed().contains("b"));
    }

    @Test
    public void testGetNullKeyTracking() {
        Map<String, Integer> base = new HashMap<>();
        base.put(null, 99);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        assertEquals(Integer.valueOf(99), tm.get(null));
        assertTrue(tm.keysUsed().contains(null));
    }

    @Test
    public void testRemoveUpdatesReadKeys() {
        Map<String, String> base = new HashMap<>();
        base.put("x", "X");
        base.put("y", "Y");
        TrackingMap<String, String> tm = new TrackingMap<>(base);

        // mark both keys as accessed
        tm.get("x");
        tm.containsKey("y");
        assertEquals(2, tm.keysUsed().size());

        // remove one key – it should also disappear from readKeys
        tm.remove("x");
        assertFalse(tm.keySet().contains("x"));
        assertFalse(tm.keysUsed().contains("x"));
        assertTrue(tm.keysUsed().contains("y"));
    }

    @Test
    public void testExpungeUnusedKeepsOnlyAccessed() {
        Map<String, Integer> base = new HashMap<>();
        base.put("one", 1);
        base.put("two", 2);
        base.put("three", 3);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        // Access only "one" and "two"
        tm.get("one");
        tm.containsKey("two");

        // Before expunge, all keys are present
        assertEquals(3, tm.size());

        tm.expungeUnused();

        // After expunge, only accessed keys remain
        assertEquals(2, tm.size());
        assertTrue(tm.keySet().containsAll(Arrays.asList("one", "two")));
        assertFalse(tm.keySet().contains("three"));
    }

    @Test
    public void testInformAdditionalUsageCollection() {
        Map<String, Integer> base = new HashMap<>();
        base.put("a", 10);
        base.put("b", 20);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        // No keys used initially
        assertTrue(tm.keysUsed().isEmpty());

        // Inform usage with a collection that contains a key not in the map
        List<String> extra = Arrays.asList("b", "c");
        tm.informAdditionalUsage(extra);

        // "b" is now considered used, "c" is recorded even though not present in the map
        assertTrue(tm.keysUsed().containsAll(Arrays.asList("b", "c")));
        assertTrue(tm.keySet().containsAll(Arrays.asList("a", "b")));
        assertFalse(tm.keySet().contains("c"));

        // Expunge should keep "b" (used) and remove "a" (unused)
        tm.expungeUnused();
        assertEquals(1, tm.size());
        assertTrue(tm.keySet().contains("b"));
        assertFalse(tm.keySet().contains("a"));
    }

    @Test
    public void testInformAdditionalUsageTrackingMap() {
        Map<String, Integer> base1 = new HashMap<>();
        base1.put("x", 1);
        base1.put("y", 2);
        TrackingMap<String, Integer> tm1 = new TrackingMap<>(base1);
        tm1.get("x"); // mark x

        Map<String, Integer> base2 = new HashMap<>();
        base2.put("y", 20);
        base2.put("z", 30);
        TrackingMap<String, Integer> tm2 = new TrackingMap<>(base2);
        tm2.get("z"); // mark z

        // Merge usage from tm2 into tm1
        tm1.informAdditionalUsage(tm2);

        // tm1 should now consider both x and z as used (z is not in tm1's map)
        assertTrue(tm1.keysUsed().containsAll(Arrays.asList("x", "z")));

        // After expunge, only "x" (present and used) should remain
        tm1.expungeUnused();
        assertEquals(1, tm1.size());
        assertTrue(tm1.keySet().contains("x"));
        assertFalse(tm1.keySet().contains("y"));
    }

    @Test
    public void testClearEmptiesMapAndReadKeys() {
        Map<String, String> base = new HashMap<>();
        base.put("k1", "v1");
        base.put("k2", "v2");
        TrackingMap<String, String> tm = new TrackingMap<>(base);
        tm.get("k1");
        tm.containsKey("k2");

        assertFalse(tm.isEmpty());
        assertFalse(tm.keysUsed().isEmpty());

        tm.clear();

        assertTrue(tm.isEmpty());
        assertTrue(tm.keysUsed().isEmpty());
        assertTrue(tm.getWrappedMap().isEmpty());
    }

    @Test
    public void testPutAllAndContainsValue() {
        Map<String, Integer> base = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        Map<String, Integer> toPut = new HashMap<>();
        toPut.put("p", 5);
        toPut.put("q", 10);
        tm.putAll(toPut);

        assertEquals(2, tm.size());
        assertTrue(tm.containsValue(5));
        assertTrue(tm.containsValue(10));
        assertFalse(tm.containsValue(99));
    }

    @Test
    public void testEqualsAndHashCode() {
        Map<String, Integer> mapA = new HashMap<>();
        mapA.put("a", 1);
        mapA.put("b", 2);
        TrackingMap<String, Integer> tmA = new TrackingMap<>(mapA);

        Map<String, Integer> mapB = new HashMap<>();
        mapB.put("a", 1);
        mapB.put("b", 2);
        TrackingMap<String, Integer> tmB = new TrackingMap<>(mapB);

        assertTrue(tmA.equals(mapB));
        assertTrue(tmA.equals(tmB));
        assertEquals(tmA.hashCode(), tmB.hashCode());

        // Different content
        mapB.put("c", 3);
        assertFalse(tmA.equals(tmB));
    }

    @Test
    public void testToStringAndEntrySetViews() {
        Map<String, String> base = new LinkedHashMap<>(); // preserve order for predictable toString
        base.put("first", "1st");
        base.put("second", "2nd");
        TrackingMap<String, String> tm = new TrackingMap<>(base);

        String expected = "{first=1st, second=2nd}";
        assertEquals(expected, tm.toString());

        Set<Map.Entry<String, String>> entries = tm.entrySet();
        assertEquals(2, entries.size());

        // Verify that modifying the underlying map via entrySet reflects in TrackingMap
        Iterator<Map.Entry<String, String>> it = entries.iterator();
        it.next().setValue("ONE");
        assertEquals("ONE", tm.get("first"));
    }

    @Test
    public void testValuesAndKeySetViews() {
        Map<Integer, String> base = new HashMap<>();
        base.put(1, "one");
        base.put(2, "two");
        TrackingMap<Integer, String> tm = new TrackingMap<>(base);

        Collection<String> values = tm.values();
        assertTrue(values.containsAll(Arrays.asList("one", "two")));

        Set<Integer> keys = tm.keySet();
        assertTrue(keys.containsAll(Arrays.asList(1, 2)));

        // Remove via keySet view and ensure TrackingMap updates accordingly
        keys.remove(1);
        assertFalse(tm.containsKey(1));
        assertEquals(1, tm.size());
    }

    @Test
    public void testSizeAndIsEmpty() {
        Map<String, String> base = new HashMap<>();
        TrackingMap<String, String> tm = new TrackingMap<>(base);
        assertTrue(tm.isEmpty());
        assertEquals(0, tm.size());

        tm.put("x", "X");
        assertFalse(tm.isEmpty());
        assertEquals(1, tm.size());
    }

    @Test
    public void testGetWrappedMapReference() {
        Map<String, Integer> base = new HashMap<>();
        base.put("alpha", 100);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);
        Map<String, Integer> wrapped = tm.getWrappedMap();

        assertSame(base, wrapped);
        assertEquals(Integer.valueOf(100), wrapped.get("alpha"));
    }
}
