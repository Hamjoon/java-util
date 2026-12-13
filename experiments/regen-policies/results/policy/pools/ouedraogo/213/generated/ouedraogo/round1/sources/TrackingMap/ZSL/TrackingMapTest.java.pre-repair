package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class TrackingMapTest {

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsNull() {
        new TrackingMap<>(null);
    }

    @Test
    public void testBasicPutGetAndContainsKeyTracking() {
        Map<String, Integer> base = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        // initially empty
        assertTrue(tm.isEmpty());
        assertEquals(0, tm.size());

        // put entries
        assertNull(tm.put("apple", 1));
        assertNull(tm.put("banana", 2));
        assertNull(tm.put("cherry", 3));
        assertEquals(3, tm.size());

        // get a key – should be tracked
        Integer v = tm.get("apple");
        assertEquals(Integer.valueOf(1), v);
        assertTrue(tm.keysUsed().contains("apple"));

        // containsKey – should be tracked
        assertTrue(tm.containsKey("banana"));
        assertTrue(tm.keysUsed().contains("banana"));

        // get a non‑existing key – still tracked
        assertNull(tm.get("durian"));
        assertTrue(tm.keysUsed().contains("durian"));
        assertFalse(tm.containsKey("durian"));
        assertTrue(tm.keysUsed().contains("durian"));

        // verify underlying map unchanged for non‑existent key
        assertFalse(base.containsKey("durian"));
    }

    @Test
    public void testRemoveUpdatesReadKeys() {
        Map<String, Integer> base = new HashMap<>();
        base.put("x", 10);
        base.put("y", 20);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        // access both keys so they are in readKeys
        tm.get("x");
        tm.containsKey("y");
        assertTrue(tm.keysUsed().containsAll(Arrays.asList("x", "y")));

        // remove one key – should also be removed from readKeys
        Integer removed = tm.remove("x");
        assertEquals(Integer.valueOf(10), removed);
        assertFalse(tm.keySet().contains("x"));
        assertFalse(tm.keysUsed().contains("x"));
        assertTrue(tm.keysUsed().contains("y"));
    }

    @Test
    public void testExpungeUnusedKeepsOnlyAccessedKeys() {
        Map<String, Integer> base = new HashMap<>();
        base.put("a", 1);
        base.put("b", 2);
        base.put("c", 3);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        // Access only "a" and "c"
        tm.get("a");
        tm.containsKey("c");

        // Before expunge, all keys present
        assertEquals(3, tm.size());
        assertTrue(tm.keySet().containsAll(Arrays.asList("a", "b", "c")));

        tm.expungeUnused();

        // "b" should be gone
        assertEquals(2, tm.size());
        assertFalse(tm.keySet().contains("b"));
        assertTrue(tm.keySet().containsAll(Arrays.asList("a", "c")));

        // keysUsed still contains the accessed ones (and also any accessed non‑existent keys)
        assertTrue(tm.keysUsed().containsAll(Arrays.asList("a", "c")));
    }

    @Test
    public void testClearEmptiesMapAndReadKeys() {
        Map<String, Integer> base = new HashMap<>();
        base.put("k1", 100);
        base.put("k2", 200);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        tm.get("k1");
        tm.containsKey("k2");
        assertFalse(tm.isEmpty());
        assertEquals(2, tm.size());
        assertEquals(2, tm.keysUsed().size());

        tm.clear();

        assertTrue(tm.isEmpty());
        assertEquals(0, tm.size());
        assertTrue(tm.keysUsed().isEmpty());
    }

    @Test
    public void testContainsValueAndCollectionViews() {
        Map<String, Integer> base = new HashMap<>();
        base.put("one", 1);
        base.put("two", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        assertTrue(tm.containsValue(1));
        assertFalse(tm.containsValue(3));

        Collection<Integer> values = tm.values();
        assertThat(values, containsInAnyOrder(1, 2));

        Set<String> keys = tm.keySet();
        assertThat(keys, containsInAnyOrder("one", "two"));

        Set<Map.Entry<String, Integer>> entries = tm.entrySet();
        Map<String, Integer> reconstructed = new HashMap<>();
        for (Map.Entry<String, Integer> e : entries) {
            reconstructed.put(e.getKey(), e.getValue());
        }
        assertEquals(base, reconstructed);
    }

    @Test
    public void testEqualsAndHashCodeDelegateToWrappedMap() {
        Map<String, Integer> base1 = new HashMap<>();
        base1.put("a", 1);
        base1.put("b", 2);
        TrackingMap<String, Integer> tm1 = new TrackingMap<>(base1);

        Map<String, Integer> base2 = new HashMap<>();
        base2.put("a", 1);
        base2.put("b", 2);
        TrackingMap<String, Integer> tm2 = new TrackingMap<>(base2);

        // Equality with another TrackingMap
        assertTrue(tm1.equals(tm2));
        assertEquals(tm1.hashCode(), tm2.hashCode());

        // Equality with a plain Map
        assertTrue(tm1.equals(base2));
        assertEquals(tm1.hashCode(), base2.hashCode());

        // Different content
        base2.put("c", 3);
        assertFalse(tm1.equals(base2));
    }

    @Test
    public void testToStringReflectsWrappedMap() {
        Map<String, Integer> base = new LinkedHashMap<>(); // predictable order
        base.put("x", 9);
        base.put("y", 8);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        assertEquals(base.toString(), tm.toString());
    }

    @Test
    public void testInformAdditionalUsageWithCollection() {
        Map<String, Integer> base = new HashMap<>();
        base.put("p", 5);
        base.put("q", 6);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        // No keys accessed yet
        assertTrue(tm.keysUsed().isEmpty());

        // Add usage info via collection
        tm.informAdditionalUsage(Arrays.asList("p", "z"));
        assertTrue(tm.keysUsed().contains("p"));
        assertTrue(tm.keysUsed().contains("z")); // 'z' not present in map but still recorded
    }

    @Test
    public void testInformAdditionalUsageWithAnotherTrackingMap() {
        Map<String, Integer> baseA = new HashMap<>();
        baseA.put("a1", 1);
        TrackingMap<String, Integer> tmA = new TrackingMap<>(baseA);
        tmA.get("a1"); // mark a1 as used

        Map<String, Integer> baseB = new HashMap<>();
        baseB.put("b1", 10);
        baseB.put("b2", 20);
        TrackingMap<String, Integer> tmB = new TrackingMap<>(baseB);
        tmB.get("b2"); // mark b2 as used

        // Merge usage from tmB into tmA
        tmA.informAdditionalUsage(tmB);
        Set<String> used = tmA.keysUsed();

        assertTrue(used.contains("a1")); // original usage
        assertTrue(used.contains("b2")); // merged usage
        assertFalse(used.contains("b1")); // not used in tmB
    }

    @Test
    public void testGetWrappedMapReturnsOriginalReference() {
        Map<String, Integer> base = new HashMap<>();
        base.put("key", 42);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        assertSame(base, tm.getWrappedMap());

        // Mutate via wrapped map and see effect through TrackingMap
        tm.getWrappedMap().put("newKey", 99);
        assertEquals(Integer.valueOf(99), tm.get("newKey"));
    }

    @Test
    public void testPutAllCopiesAllEntries() {
        Map<String, Integer> src = new HashMap<>();
        src.put("alpha", 1);
        src.put("beta", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());

        tm.putAll(src);
        assertEquals(2, tm.size());
        assertEquals(Integer.valueOf(1), tm.get("alpha"));
        assertEquals(Integer.valueOf(2), tm.get("beta"));
    }

    @Test
    public void testReadKeysDoNotDuplicate() {
        Map<String, Integer> base = new HashMap<>();
        base.put("dup", 7);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        tm.get("dup");
        tm.containsKey("dup");
        tm.get("dup");

        // readKeys should contain only one instance of "dup"
        assertEquals(1, tm.keysUsed().size());
        assertTrue(tm.keysUsed().contains("dup"));
    }
}
