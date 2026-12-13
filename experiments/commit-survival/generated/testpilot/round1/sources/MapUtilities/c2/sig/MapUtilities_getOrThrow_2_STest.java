package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class MapUtilities_getOrThrow_2_STest {

    @Test
    public void testGetOrThrow() {
        // Arrange: a map with a single entry
        Map<String, String> map = new HashMap<>();
        map.put("a", "value");

        // Act & Assert: key present – should return the associated value
        Object result = MapUtilities.getOrThrow(map, "a", new IllegalArgumentException("missing"));
        assertEquals("value", result);

        // Act & Assert: key absent – should throw the supplied throwable (the same instance)
        IllegalStateException expected = new IllegalStateException("not found");
        try {
            MapUtilities.getOrThrow(map, "b", expected);
            fail("Expected IllegalStateException to be thrown");
        } catch (IllegalStateException actual) {
            // The method should re‑throw the exact throwable instance supplied
            assertSame(expected, actual);
        }
    }
}
