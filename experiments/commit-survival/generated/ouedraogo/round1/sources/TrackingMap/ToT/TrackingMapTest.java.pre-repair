package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class TrackingMapTest {

    /*** Constructor ***/
    @Test(expected = IllegalArgumentException.class)
    public void testConstructor_nullMap_throwsException() {
        new TrackingMap<>(null);
    }

    @Test
    public void testConstructor_validMap_initialState() {
        Map<String, Integer> backing = new HashMap<>();
        backing.put("one", 1);
        TrackingMap<String, Integer> tm = new TrackingMap<>(backing);
        assertTrue(tm.isEmpty() == backing.isEmpty());
        assertEquals(backing.size(), tm.size());
        assertTrue(tm.keysUsed().isEmpty());
        assertSame(backing, tm.getWrappedMap());
    }

    /*** put ***/
    @Test
    public void testPut_andPutAll() {
        TrackingMap<String, String> tm = new TrackingMap<>(new HashMap<>());
        assertNull(tm.put("k1", "v1"));
        assertEquals("v1", tm.get("k1"));
        assertEquals("v1", tm.put("k1", "v2"));
        assertEquals("v2", tm.get("k1"));

        Map<String, String> extra = new HashMap<>();
        extra.put("k2", "v2");
        extra.put("k3", "v3");
        tm.putAll(extra);
        assertEquals("v2", tm.get("k2"));
        assertEquals("v3", tm.get("k3"));
        assertEquals(3, tm.size());
    }

    /*** get ***/
    @Test
    public void testGet_recordsKey() {
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 10);
        TrackingMap<String, Integer> tm = new TrackingMap<>(backing);

        assertEquals(Integer.valueOf(10), tm.get("a"));
        assertTrue(tm.keysUsed().contains("a"));

        // get a non‑existent key should still record it
        assertNull(tm.get("missing"));
        assertTrue(tm.keysUsed().contains("missing"));
    }

    @Test
    public void testGet_nullKey() {
        Map<String, Integer> backing = new HashMap<>();
        backing.put(null, 42);
        TrackingMap<String, Integer> tm = new TrackingMap<>(backing);

        assertEquals(Integer.valueOf(42), tm.get(null));
        assertTrue(tm.keysUsed().contains(null));
    }

    /*** containsKey ***/
    @Test
    public void testContainsKey_recordsKey() {
        Map<String, String> backing = new HashMap<>();
        backing.put("x", "y");
        TrackingMap<String, String> tm = new TrackingMap<>(backing);

        assertTrue(tm.containsKey("x"));
        assertTrue(tm.keysUsed().contains("x"));

        assertFalse(tm.containsKey("z"));
        assertTrue(tm.keysUsed().contains("z"));
    }

    /*** remove ***/
    @Test
    public void testRemove_updatesReadKeys() {
        Map<String, Integer> backing = new HashMap<>();
        backing.put("key", 1);
        TrackingMap<String, Integer> tm = new TrackingMap<>(backing);

        // read the key first
        tm.get("key");
        assertTrue(tm.keysUsed().contains("key"));

        // remove should delete it from readKeys
        assertEquals(Integer.valueOf(1), tm.remove("key"));
        assertFalse(tm.keysUsed().contains("key"));
        assertFalse(tm.containsKey("key"));
    }

    /*** expungeUnused ***/
    @Test
    public void testExpungeUnused_retainsOnlyReadKeys() {
        Map<String, String> backing = new HashMap<>();
        backing.put("a", "A");
        backing.put("b", "B");
        backing.put("c", "C");
        TrackingMap<String, String> tm = new TrackingMap<>(backing);

        // Access a and b (via get and containsKey)
        tm.get("a");
        tm.containsKey("b");
        // c is never accessed

        tm.expungeUnused();

        // internal map should now contain only a and b
        assertEquals(2, tm.size());
        assertTrue(tm.containsKey("a"));
        assertTrue(tm.containsKey("b"));
        assertFalse(tm.containsKey("c"));
    }

    /*** informAdditionalUsage(Collection) ***/
    @Test
    public void testInformAdditionalUsage_collectionAddsKeys() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());

        List<String> extraKeys = Arrays.asList("p", "q", "r");
        tm.informAdditionalUsage(extraKeys);

        assertThat(tm.keysUsed(), containsInAnyOrder("p", "q", "r"));
    }

    /*** informAdditionalUsage(TrackingMap) ***/
    @Test
    public void testInformAdditionalUsage_otherTrackingMapMergesKeys() {
        TrackingMap<String, Integer> tm1 = new TrackingMap<>(new HashMap<>());
        TrackingMap<String, Integer> tm2 = new TrackingMap<>(new HashMap<>());

        tm1.get("alpha");   // records alpha
        tm2.get("beta");    // records beta
        tm2.get("gamma");   // records gamma

        tm1.informAdditionalUsage(tm2);

        assertThat(tm1.keysUsed(), containsInAnyOrder("alpha", "beta", "gamma"));
    }

    /*** keysUsed ***/
    @Test
    public void testKeysUsedReflectsAccesses() {
        TrackingMap<String, String> tm = new TrackingMap<>(new HashMap<>());
        tm.put("k1", "v1");
        tm.put("k2", "v2");

        tm.get("k1");
        tm.containsKey("k2");

        Set<String> used = tm.keysUsed();
        assertEquals(2, used.size());
        assertTrue(used.containsAll(Arrays.asList("k1", "k2")));
    }

    /*** clear ***/
    @Test
    public void testClear_resetsBothMapAndReadKeys() {
        Map<String, Integer> backing = new HashMap<>();
        backing.put("x", 1);
        TrackingMap<String, Integer> tm = new TrackingMap<>(backing);
        tm.get("x");
        assertFalse(tm.isEmpty());
        assertFalse(tm.keysUsed().isEmpty());

        tm.clear();
        assertTrue(tm.isEmpty());
        assertTrue(tm.keysUsed().isEmpty());
        assertTrue(tm.getWrappedMap().isEmpty());
    }

    /*** equals, hashCode, toString ***/
    @Test
    public void testEqualsHashCodeToString_delegateToWrappedMap() {
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 10);
        backing.put("b", 20);
        TrackingMap<String, Integer> tm = new TrackingMap<>(backing);

        // Equality with another map having same entries
        Map<String, Integer> other = new HashMap<>(backing);
        assertTrue(tm.equals(other));
        assertEquals(other.hashCode(), tm.hashCode());

        // toString should match the wrapped map's toString
        assertEquals(backing.toString(), tm.toString());
    }

    /*** containsValue, values, keySet, entrySet ***/
    @Test
    public void testDelegatedReadOnlyOperations() {
        Map<String, String> backing = new HashMap<>();
        backing.put("k", "v");
        TrackingMap<String, String> tm = new TrackingMap<>(backing);

        assertTrue(tm.containsValue("v"));
        assertFalse(tm.containsValue("missing"));

        Collection<String> values = tm.values();
        assertEquals(1, values.size());
        assertTrue(values.contains("v"));

        Set<String> keys = tm.keySet();
        assertEquals(1, keys.size());
        assertTrue(keys.contains("k"));

        Set<Map.Entry<String, String>> entries = tm.entrySet();
        assertEquals(1, entries.size());
        Map.Entry<String, String> entry = entries.iterator().next();
        assertEquals("k", entry.getKey());
        assertEquals("v", entry.getValue());
    }
}
