package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class MapUtilities_getOrThrow_2_STest {

    @Test
    public void testGetOrThrow() {
        // Arrange: a map with a single entry
        Map<String, String> map = new HashMap<>();
        map.put("presentKey", "expectedValue");

        // Act & Assert: key is present – should return the associated value
        Object result = MapUtilities.getOrThrow(map, "presentKey", new IllegalArgumentException("should not be thrown"));
        assertEquals("expectedValue", result);

        // Act & Assert: key is absent – should throw the supplied throwable
        IllegalStateException thrown = new IllegalStateException("key missing");
        try {
            MapUtilities.getOrThrow(map, "absentKey", thrown);
            fail("Expected the supplied IllegalStateException to be thrown");
        } catch (IllegalStateException e) {
            // Verify that the thrown exception is the exact instance we passed in
            assertSame("The thrown exception should be the same instance supplied to getOrThrow", thrown, e);
            assertEquals("key missing", e.getMessage());
        }
    }
}
