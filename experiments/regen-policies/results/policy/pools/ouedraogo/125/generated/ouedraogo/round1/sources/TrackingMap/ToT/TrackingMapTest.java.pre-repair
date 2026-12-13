package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class TrackingMapTest {

    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldRejectNullMap() {
        new TrackingMap<>(null);
    }

    @Test
    public void putShouldStoreAndRetrieveValues() {
        Map<String, Integer> base = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        assertNull(tm.put("a", 1));
        assertEquals(Integer.valueOf(1), tm.get("a"));
        assertEquals(Integer.valueOf(1), tm.put("a", 2));
        assertEquals(Integer.valueOf(2), tm.get("a"));
    }

    @Test
    public void getShouldMarkKeyAsAccessed() {
        Map<String, String> base = new HashMap<>();
        base.put("x", "value");
        TrackingMap<String, String> tm = new TrackingMap<>(base);

        assertEquals("value", tm.get("x"));
        assertTrue(tm.keysUsed().contains("x"));
    }

    @Test
    public void getWithNullKeyShouldMarkNullAsAccessed() {
        Map<String, String> base = new HashMap<>();
        base.put(null, "nullValue");
        TrackingMap<String, String> tm = new TrackingMap<>(base);

        assertEquals("nullValue", tm.get(null));
        assertTrue(tm.keysUsed().contains(null));
    }

    @Test
    public void containsKeyShouldMarkKeyAsAccessed() {
        Map<Integer, String> base = new HashMap<>();
        base.put(10, "ten");
        TrackingMap<Integer, String> tm = new TrackingMap<>(base);

        assertTrue(tm.containsKey(10));
        assertTrue(tm.keysUsed().contains(10));
    }

    @Test
    public void removeShouldDeleteEntryAndAccessRecord() {
        Map<String, String> base = new HashMap<>();
        base.put("k", "v");
        TrackingMap<String, String> tm = new TrackingMap<>(base);

        // mark as accessed first
        tm.get("k");
        assertTrue(tm.keysUsed().contains("k"));

        // now remove
        assertEquals("v", tm.remove("k"));
        assertFalse(tm.containsKey("k"));
        assertFalse(tm.keysUsed().contains("k"));
        assertTrue(tm.isEmpty());
    }

    @Test
    public void putAllShouldAddAllMappings() {
        Map<String, Integer> base = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        Map<String, Integer> toAdd = new HashMap<>();
        toAdd.put("a", 1);
        toAdd.put("b", 2);
        tm.putAll(toAdd);

        assertEquals(2, tm.size());
        assertEquals(Integer.valueOf(1), tm.get("a"));
        assertEquals(Integer.valueOf(2), tm.get("b"));
    }

    @Test
    public void sizeAndIsEmptyReflectUnderlyingMap() {
        TrackingMap<String, String> tm = new TrackingMap<>(new HashMap<>());

        assertTrue(tm.isEmpty());
        assertEquals(0, tm.size());

        tm.put("k", "v");
        assertFalse(tm.isEmpty());
        assertEquals(1, tm.size());
    }

    @Test
    public void equalsAndHashCodeDelegateToWrappedMap() {
        Map<String, Integer> map1 = new HashMap<>();
        map1.put("x", 10);
        TrackingMap<String, Integer> tm1 = new TrackingMap<>(map1);

        Map<String, Integer> map2 = new HashMap<>();
        map2.put("x", 10);
        TrackingMap<String, Integer> tm2 = new TrackingMap<>(map2);

        assertTrue(tm1.equals(tm2));
        assertEquals(tm1.hashCode(), tm2.hashCode());

        // different content
        tm2.put("y", 20);
        assertFalse(tm1.equals(tm2));
    }

    @Test
    public void toStringShouldMirrorWrappedMap() {
        Map<String, String> base = new HashMap<>();
        base.put("a", "A");
        base.put("b", "B");
        TrackingMap<String, String> tm = new TrackingMap<>(base);

        // HashMap's toString order is not guaranteed, so compare as Sets
        String s = tm.toString();
        assertThat(s, containsString("a=A"));
        assertThat(s, containsString("b=B"));
        assertTrue(s.startsWith("{") && s.endsWith("}"));
    }

    @Test
    public void clearShouldEmptyBothMapAndReadKeys() {
        Map<String, Integer> base = new HashMap<>();
        base.put("k1", 1);
        base.put("k2", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        tm.get("k1");
        tm.containsKey("k2");
        assertEquals(2, tm.keysUsed().size());

        tm.clear();
        assertTrue(tm.isEmpty());
        assertTrue(tm.keysUsed().isEmpty());
    }

    @Test
    public void containsValueDelegatesToWrappedMap() {
        Map<String, String> base = new HashMap<>();
        base.put("one", "1");
        TrackingMap<String, String> tm = new TrackingMap<>(base);

        assertTrue(tm.containsValue("1"));
        assertFalse(tm.containsValue("2"));
    }

    @Test
    public void valuesKeySetAndEntrySetReflectWrappedMap() {
        Map<String, Integer> base = new HashMap<>();
        base.put("a", 1);
        base.put("b", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        Collection<Integer> values = tm.values();
        Set<String> keys = tm.keySet();
        Set<Map.Entry<String, Integer>> entries = tm.entrySet();

        assertThat(values, containsInAnyOrder(1, 2));
        assertThat(keys, containsInAnyOrder("a", "b"));
        assertThat(entries, hasSize(2));
        for (Map.Entry<String, Integer> e : entries) {
            assertEquals(base.get(e.getKey()), e.getValue());
        }
    }

    @Test
    public void expungeUnusedShouldRemoveOnlyUnaccessedEntries() {
        Map<String, Integer> base = new HashMap<>();
        base.put("keep1", 1);
        base.put("keep2", 2);
        base.put("removeMe", 3);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        // Access only keep1 and keep2
        tm.get("keep1");
        tm.containsKey("keep2");

        tm.expungeUnused();

        assertEquals(2, tm.size());
        assertTrue(tm.containsKey("keep1"));
        assertTrue(tm.containsKey("keep2"));
        assertFalse(tm.containsKey("removeMe"));
        assertThat(tm.keySet(), containsInAnyOrder("keep1", "keep2"));
    }

    @Test
    public void informAdditionalUsageWithCollectionAddsKeysToReadSet() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put("a", 1);
        tm.put("b", 2);

        Collection<String> extra = Arrays.asList("c", "d");
        tm.informAdditionalUsage(extra);

        assertTrue(tm.keysUsed().containsAll(extra));
    }

    @Test
    public void informAdditionalUsageWithTrackingMapMergesReadKeys() {
        TrackingMap<String, Integer> tm1 = new TrackingMap<>(new HashMap<>());
        tm1.put("x", 10);
        tm1.put("y", 20);
        tm1.get("x"); // mark x

        TrackingMap<String, Integer> tm2 = new TrackingMap<>(new HashMap<>());
        tm2.put("z", 30);
        tm2.containsKey("z"); // mark z

        tm1.informAdditionalUsage(tm2);

        // tm1 should now know about x and z (y was never accessed)
        assertTrue(tm1.keysUsed().contains("x"));
        assertTrue(tm1.keysUsed().contains("z"));
        assertFalse(tm1.keysUsed().contains("y"));
    }

    @Test
    public void getWrappedMapReturnsOriginalReference() {
        Map<String, String> original = new LinkedHashMap<>();
        original.put("k", "v");
        TrackingMap<String, String> tm = new TrackingMap<>(original);

        assertSame(original, tm.getWrappedMap());
    }
}
