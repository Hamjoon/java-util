package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapUtilities#getOrThrow(Map, Object, Throwable)}.
 */
public class MapUtilities_getOrThrow_2_STest {

    @Test
    public void testGetOrThrow() {
        // Arrange: a map with a known entry
        Map<String, String> map = new HashMap<>();
        map.put("present", "found");

        // Act & Assert: key exists → value is returned
        Object result = MapUtilities.getOrThrow(map, "present", new IllegalStateException("should not be thrown"));
        assertEquals("found", result);

        // Act & Assert: key missing → supplied throwable is thrown
        IllegalArgumentException expected = new IllegalArgumentException("missing key");
        try {
            MapUtilities.getOrThrow(map, "absent", expected);
            fail("Expected exception was not thrown");
        } catch (IllegalArgumentException e) {
            // The thrown exception should be the exact instance we passed in
            assertSame(expected, e);
        }
    }
}
