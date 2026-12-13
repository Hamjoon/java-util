package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_clear_11_STest {

    @Test
    public void testClear() {
        // Create a TrackingMap with an underlying HashMap and populate it with a couple of entries
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("first", 1);
        map.put("second", 2);

        // Verify the map contains the expected entries
        assertEquals("Map should contain 2 entries before clear", 2, map.size());
        assertTrue("Map should contain key 'first'", map.containsKey("first"));
        assertTrue("Map should contain key 'second'", map.containsKey("second"));

        // Clear the map
        map.clear();

        // After clear the map must be empty
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertEquals("Map size should be 0 after clear", 0, map.size());

        // Adding a new entry after clear should work normally
        map.put("third", 3);
        assertEquals("Map should contain 1 entry after adding post‑clear", 1, map.size());
        assertEquals("Value for key 'third' should be 3", Integer.valueOf(3), map.get("third"));
    }
}
