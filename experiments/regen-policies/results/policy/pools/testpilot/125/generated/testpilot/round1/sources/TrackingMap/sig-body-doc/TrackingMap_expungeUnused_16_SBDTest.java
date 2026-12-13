package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;

public class TrackingMap_expungeUnused_16_SBDTest {

    @Test
    public void testExpungeUnused() {
        // Create a TrackingMap backed by a regular HashMap
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // Populate the map with three entries
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Access two of the entries (these should be retained after expunge)
        assertEquals(Integer.valueOf(1), map.get("a"));          // .get() marks "a" as read
        assertTrue(map.containsKey("b"));                       // .containsKey() marks "b" as read

        // Do NOT access the third entry ("c") – it should be removed

        // Invoke the method under test
        map.expungeUnused();

        // Verify that only the accessed entries remain
        assertEquals("Map should contain only two entries after expunge", 2, map.size());
        assertTrue("Key 'a' should still be present", map.containsKey("a"));
        assertTrue("Key 'b' should still be present", map.containsKey("b"));
        assertFalse("Key 'c' should have been removed", map.containsKey("c"));

        // Verify the values of the retained entries
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
    }
}
