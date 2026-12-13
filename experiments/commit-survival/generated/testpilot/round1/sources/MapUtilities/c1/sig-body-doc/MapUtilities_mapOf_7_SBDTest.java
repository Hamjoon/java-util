package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link MapUtilities#mapOf()}.
 */
public class MapUtilities_mapOf_7_SBDTest {

    @Test
    public void testMapOf() {
        // Obtain an empty, unmodifiable map
        Map<String, Integer> map = MapUtilities.mapOf();

        // The map should be empty
        assertTrue("Map should be empty", map.isEmpty());
        assertEquals("Map size should be 0", 0, map.size());

        // The concrete class should be an unmodifiable wrapper (implementation detail)
        String className = map.getClass().getName();
        assertTrue("Map should be an unmodifiable view", className.contains("UnmodifiableMap"));

        // Attempting to modify the map must throw UnsupportedOperationException
        try {
            map.put("key", 1);
            fail("Expected UnsupportedOperationException on put()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            map.remove("key");
            fail("Expected UnsupportedOperationException on remove()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            map.clear();
            fail("Expected UnsupportedOperationException on clear()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // The map should still be empty after the failed mutation attempts
        assertTrue("Map should remain empty after mutation attempts", map.isEmpty());
    }
}
