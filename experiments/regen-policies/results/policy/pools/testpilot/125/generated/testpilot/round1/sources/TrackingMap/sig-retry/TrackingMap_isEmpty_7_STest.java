package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import java.util.HashMap;
import static org.junit.Assert.*;

public class TrackingMap_isEmpty_7_STest {

    @Test
    public void testIsEmpty() {
        // Create a fresh TrackingMap instance using a backing HashMap
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // 1. A newly created map must be empty
        assertTrue("New map should be empty", map.isEmpty());

        // 2. After adding an entry, the map must report non‑empty
        map.put("one", 1);
        assertFalse("Map with one entry should not be empty", map.isEmpty());

        // 3. Removing the only entry returns the map to empty state
        map.remove("one");
        assertTrue("Map after removing the entry should be empty", map.isEmpty());

        // 4. Adding multiple entries keeps the map non‑empty
        map.put("a", 10);
        map.put("b", 20);
        assertFalse("Map with multiple entries should not be empty", map.isEmpty());

        // 5. Clearing the map makes it empty again
        map.clear();
        assertTrue("Map after clear should be empty", map.isEmpty());
    }
}
