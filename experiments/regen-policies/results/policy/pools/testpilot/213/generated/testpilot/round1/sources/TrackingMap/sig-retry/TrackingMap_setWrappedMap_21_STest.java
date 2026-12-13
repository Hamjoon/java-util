package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code setWrappedMap(Map<K,V>)} method of {@link TrackingMap}.
 * The test verifies that the internal wrapped map is replaced,
 * and that the map's contents reflect the new map.
 * <p>
 * The original test attempted to inspect change‑tracking collections
 * via {@code getAdded()}, {@code getRemoved()} and {@code getChanged()},
 * but those methods are not part of the public {@code TrackingMap} API.
 * The test has therefore been simplified to focus on the observable
 * behaviour of {@code setWrappedMap}.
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

        // At this point the map contains: {b=20, c=3}
        assertEquals("Map should contain the expected entries after modifications",
                Map.of("b", 20, "c", 3), tm);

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
    }
}
