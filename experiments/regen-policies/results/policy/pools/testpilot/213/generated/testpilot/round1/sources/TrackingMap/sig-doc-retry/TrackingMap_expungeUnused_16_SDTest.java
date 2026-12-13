package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_expungeUnused_16_SDTest {

    @Test
    public void testExpungeUnused() {
        // Create a TrackingMap and populate it with three entries
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Access two of the entries using get() and containsKey()
        assertEquals(Integer.valueOf(1), map.get("a"));          // marks "a" as used
        assertTrue(map.containsKey("b"));                       // marks "b" as used

        // Do NOT access the entry "c" – it should be considered unused

        // Expunge unused entries
        map.expungeUnused();

        // Verify that only the accessed entries remain
        assertEquals("Map should contain exactly 2 entries after expunge", 2, map.size());
        assertTrue("Entry 'a' should still be present", map.containsKey("a"));
        assertTrue("Entry 'b' should still be present", map.containsKey("b"));
        assertFalse("Entry 'c' should have been removed", map.containsKey("c"));

        // Verify the values are intact
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
    }
}
