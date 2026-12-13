package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

public class MapUtilities_getOrThrow_2_SDTest {

    @Test
    public void testGetOrThrow() throws Exception {
        // Arrange: a map with a present non‑null value and a present null value
        Map<String, String> map = new HashMap<>();
        map.put("a", "value");
        map.put("b", null);

        // Act & Assert: key present with non‑null value
        Object resultA = MapUtilities.getOrThrow(map, "a", new IllegalArgumentException("key a missing"));
        assertEquals("value", resultA);

        // Act & Assert: key present with null value
        Object resultB = MapUtilities.getOrThrow(map, "b", new IllegalStateException("key b missing"));
        assertNull(resultB);

        // Act & Assert: key absent – the supplied throwable must be thrown
        try {
            MapUtilities.getOrThrow(map, "c", new RuntimeException("key c missing"));
            fail("Expected RuntimeException to be thrown for missing key");
        } catch (RuntimeException e) {
            assertEquals("key c missing", e.getMessage());
        }
    }
}
