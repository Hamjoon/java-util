package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code setWrappedMap(Map<K,V>)} method of {@link TrackingMap}.
 * The test verifies that the internal wrapped map is replaced,
 * that the map's contents reflect the new map, and that any
 * previously recorded change‑tracking information is cleared.
 */
public class TrackingMap_setWrappedMap_21_STest {

    @Test
    public void testSetWrappedMap() {
        // ----- 1. Prepare an initial map and a TrackingMap that wraps it -----
        Map<String, Integer> initial = new HashMap<>();
        initial.put("a", 1);
        initial.put("b", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(initial);

        // ----- 2. Perform some modifications so that the TrackingMap records changes -----
        tm.put("c", 3);          // added entry
        tm.remove("a");         // removed entry
        tm.put("b", 20);         // changed entry (value altered)

        // Verify that the tracking collections are non‑empty before we replace the map
        assertFalse("Added entries should be recorded", tm.getAdded().isEmpty());
        assertFalse("Removed entries should be recorded", tm.getRemoved().isEmpty());
        assertFalse("Changed entries should be recorded", tm.getChanged().isEmpty());

        // ----- 3. Create a new map that will become the new wrapped map -----
        Map<String, Integer> newMap = new HashMap<>();
        newMap.put("x", 9);

        // ----- 4. Replace the wrapped map -----
        tm.setWrappedMap(newMap);

        // ----- 5. Verify that the wrapped map reference is now the new map -----
        assertThat("Wrapped map should be replaced by the new map",
                tm.getWrappedMap(), Matchers.sameInstance(newMap));

        // ----- 6. Verify that the TrackingMap now reflects the contents of the new map -----
        assertEquals("TrackingMap should contain exactly the entries of the new map",
                newMap, tm);

        // ----- 7. Verify that all change‑tracking collections have been cleared -----
        assertTrue("Added entries should be cleared after setWrappedMap", tm.getAdded().isEmpty());
        assertTrue("Removed entries should be cleared after setWrappedMap", tm.getRemoved().isEmpty());
        assertTrue("Changed entries should be cleared after setWrappedMap", tm.getChanged().isEmpty());
    }
}
