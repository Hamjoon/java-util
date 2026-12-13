package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TrackingMapTest {

    private TrackingMap<String, Integer> createSampleMap() {
        Map<String, Integer> backing = new HashMap<>();
        backing.put("one", 1);
        backing.put("two", 2);
        backing.put("three", 3);
        return new TrackingMap<>(backing);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsNullMap() {
        new TrackingMap<>(null);
    }

    @Test
    public void getAddsKeyToReadKeysEvenWhenValueIsNull() {
        TrackingMap<String, Integer> tm = createSampleMap();

        // key not present
        assertNull(tm.get("missing"));
        assertTrue(tm.keysUsed().contains("missing"));

        // key present
        assertEquals(Integer.valueOf(2), tm.get("two"));
        assertTrue(tm.keysUsed().contains("two"));
    }

    @Test
    public void containsKeyAddsKeyToReadKeys() {
        TrackingMap<String, Integer> tm = createSampleMap();

        assertTrue(tm.containsKey("one"));
        assertTrue(tm.keysUsed().contains("one"));

        // non‑existing key still recorded
        assertFalse(tm.containsKey("absent"));
        assertTrue(tm.keysUsed().contains("absent"));
    }

    @Test
    public void putAndPutAllModifyUnderlyingMap() {
        TrackingMap<String, Integer> tm = createSampleMap();

        tm.put("four", 4);
        assertEquals(Integer.valueOf(4), tm.getWrappedMap().get("four"));

        Map<String, Integer> extra = new HashMap<>();
        extra.put("five", 5);
        extra.put("six", 6);
        tm.putAll(extra);
        assertEquals(Integer.valueOf(5), tm.getWrappedMap().get("five"));
        assertEquals(Integer.valueOf(6), tm.getWrappedMap().get("six"));
    }

    @Test
    public void removeDeletesKeyFromMapAndReadKeys() {
        TrackingMap<String, Integer> tm = createSampleMap();

        // read a key first, then remove it
        tm.get("three");
        assertTrue(tm.keysUsed().contains("three"));
        tm.remove("three");
        assertFalse(tm.getWrappedMap().containsKey("three"));
        assertFalse(tm.keysUsed().contains("three"));
    }

    @Test
    public void expungeUnusedKeepsOnlyReadKeys() {
        TrackingMap<String, Integer> tm = createSampleMap();

        // Access only "one" and "two"
        tm.get("one");
        tm.containsKey("two");

        // Before expunge, all three entries exist
        assertEquals(3, tm.size());

        tm.expungeUnused();

        // "three" was never read, should be removed
        assertEquals(2, tm.size());
        assertTrue(tm.getWrappedMap().containsKey("one"));
        assertTrue(tm.getWrappedMap().containsKey("two"));
        assertFalse(tm.getWrappedMap().containsKey("three"));
    }

    @Test
    public void informAdditionalUsageWithCollectionAddsKeys() {
        TrackingMap<String, Integer> tm = createSampleMap();

        Collection<String> extraKeys = Arrays.asList("alpha", "beta");
        tm.informAdditionalUsage(extraKeys);

        assertTrue(tm.keysUsed().containsAll(extraKeys));
        // underlying map should stay unchanged
        assertEquals(3, tm.size());
    }

    @Test
    public void informAdditionalUsageWithTrackingMapMergesReadKeys() {
        TrackingMap<String, Integer> tm1 = createSampleMap();
        TrackingMap<String, Integer> tm2 = createSampleMap();

        // tm2 reads "one" and also a non‑existing key "ghost"
        tm2.get("one");
        tm2.get("ghost");

        tm1.informAdditionalUsage(tm2);

        assertTrue(tm1.keysUsed().contains("one"));
        assertTrue(tm1.keysUsed().contains("ghost"));
    }

    @Test
    public void clearEmptiesBothMapAndReadKeys() {
        TrackingMap<String, Integer> tm = createSampleMap();

        tm.get("one");
        tm.get("two");
        assertFalse(tm.keysUsed().isEmpty());

        tm.clear();
        assertTrue(tm.isEmpty());
        assertTrue(tm.keysUsed().isEmpty());
        assertTrue(tm.getWrappedMap().isEmpty());
    }

    @Test
    public void containsValueDelegatesToWrappedMap() {
        TrackingMap<String, Integer> tm = createSampleMap();

        assertTrue(tm.containsValue(2));
        assertFalse(tm.containsValue(99));
    }

    @Test
    public void valuesKeySetAndEntrySetReflectUnderlyingMap() {
        TrackingMap<String, Integer> tm = createSampleMap();

        Collection<Integer> values = tm.values();
        Set<String> keys = tm.keySet();
        Set<Map.Entry<String, Integer>> entries = tm.entrySet();

        assertThat(values, containsInAnyOrder(1, 2, 3));
        assertThat(keys, containsInAnyOrder("one", "two", "three"));
        assertThat(entries, hasSize(3));
        for (Map.Entry<String, Integer> e : entries) {
            assertEquals(e.getValue(), tm.getWrappedMap().get(e.getKey()));
        }
    }

    @Test
    public void sizeAndIsEmptyReflectWrappedMap() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        assertTrue(tm.isEmpty());
        assertEquals(0, tm.size());

        tm.put("a", 10);
        assertFalse(tm.isEmpty());
        assertEquals(1, tm.size());
    }

    @Test
    public void equalsAndHashCodeDelegateToWrappedMap() {
        Map<String, Integer> mapA = new HashMap<>();
        mapA.put("x", 100);
        mapA.put("y", 200);

        TrackingMap<String, Integer> tm = new TrackingMap<>(mapA);
        Map<String, Integer> mapB = new HashMap<>(mapA);

        assertTrue(tm.equals(mapB));
        assertEquals(mapB.hashCode(), tm.hashCode());

        // Different map should not be equal
        mapB.put("z", 300);
        assertFalse(tm.equals(mapB));
    }

    @Test
    public void toStringMatchesWrappedMapToString() {
        TrackingMap<String, Integer> tm = createSampleMap();
        assertEquals(tm.getWrappedMap().toString(), tm.toString());
    }

    @Test
    public void getWrappedMapReturnsOriginalReference() {
        Map<String, Integer> backing = new HashMap<>();
        backing.put("k", 42);
        TrackingMap<String, Integer> tm = new TrackingMap<>(backing);

        assertSame(backing, tm.getWrappedMap());
    }

    @Test
    public void keysUsedIsMutableAndReflectsAllReadOperations() {
        TrackingMap<String, Integer> tm = createSampleMap();

        tm.get("one");
        tm.containsKey("two");
        tm.get("absent");

        Set<String> used = tm.keysUsed();
        assertThat(used, containsInAnyOrder("one", "two", "absent"));
        // Mutate the returned set should affect internal tracking (as it is the actual set)
        used.remove("absent");
        assertFalse(tm.keysUsed().contains("absent"));
    }

    @Test
    public void removeDoesNotThrowWhenKeyWasNeverRead() {
        TrackingMap<String, Integer> tm = createSampleMap();

        // remove a key that hasn't been added to readKeys yet
        Integer removed = tm.remove("two");
        assertEquals(Integer.valueOf(2), removed);
        // readKeys should not contain "two" after removal
        assertFalse(tm.keysUsed().contains("two"));
    }
}
