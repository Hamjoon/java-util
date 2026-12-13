package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapUtilities#getOrThrow(Map, Object, T)}.
 */
public class MapUtilities_getOrThrow_2_SDTest {

    @Test
    public void testGetOrThrow() {
        // Prepare a map with a normal value and a null value
        Map<String, String> map = new HashMap<>();
        map.put("present", "value");
        map.put("nullValue", null);

        // 1. Key is present – should return the associated value
        try {
            Object result = MapUtilities.getOrThrow(map, "present", new IllegalStateException("missing"));
            assertEquals("value", result);
        } catch (Throwable t) {
            fail("Unexpected exception for existing key: " + t);
        }

        // 2. Key is present with a null value – should return null (not throw)
        try {
            Object result = MapUtilities.getOrThrow(map, "nullValue", new IllegalStateException("missing"));
            assertNull(result);
        } catch (Throwable t) {
            fail("Unexpected exception for key with null value: " + t);
        }

        // 3. Key is absent – should throw the supplied throwable
        IllegalArgumentException expected = new IllegalArgumentException("key not found");
        try {
            MapUtilities.getOrThrow(map, "absent", expected);
            fail("Expected exception was not thrown for missing key");
        } catch (IllegalArgumentException e) {
            // Verify that the thrown exception is the exact instance we passed in
            assertSame("Thrown exception should be the same instance supplied", expected, e);
        } catch (Throwable t) {
            fail("Unexpected exception type thrown: " + t);
        }
    }
}
