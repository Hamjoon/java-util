package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class TrackingMapTest {

    // ---------- Constructor validation ----------
    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsNullMap() {
        new TrackingMap<>(null);
    }

    // ---------- Basic put / get behavior ----------
    @Test
    public void putAndGetWorksAndTracksAccess() {
        Map<String, Integer> base = new HashMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        assertNull(tm.put("a", 1));
        assertEquals(Integer.valueOf(1), tm.get("a")); // access should be recorded
        assertTrue(tm.keysUsed().contains("a"));
        assertEquals(1, tm.size());
    }

    // ---------- containsKey tracks access ----------
    @Test
    public void containsKeyTracksAccess() {
        Map<String, String> base = new HashMap<>();
        base.put("x", "X");
        TrackingMap<String, String> tm = new TrackingMap<>(base);

        assertTrue(tm.containsKey("x"));
        assertTrue(tm.keysUsed().contains("x"));

        // non‑existing key should also be recorded as accessed
        assertFalse(tm.containsKey("y"));
        assertTrue(tm.keysUsed().contains("y"));
    }

    // ---------- remove also cleans tracking ----------
    @Test
    public void removeDeletesEntryAndClearsTracking() {
        Map<String, String> base = new HashMap<>();
        base.put("k1", "v1");
        base.put("k2", "v2");
        TrackingMap<String, String> tm = new TrackingMap<>(base);

        // Access k1 so it is tracked
        tm.get("k1");
        assertTrue(tm.keysUsed().contains("k1"));
        assertTrue(tm.keysUsed().contains("k2") == false);

        // Remove k1 – it should disappear from both map and tracking set
        assertEquals("v1", tm.remove("k1"));
        assertFalse(tm.getWrappedMap().containsKey("k1"));
        assertFalse(tm.keysUsed().contains("k1"));
        assertEquals(1, tm.size());
    }

    // ---------- expungeUnused removes only accessed keys ----------
    @Test
    public void expungeUnusedKeepsOnlyAccessedKeys() {
        Map<String, Integer> base = new HashMap<>();
        base.put("a", 1);
        base.put("b", 2);
        base.put("c", 3);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        // Access a via get and b via containsKey
        tm.get("a");
        tm.containsKey("b");
        // c is never accessed

        tm.expungeUnused();

        // Only a and b should remain
        assertEquals(2, tm.size());
        assertTrue(tm.containsKey("a"));
        assertTrue(tm.containsKey("b"));
        assertFalse(tm.containsKey("c"));
        // The tracking set still contains all three because it is never cleared automatically
        assertThat(tm.keysUsed(), containsInAnyOrder("a", "b", "c"));
    }

    // ---------- informAdditionalUsage(Collection) ----------
    @Test
    public void informAdditionalUsageWithCollectionAddsToKeysUsed() {
        Map<String, Integer> base = new HashMap<>();
        base.put("x", 10);
        base.put("y", 20);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        // No accesses yet
        assertTrue(tm.keysUsed().isEmpty());

        // Add usage information manually
        List<String> additional = Arrays.asList("x", "z"); // "z" does not exist in the map
        tm.informAdditionalUsage(additional);

        // The internal tracking set must contain both entries
        assertThat(tm.keysUsed(), containsInAnyOrder("x", "z"));
    }

    // ---------- informAdditionalUsage(TrackingMap) ----------
    @Test
    public void informAdditionalUsageWithAnotherTrackingMapMergesKeysUsed() {
        Map<String, Integer> base1 = new HashMap<>();
        base1.put("a", 1);
        base1.put("b", 2);
        TrackingMap<String, Integer> tm1 = new TrackingMap<>(base1);
        tm1.get("a"); // track "a"

        Map<String, Integer> base2 = new HashMap<>();
        base2.put("c", 3);
        TrackingMap<String, Integer> tm2 = new TrackingMap<>(base2);
        tm2.get("c"); // track "c"
        tm2.get("d"); // track a key not present in its map

        // Merge usage from tm2 into tm1
        tm1.informAdditionalUsage(tm2);

        // tm1 should now know about a, c, and d
        assertThat(tm1.keysUsed(), containsInAnyOrder("a", "c", "d"));
    }

    // ---------- clear empties both map and tracking set ----------
    @Test
    public void clearEmptiesMapAndTrackingInfo() {
        Map<String, String> base = new HashMap<>();
        base.put("k", "v");
        TrackingMap<String, String> tm = new TrackingMap<>(base);
        tm.get("k"); // record access
        assertFalse(tm.isEmpty());
        assertFalse(tm.keysUsed().isEmpty());

        tm.clear();

        assertTrue(tm.isEmpty());
        assertTrue(tm.keysUsed().isEmpty());
        assertTrue(tm.getWrappedMap().isEmpty());
    }

    // ---------- equals, hashCode and toString delegated correctly ----------
    @Test
    public void equalsHashCodeAndToStringDelegateToWrappedMap() {
        Map<String, Integer> base = new HashMap<>();
        base.put("one", 1);
        base.put("two", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(base);

        // Equality with a plain map having the same entries
        Map<String, Integer> plain = new HashMap<>(base);
        assertTrue(tm.equals(plain));
        assertTrue(plain.equals(tm)); // symmetry

        // hashCode should match the wrapped map's hashCode
        assertEquals(base.hashCode(), tm.hashCode());

        // toString should be identical to the wrapped map's toString
        assertEquals(base.toString(), tm.toString());
    }

    // ---------- containsValue, values, keySet, entrySet ----------
    @Test
    public void collectionViewsDelegateProperly() {
        Map<String, String> base = new HashMap<>();
        base.put("alpha", "A");
        base.put("beta", "B");
        TrackingMap<String, String> tm = new TrackingMap<>(base);

        assertTrue(tm.containsValue("A"));
        assertFalse(tm.containsValue("C"));

        Collection<String> values = tm.values();
        assertThat(values, containsInAnyOrder("A", "B"));

        Set<String> keys = tm.keySet();
        assertThat(keys, containsInAnyOrder("alpha", "beta"));

        Set<Map.Entry<String, String>> entries = tm.entrySet();
        assertEquals(2, entries.size());
        for (Map.Entry<String, String> e : entries) {
            if (e.getKey().equals("alpha")) {
                assertEquals("A", e.getValue());
            } else if (e.getKey().equals("beta")) {
                assertEquals("B", e.getValue());
            } else {
                fail("Unexpected entry: " + e);
            }
        }
    }

    // ---------- putAll copies entries ----------
    @Test
    public void putAllCopiesAllEntries() {
        Map<String, Integer> source = new HashMap<>();
        source.put("x", 100);
        source.put("y", 200);
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());

        tm.putAll(source);
        assertEquals(2, tm.size());
        assertEquals(Integer.valueOf(100), tm.get("x"));
        assertEquals(Integer.valueOf(200), tm.get("y"));
    }

    // ---------- keysUsed reflects only accessed keys ----------
    @Test
    public void keysUsedReflectsAccessedKeysOnly() {
        Map<String, String> base = new HashMap<>();
        base.put("p", "P");
        base.put("q", "Q");
        TrackingMap<String, String> tm = new TrackingMap<>(base);

        // No access yet
        assertTrue(tm.keysUsed().isEmpty());

        // Access "p"
        tm.get("p");
        assertEquals(Collections.singleton("p"), tm.keysUsed());

        // Access a non‑existent key
        tm.containsKey("z");
        assertThat(tm.keysUsed(), containsInAnyOrder("p", "z"));
    }

    // ---------- getWrappedMap returns the original map ----------
    @Test
    public void getWrappedMapReturnsOriginalReference() {
        Map<String, Integer> original = new HashMap<>();
        original.put("k1", 1);
        TrackingMap<String, Integer> tm = new TrackingMap<>(original);

        assertSame(original, tm.getWrappedMap());
    }

    // ---------- size and isEmpty reflect underlying map ----------
    @Test
    public void sizeAndIsEmptyReflectUnderlyingMap() {
        Map<String, String> base = new HashMap<>();
        TrackingMap<String, String> tm = new TrackingMap<>(base);
        assertTrue(tm.isEmpty());
        assertEquals(0, tm.size());

        tm.put("a", "A");
        assertFalse(tm.isEmpty());
        assertEquals(1, tm.size());

        tm.remove("a");
        assertTrue(tm.isEmpty());
        assertEquals(0, tm.size());
    }
}
