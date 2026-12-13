package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_containsKey_3_STest {

    @Test
    public void testContainsKey() {
        // Create an empty TrackingMap
        TrackingMap<String, Integer> map = new TrackingMap<String, Integer>();

        // Empty map should not contain any key
        assertFalse("Empty map should not contain key \"a\"", map.containsKey("a"));

        // Add some entries
        map.put("a", 1);
        map.put("b", 2);

        // Verify that existing keys are reported correctly
        assertTrue("Map should contain key \"a\" after insertion", map.containsKey("a"));
        assertTrue("Map should contain key \"b\" after insertion", map.containsKey("b"));

        // Verify that a non‑present key returns false
        assertFalse("Map should not contain key \"c\"", map.containsKey("c"));

        // Verify handling of a null key (TrackingMap supports null keys like HashMap)
        map.put(null, 99);
        assertTrue("Map should contain null key after insertion", map.containsKey(null));

        // Remove a key and verify that it is no longer present
        map.remove("a");
        assertFalse("Map should not contain key \"a\" after removal", map.containsKey("a"));
    }
}
