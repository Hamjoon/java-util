package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_isEmpty_7_SUTest {

    @Test
    public void testIsEmpty() {
        // Create a fresh TrackingMap – it should be empty.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        assertTrue("A newly created map must be empty", map.isEmpty());

        // Add a single entry – the map must no longer be empty.
        map.put("one", 1);
        assertFalse("Map should not be empty after adding an entry", map.isEmpty());

        // Remove that entry – the map should become empty again.
        map.remove("one");
        assertTrue("Map should be empty after removing the only entry", map.isEmpty());

        // Add multiple entries – verify non‑empty state.
        map.put("a", 10);
        map.put("b", 20);
        assertFalse("Map should not be empty after adding multiple entries", map.isEmpty());

        // Clear the map – it must be empty.
        map.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());
    }
}
