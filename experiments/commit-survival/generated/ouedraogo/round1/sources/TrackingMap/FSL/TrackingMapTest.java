package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;

public class TrackingMapTest {

    /* ---------- Constructor validation ---------- */
    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldRejectNullMap() {
        new TrackingMap<>(null);
    }

    @Test
    public void constructorCreatesEmptyTrackingMapWhenGivenEmptyMap() {
        Map<String, Integer> empty = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(empty);
        assertTrue(tm.isEmpty());
        assertEquals(0, tm.size());
        assertTrue(tm.keysUsed().isEmpty());
    }

    /* ---------- Basic Map delegation ---------- */
    @Test
    public void putAndGetDelegateToWrappedMap() {
        Map<String, String> backing = new HashMap<>();
        TrackingMap<String, String> tm = new TrackingMap<>(backing);

        assertNull(tm.put("a", "alpha"));
        assertEquals("alpha", tm.get("a"));
        assertEquals("alpha", backing.get("a"));
    }

    @Test
    public void containsKeyAndContainsValueDelegateCorrectly() {
        Map<Integer, String> backing = new HashMap<>();
        backing.put(1, "one");
        TrackingMap<Integer, String> tm = new TrackingMap<>(backing);

        assertTrue(tm.containsKey(1));
        assertTrue(tm.containsValue("one"));
        assertFalse(tm.containsKey(2));
        assertFalse(tm.containsValue("two"));
    }

    @Test
    public void sizeAndIsEmptyReflectWrappedMap() {
        Map<String, String> backing = new HashMap<>();
        TrackingMap<String, String> tm = new TrackingMap<>(backing);
        assertTrue(tm.isEmpty());
        assertEquals(0, tm.size());

        tm.put("k", "v");
        assertFalse(tm.isEmpty());
        assertEquals(1, tm.size());
    }

    @Test
    public void removeUpdatesBothMapAndReadKeys() {
        Map<String, String> backing = new HashMap<>();
        backing.put("x", "ex");
        backing.put("y", "why");
        TrackingMap<String, String> tm = new TrackingMap<>(backing);

        // Access both keys so they are recorded as read
        tm.get("x");
        tm.containsKey("y");

        assertTrue(tm.keysUsed().containsAll(Arrays.asList("x", "y")));

        // Remove one key
        tm.remove("x");
        assertNull(backing.get("x"));
        assertFalse(tm.keysUsed().contains("x"));
        assertTrue(tm.keysUsed().contains("y"));
    }

    @Test
    public void clearEmptiesBothMapAndReadKeys() {
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(backing);

        tm.get("a");
        tm.containsKey("b");
        assertFalse(tm.keysUsed().isEmpty());

        tm.clear();
        assertTrue(backing.isEmpty());
        assertTrue(tm.keysUsed().isEmpty());
        assertTrue(tm.isEmpty());
    }

    @Test
    public void equalsAndHashCodeDelegateToWrappedMap() {
        Map<String, String> map1 = new HashMap<>();
        map1.put("k1", "v1");
        map1.put("k2", "v2");

        Map<String, String> map2 = new HashMap<>(map1);
        TrackingMap<String, String> tm = new TrackingMap<>(map1);

        // Equality with another Map having same entries
        assertTrue(tm.equals(map2));
        assertEquals(map1.hashCode(), tm.hashCode());

        // Equality with another TrackingMap wrapping an equal map
        TrackingMap<String, String> tm2 = new TrackingMap<>(new HashMap<>(map1));
        assertTrue(tm.equals(tm2));
    }

    @Test
    public void toStringMatchesWrappedMapToString() {
        Map<Integer, String> backing = new HashMap<>();
        backing.put(1, "one");
        backing.put(2, "two");
        TrackingMap<Integer, String> tm = new TrackingMap<>(backing);
        assertEquals(backing.toString(), tm.toString());
    }

    @Test
    public void valuesKeySetAndEntrySetReflectWrappedMap() {
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 10);
        backing.put("b", 20);
        TrackingMap<String, Integer> tm = new TrackingMap<>(backing);

        Collection<Integer> values = tm.values();
        assertThat(values, containsInAnyOrder(10, 20));

        Set<String> keys = tm.keySet();
        assertThat(keys, containsInAnyOrder("a", "b"));

