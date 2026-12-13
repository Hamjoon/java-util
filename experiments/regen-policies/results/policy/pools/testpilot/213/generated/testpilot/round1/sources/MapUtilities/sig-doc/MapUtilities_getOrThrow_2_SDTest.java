package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;

public class MapUtilities_getOrThrow_2_SDTest {

    @Test
    public void testGetOrThrow() throws Exception {
        // Arrange: a map with a present key, a key mapped to null, and no entry for a missing key
        Map<String, String> map = new HashMap<>();
        map.put("present", "value");
        map.put("nullValue", null);

        // Act & Assert: key present – returns the associated value
        Object presentResult = MapUtilities.getOrThrow(map, "present", new IllegalArgumentException("should not be thrown"));
        assertEquals("value", presentResult);

        // Act & Assert: key present with null value – returns null
        Object nullResult = MapUtilities.getOrThrow(map, "nullValue", new IllegalStateException("should not be thrown"));
        assertNull(nullResult);

        // Act & Assert: missing key – throws the supplied throwable
        try {
            MapUtilities.getOrThrow(map, "missing", new IllegalStateException("key not found"));
            fail("Expected IllegalStateException to be thrown for missing key");
        } catch (IllegalStateException e) {
            assertEquals("key not found", e.getMessage());
        }
    }
}
