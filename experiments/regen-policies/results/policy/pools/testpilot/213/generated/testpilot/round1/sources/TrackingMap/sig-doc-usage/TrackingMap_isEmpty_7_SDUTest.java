package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;

/**
 * Tests for {@link TrackingMap#isEmpty()}.
 */
public class TrackingMap_isEmpty_7_SDUTest {

    @Test
    public void testIsEmpty() {
        // A freshly created TrackingMap must be empty.
        TrackingMap<String, Integer> map = new TrackingMap<>();
        assertTrue("New map should be empty", map.isEmpty());

        // Adding a single entry makes it non‑empty.
        map.put("first", 1);
        assertFalse("Map with one entry should not be empty", map.isEmpty());

        // Clearing the map returns it to the empty state.
        map.clear();
        assertTrue("Map after clear should be empty", map.isEmpty());

        // Bulk addition via putAll also makes it non‑empty.
        map.putAll(Collections.singletonMap("second", 2));
        assertFalse("Map after putAll should not be empty", map.isEmpty());

        // Removing the last entry restores emptiness.
        map.remove("second");
        assertTrue("Map after removing the last entry should be empty", map.isEmpty());
    }
}
