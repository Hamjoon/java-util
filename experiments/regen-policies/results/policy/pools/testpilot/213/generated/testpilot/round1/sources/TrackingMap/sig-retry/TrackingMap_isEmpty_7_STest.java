package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_isEmpty_7_STest {

    @Test
    public void testIsEmpty() {
        // A freshly created TrackingMap should be empty.
        TrackingMap<String, Integer> map = new TrackingMap<String, Integer>();
        assertTrue("New map should be empty", map.isEmpty());

        // Adding a single entry makes it non‑empty.
        map.put("one", 1);
        assertFalse("Map with an entry should not be empty", map.isEmpty());

        // Removing the entry restores emptiness.
        map.remove("one");
        assertTrue("Map after removal should be empty", map.isEmpty());

        // Adding another entry and then clearing the map should also be empty.
        map.put("two", 2);
        map.clear();
        assertTrue("Map after clear should be empty", map.isEmpty());
    }
}
