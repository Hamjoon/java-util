package com.cedarsoftware.util;

import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class TrackingMapTest {

    /*** 1.  Constructor & basic validation ***/
    @Test(expected = IllegalArgumentException.class)
    public void constructor_nullMap_throwsIllegalArgumentException() {
        new TrackingMap<>(null);
    }

    @Test
    public void constructor_validMap_initialStateIsEmpty() {
        Map<String, Integer> backing = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(backing);
        assertTrue(tm.isEmpty());
        assertEquals(0, tm.size());
        assertTrue(tm.keysUsed().isEmpty());
        assertTrue(tm.getWrappedMap().isEmpty());
    }

    /*** 2.  put / get ***/
    @Test
    public void put_and_get_workAsExpected_and_trackKey() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        assertNull(tm.put("a", 1));           // first insertion returns null
        assertEquals(Integer.valueOf(1), tm.get("a"));
        assertTrue(tm.keysUsed().contains("a"));
        // overwrite existing key
        assertEquals(Integer.valueOf(1), tm.put("a", 2));
        assertEquals(Integer.valueOf(2), tm.get("a"));
    }

    @Test
    public void get_withNullKey_returnsNull_and_tracksNullKey() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put(null, 99);
        assertEquals(Integer.valueOf(99), tm.get(null));
        assertTrue(tm.keysUsed().contains(null));
    }

    @Test(expected = ClassCastException.class)
    public void get_withWrongKeyType_throwsClassCastException() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.get(123); // Integer not assignable to String
    }

    /*** 3.  containsKey ***/
    @Test
    public void containsKey_tracksKey_whenPresent() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put("x", 10);
        assertTrue(tm.containsKey("x"));
        assertTrue(tm.keysUsed().contains("x"));
    }

    @Test
    public void containsKey_tracksKey_whenAbsent() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        assertFalse(tm.containsKey("missing"));
        assertTrue(tm.keysUsed().contains("missing"));
    }

    @Test(expected = ClassCastException.class)
    public void containsKey_wrongKeyType_throwsClassCastException() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.containsKey(45);
    }

    /*** 4.  remove ***/
    @Test
    public void remove_deletesEntry_and_cleansReadKeys() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put("k", 5);
        tm.get("k");                     // mark as read
        assertEquals(Integer.valueOf(5), tm.remove("k"));
        assertFalse(tm.containsKey("k"));
        assertFalse(tm.keysUsed().contains("k"));
    }

    @Test
    public void remove_nonExistingKey_returnsNull_andDoesNotThrow() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        assertNull(tm.remove("nope"));
    }

    /*** 5.  putAll ***/
    @Test(expected = NullPointerException.class)
    public void putAll_nullArgument_throwsNullPointerException() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.putAll(null);
    }

    @Test
    public void putAll_copiesAllEntries() {
        Map<String, Integer> src = new HashMap<>();
        src.put("a", 1);
        src.put("b", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.putAll(src);
        assertEquals(Integer.valueOf(1), tm.get("a"));
        assertEquals(Integer.valueOf(2), tm.get("b"));
        // putAll does NOT mark keys as read
        assertFalse(tm.keysUsed().contains("a"));
        assertFalse(tm.keysUsed().contains("b"));
    }

    /*** 6.  expungeUnused ***/
    @Test
    public void expungeUnused_removesOnlyUnaccessedEntries() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put("used", 1);
        tm.put("unused", 2);
        tm.get("used"); // mark as used
        tm.expungeUnused();
        assertTrue(tm.containsKey("used"));
        assertFalse(tm.containsKey("unused"));
        // keysUsed still contains both because "unused" was never accessed
        assertTrue(tm.keysUsed().contains("used"));
        assertTrue(tm.keysUsed().contains("unused"));
    }

    /*** 7.  informAdditionalUsage(Collection) ***/
    @Test
    public void informAdditionalUsage_collection_addsKeysToReadSet() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put("a", 1);
        tm.put("b", 2);
        Collection<String> extra = Arrays.asList("b", "c");
        tm.informAdditionalUsage(extra);
        Set<String> used = tm.keysUsed();
        assertTrue(used.containsAll(Arrays.asList("a", "b", "c"))); // "a" from map, "b" from extra, "c" not in map
    }

    @Test
    public void informAdditionalUsage_collection_emptyDoesNotChangeReadKeys() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put("x", 10);
        tm.get("x");
        Set<String> before = new HashSet<>(tm.keysUsed());
        tm.informAdditionalUsage(Collections.emptyList());
        assertEquals(before, tm.keysUsed());
    }

    /*** 8.  informAdditionalUsage(TrackingMap) ***/
    @Test
    public void informAdditionalUsage_trackingMap_mergesReadKeys() {
        TrackingMap<String, Integer> tm1 = new TrackingMap<>(new HashMap<>());
        TrackingMap<String, Integer> tm2 = new TrackingMap<>(new HashMap<>());
        tm1.put("a", 1);
        tm2.put("b", 2);
        tm1.get("a"); // mark a
        tm2.get("b"); // mark b
        tm1.informAdditionalUsage(tm2);
        Set<String> used = tm1.keysUsed();
        assertTrue(used.containsAll(Arrays.asList("a", "b")));
    }

    @Test(expected = NullPointerException.class)
    public void informAdditionalUsage_trackingMap_nullArgument_throwsNPE() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.informAdditionalUsage((TrackingMap<String,Integer>) null);
    }

    /*** 9.  clear ***/
    @Test
    public void clear_emptiesMapAndReadKeys() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put("x", 1);
        tm.get("x");
        tm.clear();
        assertTrue(tm.isEmpty());
        assertTrue(tm.keysUsed().isEmpty());
    }

    /*** 10.  size / isEmpty ***/
    @Test
    public void size_and_isEmpty_reflectBackingMap() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        assertEquals(0, tm.size());
        assertTrue(tm.isEmpty());
        tm.put("p", 7);
        assertEquals(1, tm.size());
        assertFalse(tm.isEmpty());
    }

    /*** 11.  equals & hashCode ***/
    @Test
    public void equals_and_hashCode_delegateToBackingMap() {
        Map<String, Integer> map1 = new HashMap<>();
        map1.put("k", 3);
        Map<String, Integer> map2 = new HashMap<>();
        map2.put("k", 3);
        TrackingMap<String, Integer> tm1 = new TrackingMap<>(map1);
        TrackingMap<String, Integer> tm2 = new TrackingMap<>(map2);
        assertTrue(tm1.equals(tm2));
        assertEquals(tm1.hashCode(), tm2.hashCode());
        // Different content
        tm2.put("other", 9);
        assertFalse(tm1.equals(tm2));
    }

    /*** 12.  toString ***/
    @Test
    public void toString_matchesBackingMapToString() {
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 1);
        TrackingMap<String, Integer> tm = new TrackingMap<>(backing);
        assertEquals(backing.toString(), tm.toString());
    }

    /*** 13.  collection views ***/
    @Test
    public void keySet_values_entrySet_reflectBackingMap() {
        Map<String, Integer> backing = new HashMap<>();
        backing.put("k1", 10);
        backing.put("k2", 20);
        TrackingMap<String, Integer> tm = new TrackingMap<>(backing);

        Set<String> keys = tm.keySet();
        Collection<Integer> values = tm.values();
        Set<Map.Entry<String, Integer>> entries = tm.entrySet();

        assertEquals(new HashSet<>(Arrays.asList("k1", "k2")), keys);
        assertTrue(values.containsAll(Arrays.asList(10, 20)));
        assertEquals(2, entries.size());
        for (Map.Entry<String, Integer> e : entries) {
            assertEquals(backing.get(e.getKey()), e.getValue());
        }
    }

    /*** 14.  keysUsed accessor ***/
    @Test
    public void keysUsed_returnsLiveSetOfReadKeys() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put("alpha", 1);
        tm.get("alpha");
        Set<String> used = tm.keysUsed();
        assertTrue(used.contains("alpha"));
        // Mutating the returned set should affect internal readKeys (as per Set contract)
        used.remove("alpha");
        assertFalse(tm.keysUsed().contains("alpha"));
    }

    /*** 15.  getWrappedMap accessor ***/
    @Test
    public void getWrappedMap_returnsOriginalBackingMapReference() {
        Map<String, Integer> backing = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(backing);
        assertSame(backing, tm.getWrappedMap());
        // Mutate via wrapped map and see changes reflected
        backing.put("z", 99);
        assertEquals(Integer.valueOf(99), tm.get("z"));
    }
}