        Set<Map.Entry<String, Integer>> entries = tm.entrySet();
        assertEquals(2, entries.size());
        for (Map.Entry<String, Integer> e : entries) {
            assertEquals(backing.get(e.getKey()), e.getValue());
        }
    }

    /* ---------- Tracking behaviour ---------- */
    @Test
    public void getRecordsKeyEvenWhenValueIsNullOrAbsent() {
        Map<String, String> backing = new HashMap<>();
        backing.put("present", "yes");
        TrackingMap<String, String> tm = new TrackingMap<>(backing);

        // Key present
        assertEquals("yes", tm.get("present"));
        // Key absent returns null but should still be recorded
        assertNull(tm.get("absent"));

        Set<String> used = tm.keysUsed();
        assertTrue(used.containsAll(Arrays.asList("present", "absent")));
    }

    @Test
    public void containsKeyRecordsKeyEvenWhenResultIsFalse() {
        Map<String, Integer> backing = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(backing);

        assertFalse(tm.containsKey("missing"));
        assertTrue(tm.keysUsed().contains("missing"));
    }

    @Test
    public void expungeUnusedRemovesUnaccessedEntries() {
        Map<String, String> backing = new HashMap<>();
        backing.put("keep1", "v1");
        backing.put("keep2", "v2");
        backing.put("removeMe", "v3");
        TrackingMap<String, String> tm = new TrackingMap<>(backing);

        // Access only keep1 and keep2
        tm.get("keep1");
        tm.containsKey("keep2");

        // Before expunge, all three keys are present
        assertEquals(3, tm.size());

        tm.expungeUnused();

        // Only the accessed keys remain
        assertEquals(2, tm.size());
        assertTrue(tm.containsKey("keep1"));
        assertTrue(tm.containsKey("keep2"));
        assertFalse(tm.containsKey("removeMe"));
    }

    @Test
    public void informAdditionalUsageWithCollectionAddsKeysToReadSet() {
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(backing);

        List<String> extra = Arrays.asList("c", "d");
        tm.informAdditionalUsage(extra);

        Set<String> used = tm.keysUsed();
        assertThat(used, containsInAnyOrder("c", "d"));
    }

    @Test
    public void informAdditionalUsageWithAnotherTrackingMapMergesReadKeys() {
        Map<String, String> mapA = new HashMap<>();
        mapA.put("x", "X");
        mapA.put("y", "Y");
        TrackingMap<String, String> tmA = new TrackingMap<>(mapA);
        tmA.get("x"); // record "x"

        Map<String, String> mapB = new HashMap<>();
        mapB.put("y", "Y");
        mapB.put("z", "Z");
        TrackingMap<String, String> tmB = new TrackingMap<>(mapB);
        tmB.get("z"); // record "z"

        // Merge tmB's read keys into tmA
        tmA.informAdditionalUsage(tmB);

        Set<String> used = tmA.keysUsed();
        // tmA should now contain its own "x" plus "z" from tmB
        assertThat(used, containsInAnyOrder("x", "z"));
    }

    @Test
    public void getWrappedMapReturnsOriginalMapReference() {
        Map<String, Integer> original = new HashMap<>();
        original.put("one", 1);
        TrackingMap<String, Integer> tm = new TrackingMap<>(original);
        assertSame(original, tm.getWrappedMap());

        // Mutating through the wrapped map is reflected in TrackingMap
        tm.getWrappedMap().put("two", 2);
        assertEquals(Integer.valueOf(2), tm.get("two"));
    }

    /* ---------- Edge cases for expungeUnused with no reads ---------- */
    @Test
    public void expungeUnusedWithNoRecordedReadsClearsAllEntries() {
        Map<String, String> backing = new HashMap<>();
        backing.put("a", "A");
        backing.put("b", "B");
        TrackingMap<String, String> tm = new TrackingMap<>(backing);

        // No get/containsKey calls
        tm.expungeUnused();
        assertTrue(tm.isEmpty());
    }

    /* ---------- Ensure readKeys is independent from underlying map modifications ---------- */
    @Test
    public void removingKeyDirectlyFromWrappedMapDoesNotAffectReadKeys() {
        Map<String, String> backing = new HashMap<>();
        backing.put("k", "v");
        TrackingMap<String, String> tm = new TrackingMap<>(backing);

        tm.get("k"); // record usage
        assertTrue(tm.keysUsed().contains("k"));

        // Remove directly from underlying map
        backing.remove("k");
        assertFalse(tm.containsKey("k")); // now false, but readKeys still contains "k"
        assertTrue(tm.keysUsed().contains("k"));
    }
}
