package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;

/**
 * Tests for {@link TrackingMap#containsKey(Object)}.
 */
public class TrackingMap_containsKey_3_STest {

    @Test
    public void testContainsKey() {
        // Create a TrackingMap backed by a plain HashMap
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // Empty map – should not contain any key
        assertFalse("Empty map should not contain key \"a\"", map.containsKey("a"));
        assertFalse("Empty map should not contain null key", map.containsKey(null));

        // Add a non‑null key and verify presence
        map.put("a", 1);
        assertTrue("Map should contain key \"a\" after put", map.containsKey("a"));
        assertFalse("Map should not contain unrelated key \"b\"", map.containsKey("b"));

        // Add a null key and verify presence
        map.put(null, 2);
        assertTrue("Map should contain null key after put", map.containsKey(null));

        // Remove a key and verify it is no longer present
        map.remove("a");
        assertFalse("Map should not contain key \"a\" after removal", map.containsKey("a"));
    }
}
