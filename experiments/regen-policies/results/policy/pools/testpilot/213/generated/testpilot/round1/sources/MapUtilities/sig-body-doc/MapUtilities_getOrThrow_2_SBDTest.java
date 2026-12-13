package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class MapUtilities_getOrThrow_2_SBDTest {

    @Test
    public void testGetOrThrow() {
        // ----- Normal retrieval -----
        Map<String, String> map = new HashMap<>();
        map.put("present", "value");
        map.put("nullValue", null);

        // key present, non‑null value
        Object result = MapUtilities.getOrThrow(map, "present", new IllegalArgumentException("should not be thrown"));
        assertEquals("value", result);

        // key present, null value
        Object nullResult = MapUtilities.getOrThrow(map, "nullValue", new IllegalArgumentException("should not be thrown"));
        assertNull(nullResult);

        // ----- Missing key throws supplied throwable -----
        IllegalStateException missingKeyException = new IllegalStateException("key missing");
        try {
            MapUtilities.getOrThrow(map, "absent", missingKeyException);
            fail("Expected IllegalStateException to be thrown");
        } catch (IllegalStateException e) {
            // verify that the exact throwable instance is thrown
            assertSame(missingKeyException, e);
        }

        // ----- Null map throws NullPointerException -----
        try {
            MapUtilities.getOrThrow(null, "any", new RuntimeException("should not be thrown"));
            fail("Expected NullPointerException for null map");
        } catch (NullPointerException e) {
            assertEquals("Map parameter cannot be null", e.getMessage());
        }

        // ----- Null throwable throws NullPointerException -----
        try {
            MapUtilities.getOrThrow(map, "present", null);
            fail("Expected NullPointerException for null throwable");
        } catch (NullPointerException e) {
            assertEquals("Throwable object cannot be null", e.getMessage());
        }
    }
}
