package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class MapUtilities_getOrThrow_2_STest {

    @Test
    public void testGetOrThrow() {
        // Arrange: a map with a known entry
        Map<Object, Object> map = new HashMap<>();
        map.put("a", "value");

        // Act & Assert: key present – should return the associated value
        Object result = MapUtilities.getOrThrow(map, "a", new IllegalArgumentException("missing"));
        assertEquals("value", result);

        // Act & Assert: key absent – should throw the supplied throwable (same instance)
        IllegalStateException supplied = new IllegalStateException("not found");
        try {
            MapUtilities.getOrThrow(map, "b", supplied);
            fail("Expected IllegalStateException to be thrown");
        } catch (IllegalStateException e) {
            assertSame("The thrown exception should be the exact instance supplied", supplied, e);
        }
    }
}
