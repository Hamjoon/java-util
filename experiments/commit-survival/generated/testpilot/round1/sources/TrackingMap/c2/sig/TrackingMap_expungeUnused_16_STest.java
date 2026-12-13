package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_expungeUnused_16_STest {

    @Test
    public void testExpungeUnused() {
        // Create a TrackingMap and populate it with three entries
        TrackingMap<String, Integer> map = new TrackingMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Reset the usage tracking – now all entries are considered "unused"
        map.resetTracking();

        // Access a subset of the entries so they become "used"
        assertEquals(Integer.valueOf(1), map.get("a"));      // marks "a" as used
        assertTrue(map.containsKey("c"));                    // marks "c" as used

        // At this point only "b" should be unused
        assertEquals(3, map.size());
        assertTrue(map.containsKey("a"));
        assertTrue(map.containsKey("b"));
        assertTrue(map.containsKey("c"));

        // Expunge the unused entries
        map.expungeUnused();

        // Verify that only the used entries remain
        assertEquals(2, map.size());
        assertTrue(map.containsKey("a"));
        assertTrue(map.containsKey("c"));
        assertFalse(map.containsKey("b"));

        // Verify that the values for the remaining entries are unchanged
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(3), map.get("c"));
    }
}
