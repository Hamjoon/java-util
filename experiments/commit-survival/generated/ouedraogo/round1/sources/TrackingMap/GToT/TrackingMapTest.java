package com.cedarsoftware.util;

import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class TrackingMapTest {

    /* ---------------------------------------------------------------------- */
    /* 1. Constructor Tests                                                    */
    /* ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldThrowWhenMapIsNull() {
        new TrackingMap<>(null);
    }

    @Test
    public void constructorCreatesTrackingMapWithEmptyReadKeys() {
        Map<String, Integer> backing = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(backing);
        assertTrue(tm.keysUsed().isEmpty());
        assertSame(backing, tm.getWrappedMap());
    }

    /* ---------------------------------------------------------------------- */
    /* 2. Basic Map Operations                                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void putAndGetWorkAsExpected() {
        TrackingMap<String, String> tm = new TrackingMap<>(new HashMap<>());
        assertNull(tm.put("a", "alpha"));
        assertEquals("alpha", tm.get("a"));
        // readKeys should contain the key after get()
        assertTrue(tm.keysUsed().contains("a"));
    }

    @Test
    public void containsKeyRecordsReadKey() {
        TrackingMap<Integer, String> tm = new TrackingMap<>(new HashMap<>());
        tm.put(1, "one");
        assertTrue(tm.containsKey(1));
        assertTrue(tm.keysUsed().contains(1));
    }

    @Test
    public void removeDeletesEntryAndDoesNotMarkAsRead() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put("x", 10);
        tm.get("x"); // mark as read
        tm.remove("x"); // should also remove from readKeys
        assertFalse(tm.getWrappedMap().containsKey("x"));
        assertFalse(tm.keysUsed().contains("x"));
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
    public void clearEmptiesBothMapAndReadKeys() {
        TrackingMap<String, String> tm = new TrackingMap<>(new HashMap<>());
        tm.put("a", "A");
        tm.get("a");
        assertFalse(tm.isEmpty());
        assertFalse(tm.keysUsed().isEmpty());

        tm.clear();
        assertTrue(tm.isEmpty());
        assertTrue(tm.keysUsed().isEmpty());
    }

    @Test
    public void putAllCopiesAllEntries() {
        Map<String, Integer> source = new HashMap<>();
        source.put("one", 1);
        source.put("two", 2);

        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.putAll(source);
        assertEquals(2, tm.size());
        assertEquals(Integer.valueOf(1), tm.get("one"));
        assertEquals(Integer.valueOf(2), tm.get("two"));
    }

    @Test
    public void containsValueDelegatesToWrappedMap() {
        TrackingMap<String, String> tm = new TrackingMap<>(new HashMap<>());
        tm.put("k", "v");
        assertTrue(tm.containsValue("v"));
        assertFalse(tm.containsValue("missing"));
    }

    @Test
    public void valuesKeySetAndEntrySetReflectWrappedMap() {
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(backing);

        Collection<Integer> values = tm.values();
        Set<String> keys = tm.keySet();
        Set<Map.Entry<String, Integer>> entries = tm.entrySet();

        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList(1, 2)));

        assertEquals(2, keys.size());
        assertTrue(keys.containsAll(Arrays.asList("a", "b")));

        assertEquals(2, entries.size());
        for (Map.Entry<String, Integer> e : entries) {
            assertEquals(backing.get(e.getKey()), e.getValue());
        }
    }

    @Test
    public void equalsAndHashCodeDelegateToWrappedMap() {
        Map<String, Integer> map1 = new HashMap<>();
        map1.put("x", 10);
        Map<String, Integer> map2 = new HashMap<>(map1);

        TrackingMap<String, Integer> tm1 = new TrackingMap<>(map1);
        TrackingMap<String, Integer> tm2 = new TrackingMap<>(map2);

        assertTrue(tm1.equals(tm2));
        assertEquals(tm1.hashCode(), tm2.hashCode());

        // compare with plain map
        assertTrue(tm1.equals(map1));
        assertFalse(tm1.equals("not a map"));
    }

    @Test
    public void toStringMatchesWrappedMapToString() {
        Map<String, String> backing = new LinkedHashMap<>();
        backing.put("first", "1");
        backing.put("second", "2");
        TrackingMap<String, String> tm = new TrackingMap<>(backing);
        assertEquals(backing.toString(), tm.toString());
    }

    /* ---------------------------------------------------------------------- */
    /* 3. Tracking Specific Behaviour                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void expungeUnusedRemovesUnaccessedEntries() {
        Map<String, Integer> backing = new HashMap<>();
        backing.put("keep", 1);
        backing.put("remove", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(backing);

        // Access only "keep"
        tm.get("keep");
        // Before expunge, both entries exist
        assertEquals(2, tm.size());

        tm.expungeUnused();
        // Only the accessed key remains
        assertEquals(1, tm.size());
        assertTrue(tm.containsKey("keep"));
        assertFalse(tm.containsKey("remove"));
    }

    @Test
    public void expungeUnusedWhenAllKeysReadLeavesMapIntact() {
        TrackingMap<String, String> tm = new TrackingMap<>(new HashMap<>());
        tm.put("a", "A");
        tm.put("b", "B");
        tm.get("a");
        tm.get("b");
        tm.expungeUnused();
        assertEquals(2, tm.size());
    }

    @Test
    public void informAdditionalUsageWithCollectionAddsKeys() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put("x", 1);
        tm.put("y", 2);

        List<String> extra = Arrays.asList("z", "w");
        tm.informAdditionalUsage(extra);
        // The extra keys are now considered used even though they are not present in the map
        assertTrue(tm.keysUsed().containsAll(extra));
    }

    @Test(expected = NullPointerException.class)
    public void informAdditionalUsageWithNullCollectionThrowsNPE() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.informAdditionalUsage((Collection<String>) null);
    }

    @Test
    public void informAdditionalUsageWithAnotherTrackingMapMergesReadKeys() {
        TrackingMap<String, Integer> tm1 = new TrackingMap<>(new HashMap<>());
        TrackingMap<String, Integer> tm2 = new TrackingMap<>(new HashMap<>());

        tm1.put("a", 1);
        tm2.put("b", 2);

        // Access keys to record them
        tm1.get("a");
        tm2.get("b");

        tm1.informAdditionalUsage(tm2);
        assertTrue(tm1.keysUsed().containsAll(Arrays.asList("a", "b")));
    }

    @Test
    public void keysUsedReturnsLiveReference() {
        TrackingMap<String, String> tm = new TrackingMap<>(new HashMap<>());
        tm.put("k1", "v1");
        tm.get("k1");

        Set<String> keys = tm.keysUsed();
        assertTrue(keys.contains("k1"));

        // Modifying the returned set should affect the internal tracking set
        keys.remove("k1");
        assertFalse(tm.keysUsed().contains("k1"));
    }

    @Test
    public void getWrappedMapReturnsOriginalMapReference() {
        Map<String, Integer> backing = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(backing);
        assertSame(backing, tm.getWrappedMap());

        // Mutating the original map should be reflected in the TrackingMap
        backing.put("new", 99);
        assertEquals(Integer.valueOf(99), tm.get("new"));
    }

    /* ---------------------------------------------------------------------- */
    /* 4. Edge Cases for Standard Map Methods                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getWithNonExistingKeyReturnsNullAndRecordsRead() {
        TrackingMap<String, String> tm = new TrackingMap<>(new HashMap<>());
        assertNull(tm.get("missing"));
        assertTrue(tm.keysUsed().contains("missing"));
    }

    @Test
    public void containsKeyWithNullKeyWorksAccordingToWrappedMap() {
        Map<String, String> backing = new HashMap<>();
        backing.put(null, "nullValue");
        TrackingMap<String, String> tm = new TrackingMap<>(backing);
        assertTrue(tm.containsKey(null));
        assertTrue(tm.keysUsed().contains(null));
    }

    @Test
    public void removeWithNullKeyDoesNotThrowAndReturnsNullIfAbsent() {
        TrackingMap<String, String> tm = new TrackingMap<>(new HashMap<>());
        assertNull(tm.remove(null));
        // Ensure readKeys does not contain the null key after removal attempt
        assertFalse(tm.keysUsed().contains(null));
    }

    @Test
    public void putNullKeyAndNullValueAllowedByUnderlyingMap() {
        TrackingMap<String, String> tm = new TrackingMap<>(new HashMap<>());
        tm.put(null, null);
        assertTrue(tm.containsKey(null));
        assertNull(tm.get(null));
    }
}
