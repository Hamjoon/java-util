package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.HashMap;

/**
 * Tests the {@link TrackingMap#entrySet()} method.
 */
public class TrackingMap_entrySet_15_SBDTest {

    @Test
    public void testEntrySet() {
        // Arrange: create a TrackingMap and populate it.
        // TrackingMap does not have a no‑arg constructor, so we wrap a regular HashMap.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("alpha", 10);
        map.put("beta", 20);
        map.put("gamma", 30);

        // Act: obtain the entry set.
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // Assert: the entry set reflects the map's contents.
        assertEquals("Entry set size should match map size", 3, entrySet.size());

        // Verify that all expected keys are present.
        Set<String> expectedKeys = new HashSet<>();
        expectedKeys.add("alpha");
        expectedKeys.add("beta");
        expectedKeys.add("gamma");
        Set<String> actualKeys = new HashSet<>();
        for (Map.Entry<String, Integer> e : entrySet) {
            actualKeys.add(e.getKey());
        }
        assertEquals("Entry set should contain all map keys", expectedKeys, actualKeys);

        // Verify that values correspond to the keys.
        for (Map.Entry<String, Integer> e : entrySet) {
            switch (e.getKey()) {
                case "alpha":
                    assertEquals(Integer.valueOf(10), e.getValue());
                    break;
                case "beta":
                    assertEquals(Integer.valueOf(20), e.getValue());
                    break;
                case "gamma":
                    assertEquals(Integer.valueOf(30), e.getValue());
                    break;
                default:
                    fail("Unexpected key in entry set: " + e.getKey());
            }
        }

        // Modify a value via the entry and ensure the map reflects the change.
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("beta".equals(e.getKey())) {
                e.setValue(200);
                break;
            }
        }
        assertEquals(Integer.valueOf(200), map.get("beta"));
        assertEquals(3, map.size());

        // Remove an entry via the entry set and verify map updates.
        Map.Entry<String, Integer> toRemove = null;
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("gamma".equals(e.getKey())) {
                toRemove = e;
                break;
            }
        }
        assertNotNull("Entry to remove should be found", toRemove);
        boolean removed = entrySet.remove(toRemove);
        assertTrue("Entry should be removed via entrySet.remove()", removed);
        assertFalse("Map should no longer contain removed key", map.containsKey("gamma"));
        assertEquals(2, map.size());

        // Ensure the entry set view stays in sync after removal.
        assertThat(entrySet, Matchers.hasSize(2));
        Set<String> remainingKeys = new HashSet<>();
        for (Map.Entry<String, Integer> e : entrySet) {
            remainingKeys.add(e.getKey());
        }
        assertThat(remainingKeys, Matchers.containsInAnyOrder("alpha", "beta"));
    }
}
