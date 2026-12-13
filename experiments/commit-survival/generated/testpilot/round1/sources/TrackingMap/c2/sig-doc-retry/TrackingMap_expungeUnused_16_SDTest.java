package com.cedarsoftware.util;

import org.junit.Test;
import java.util.HashMap;
import static org.junit.Assert.*;

public class TrackingMap_expungeUnused_16_SDTest {

    @Test
    public void testExpungeUnused() {
        // Create a TrackingMap backed by a regular HashMap and populate it with three entries
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Access two of the entries using the methods that should mark them as "used"
        assertEquals(Integer.valueOf(1), map.get("a"));          // marks "a" as used
        assertTrue(map.containsKey("b"));                       // marks "b" as used

        // Do NOT access "c" – it should be considered unused

        // Expunge the unused entries
        map.expungeUnused();

        // Verify that only the accessed entries remain
        assertEquals(2, map.size());
        assertTrue("Entry 'a' should still be present", map.containsKey("a"));
        assertTrue("Entry 'b' should still be present", map.containsKey("b"));
        assertFalse("Entry 'c' should have been removed", map.containsKey("c"));
        assertNull("Getting 'c' should return null after expunge", map.get("c"));

        // Verify that the values are still correct for the remaining entries
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
    }
}
