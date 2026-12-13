package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link TrackingMap#containsKey(Object)}.
 */
public class TrackingMap_containsKey_3_SUTest {

    @Test
    public void testContainsKey() {
        // -----------------------------------------------------------------
        // 1. Basic existence checks – true for present keys, false for missing.
        // -----------------------------------------------------------------
        Map<String, String> base = new HashMap<>();
        base.put("a", "alpha");
        base.put("b", "beta");
        TrackingMap<String, String> tracker = new TrackingMap<>(base);

        assertTrue("Key 'a' should be reported as present", tracker.containsKey("a"));
        assertTrue("Key 'b' should be reported as present", tracker.containsKey("b"));
        assertFalse("Key 'c' is not in the map and should be reported as absent", tracker.containsKey("c"));

        // -----------------------------------------------------------------
        // 2. Interaction with expungeUnused().
        //    Only keys that have been accessed (via containsKey) are kept.
        // -----------------------------------------------------------------
        Map<String, String> base2 = new HashMap<>();
        base2.put("x", "xray");
        base2.put("y", "yankee");
        TrackingMap<String, String> tracker2 = new TrackingMap<>(base2);

        // Access only key "x"
        assertTrue("Key 'x' should be present before expunge", tracker2.containsKey("x"));
        // Do NOT access "y"

        // Remove entries that were never accessed
        tracker2.expungeUnused();

        // After expunge, "x" must still be present, "y" must have been removed
        assertTrue("Key 'x' was accessed and must survive expunge", tracker2.containsKey("x"));
        assertFalse("Key 'y' was never accessed and must be removed by expunge", tracker2.containsKey("y"));
        assertEquals("Only one entry should remain after expunge", 1, tracker2.size());
    }
}
