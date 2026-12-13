package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_isEmpty_7_SBDUTest {

    @Test
    public void testIsEmpty() {
        // A newly created TrackingMap should be empty
        TrackingMap<String, Integer> map = new TrackingMap<String, Integer>();
        assertTrue("New map must be empty", map.isEmpty());

        // After adding an entry it should no longer be empty
        map.put("one", 1);
        assertFalse("Map with one entry must not be empty", map.isEmpty());

        // Removing the entry should make it empty again
        map.remove("one");
        assertTrue("Map should be empty after removing the only entry", map.isEmpty());

        // Adding multiple entries and then clearing should also result in an empty map
        map.put("a", 10);
        map.put("b", 20);
        map.put("c", 30);
        assertFalse("Map with multiple entries must not be empty", map.isEmpty());

        map.clear();
        assertTrue("Map must be empty after clear()", map.isEmpty());
    }
}
