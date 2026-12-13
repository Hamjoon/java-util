package com.cedarsoftware.util;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class TrackingMapTest {

    /* ---------- Constructor ---------- */
    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldThrowWhenNullMapProvided() {
        new TrackingMap<>(null);
    }

    @Test
    public void constructorShouldWrapGivenMap() {
        Map<String, Integer> base = new HashMap<>();
        base.put("one", 1);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);
        assertEquals(base, tm.getWrappedMap());
        assertEquals(1, tm.size());
    }

    /* ---------- get() ---------- */
    @Test
    public void getShouldReturnValueAndMarkKeyAsUsed() {
        Map<String, Integer> base = new HashMap<>();
        base.put("a", 10);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        assertEquals(Integer.valueOf(10), tm.get("a"));
        assertTrue(tm.keysUsed().contains("a"));
    }

    @Test
    public void getWithMissingKeyReturnsNullAndMarksKey() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        assertNull(tm.get("missing"));
        assertTrue(tm.keysUsed().contains("missing"));
    }

    @Test
    public void getWithNullKeyWorksAndIsTracked() {
        Map<String, Integer> base = new HashMap<>();
        base.put(null, 99);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        assertEquals(Integer.valueOf(99), tm.get(null));
        assertTrue(tm.keysUsed().contains(null));
    }

    /* ---------- containsKey() ---------- */
    @Test
    public void containsKeyShouldReturnTrueAndMarkKey() {
        Map<String, Integer> base = new HashMap<>();
        base.put("x", 5);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        assertTrue(tm.containsKey("x"));
        assertTrue(tm.keysUsed().contains("x"));
    }

    @Test
    public void containsKeyWithAbsentKeyReturnsFalseButMarksKey() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        assertFalse(tm.containsKey("no"));
        assertTrue(tm.keysUsed().contains("no"));
    }

    /* ---------- put() ---------- */
    @Test
    public void putShouldAddEntryAndNotAffectReadKeys() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put("k", 42);
        assertEquals(Integer.valueOf(42), tm.getWrappedMap().get("k"));
        assertFalse(tm.keysUsed().contains("k"));
    }

    @Test
    public void putShouldReturnPreviousValue() {
        Map<String, Integer> base = new HashMap<>();
        base.put("p", 1);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);
        Integer prev = tm.put("p", 2);
        assertEquals(Integer.valueOf(1), prev);
        assertEquals(Integer.valueOf(2), tm.getWrappedMap().get("p"));
    }

    /* ---------- putAll() ---------- */
    @Test
    public void putAllShouldAddAllEntries() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        Map<String, Integer> toAdd = new HashMap<>();
        toAdd.put("a", 1);
        toAdd.put("b", 2);
        tm.putAll(toAdd);
        assertEquals(2, tm.size());
        assertEquals(Integer.valueOf(1), tm.get("a"));
        assertEquals(Integer.valueOf(2), tm.get("b"));
    }

    @Test(expected = NullPointerException.class)
    public void putAllShouldThrowWhenNullArgument() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.putAll(null);
    }

    /* ---------- remove() ---------- */
    @Test
    public void removeShouldDeleteEntryAndClearFromReadKeys() {
        Map<String, Integer> base = new HashMap<>();
        base.put("del", 7);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);
        tm.get("del"); // mark as read
        assertTrue(tm.keysUsed().contains("del"));
        Integer removed = tm.remove("del");
        assertEquals(Integer.valueOf(7), removed);
        assertFalse(tm.getWrappedMap().containsKey("del"));
        assertFalse(tm.keysUsed().contains("del"));
    }

    @Test
    public void removeNonExistingKeyReturnsNullAndDoesNotAffectReadKeys() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        assertNull(tm.remove("nothing"));
        assertFalse(tm.keysUsed().contains("nothing"));
    }

    /* ---------- size() & isEmpty() ---------- */
    @Test
    public void sizeAndIsEmptyReflectUnderlyingMap() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        assertTrue(tm.isEmpty());
        assertEquals(0, tm.size());

        tm.put("x", 1);
        assertFalse(tm.isEmpty());
        assertEquals(1, tm.size());
    }

    /* ---------- equals() & hashCode() ---------- */
    @Test
    public void equalsShouldCompareUnderlyingMaps() {
        Map<String, Integer> map1 = new HashMap<>();
        map1.put("a", 1);
        Map<String, Integer> map2 = new HashMap<>();
        map2.put("a", 1);
        TrackingMap<String, Integer> tm1 = new TrackingMap<>(map1);
        TrackingMap<String, Integer> tm2 = new TrackingMap<>(map2);
        assertTrue(tm1.equals(tm2));
        assertEquals(tm1.hashCode(), tm2.hashCode());
    }

    @Test
    public void equalsShouldReturnFalseForDifferentContent() {
        TrackingMap<String, Integer> tm1 = new TrackingMap<>(new HashMap<>());
        tm1.put("a", 1);
        TrackingMap<String, Integer> tm2 = new TrackingMap<>(new HashMap<>());
        tm2.put("a", 2);
        assertFalse(tm1.equals(tm2));
    }

    @Test
    public void equalsShouldReturnFalseForNonMapObject() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        assertFalse(tm.equals("not a map"));
    }

    /* ---------- toString() ---------- */
    @Test
    public void toStringShouldDelegateToWrappedMap() {
        Map<String, Integer> base = new HashMap<>();
        base.put("z", 99);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);
        assertEquals(base.toString(), tm.toString());
    }

    /* ---------- clear() ---------- */
    @Test
    public void clearShouldEmptyMapAndReadKeys() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put("a", 1);
        tm.get("a");
        tm.clear();
        assertTrue(tm.isEmpty());
        assertTrue(tm.keysUsed().isEmpty());
    }

    /* ---------- containsValue() ---------- */
    @Test
    public void containsValueShouldDelegateCorrectly() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put("k", 5);
        assertTrue(tm.containsValue(5));
        assertFalse(tm.containsValue(6));
    }

    /* ---------- values(), keySet(), entrySet() ---------- */
    @Test
    public void collectionViewsShouldReflectUnderlyingMap() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put("x", 10);
        tm.put("y", 20);

        Collection<Integer> values = tm.values();
        assertTrue(values.containsAll(Arrays.asList(10, 20)));

        Set<String> keys = tm.keySet();
        assertTrue(keys.containsAll(Arrays.asList("x", "y")));

        Set<Map.Entry<String, Integer>> entries = tm.entrySet();
        for (Map.Entry<String, Integer> e : entries) {
            if (e.getKey().equals("x")) {
                assertEquals(Integer.valueOf(10), e.getValue());
            } else if (e.getKey().equals("y")) {
                assertEquals(Integer.valueOf(20), e.getValue());
            } else {
                fail("Unexpected entry: " + e);
            }
        }
    }

    /* ---------- expungeUnused() ---------- */
    @Test
    public void expungeUnusedShouldRemoveOnlyUnaccessedEntries() {
        Map<String, Integer> base = new HashMap<>();
        base.put("used1", 1);
        base.put("used2", 2);
        base.put("unused", 3);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        // Access two of them
        tm.get("used1");
        tm.containsKey("used2");
        // Do NOT access "unused"

        tm.expungeUnused();

        assertTrue(tm.getWrappedMap().containsKey("used1"));
        assertTrue(tm.getWrappedMap().containsKey("used2"));
        assertFalse(tm.getWrappedMap().containsKey("unused"));
        assertEquals(2, tm.size());
    }

    @Test
    public void expungeUnusedWhenAllKeysAccessedLeavesMapUnchanged() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put("a", 1);
        tm.put("b", 2);
        tm.get("a");
        tm.get("b");
        tm.expungeUnused();
        assertEquals(2, tm.size());
    }

    @Test
    public void expungeUnusedWhenNoKeysAccessedEmptiesMap() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put("x", 100);
        tm.put("y", 200);
        tm.expungeUnused();
        assertTrue(tm.isEmpty());
    }

    /* ---------- informAdditionalUsage(Collection) ---------- */
    @Test
    public void informAdditionalUsageWithCollectionAddsToReadKeys() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put("a", 1);
        tm.put("b", 2);
        List<String> extra = Arrays.asList("a", "c"); // "c" not present in map
        tm.informAdditionalUsage(extra);
        assertTrue(tm.keysUsed().containsAll(Arrays.asList("a", "c")));
    }

    /* ---------- informAdditionalUsage(TrackingMap) ---------- */
    @Test
    public void informAdditionalUsageWithAnotherTrackingMapMergesReadKeys() {
        TrackingMap<String, Integer> tm1 = new TrackingMap<>(new HashMap<>());
        tm1.put("x", 1);
        tm1.get("x"); // mark x

        TrackingMap<String, Integer> tm2 = new TrackingMap<>(new HashMap<>());
        tm2.put("y", 2);
        tm2.get("y"); // mark y

        tm1.informAdditionalUsage(tm2);
        assertTrue(tm1.keysUsed().containsAll(Arrays.asList("x", "y")));
    }

    /* ---------- keysUsed() ---------- */
    @Test
    public void keysUsedReturnsLiveSetReference() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.put("k", 5);
        tm.get("k");
        Set<String> used = tm.keysUsed();
        assertTrue(used.contains("k"));
        used.add("extra");
        assertTrue(tm.keysUsed().contains("extra"));
    }

    /* ---------- getWrappedMap() ---------- */
    @Test
    public void getWrappedMapReturnsOriginalReference() {
        Map<String, Integer> base = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);
        assertSame(base, tm.getWrappedMap());
    }

    /* ---------- setWrappedMap() ---------- */
    @Test
    public void setWrappedMapShouldReplaceUnderlyingMapAndClearReadKeys() {
        Map<String, Integer> original = new HashMap<>();
        original.put("old", 1);
        TrackingMap<String, Integer> tm = new TrackingMap<>(original);
        tm.get("old"); // mark old

        Map<String, Integer> replacement = new HashMap<>();
        replacement.put("new", 2);
        tm.setWrappedMap(replacement);

        assertEquals(1, tm.size());
        assertTrue(tm.getWrappedMap().containsKey("new"));
        assertFalse(tm.getWrappedMap().containsKey("old"));
        assertTrue(tm.keysUsed().isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void setWrappedMapShouldThrowWhenNullProvided() {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        tm.setWrappedMap(null);
    }

    /* ---------- Integration Scenario ---------- */
    @Test
    public void fullWorkflowScenario() {
        // 1. Build map
        Map<String, Integer> base = new HashMap<>();
        base.put("apple", 1);
        base.put("banana", 2);
        base.put("cherry", 3);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        // 2. Access some keys
        tm.get("apple");
        tm.containsKey("banana");

        // 3. Merge usage from another map
        TrackingMap<String, Integer> other = new TrackingMap<>(new HashMap<>());
        other.put("date", 4);
        other.get("date");
        tm.informAdditionalUsage(other);
        assertTrue(tm.keysUsed().containsAll(Arrays.asList("apple", "banana", "date")));

        // 4. Expunge unused (should remove "cherry")
        tm.expungeUnused();
        assertFalse(tm.getWrappedMap().containsKey("cherry"));
        assertEquals(3, tm.size()); // apple, banana, date (date is not in this map, so only apple & banana remain)
        assertTrue(tm.getWrappedMap().containsKey("apple"));
        assertTrue(tm.getWrappedMap().containsKey("banana"));
    }
}
