package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class MapUtilities_getOrThrow_2_SBDTest {

    @Test
    public void testGetOrThrow() {
        // ----- normal retrieval -------------------------------------------------
        Map<String, String> map = new HashMap<>();
        map.put("present", "found");
        map.put("nullValue", null);

        // key present, non‑null value
        Object result1 = MapUtilities.getOrThrow(map, "present", new IllegalArgumentException("missing"));
        assertEquals("found", result1);

        // key present, null value
        Object result2 = MapUtilities.getOrThrow(map, "nullValue", new IllegalStateException("missing"));
        assertNull(result2);

        // ----- missing key -----------------------------------------------------
        try {
            MapUtilities.getOrThrow(map, "absent", new IllegalArgumentException("key not found"));
            fail("Expected IllegalArgumentException for missing key");
        } catch (IllegalArgumentException e) {
            assertEquals("key not found", e.getMessage());
        }

        // ----- null map ---------------------------------------------------------
        try {
            MapUtilities.getOrThrow(null, "any", new RuntimeException("should not matter"));
            fail("Expected NullPointerException for null map");
        } catch (NullPointerException e) {
            assertEquals("Map parameter cannot be null", e.getMessage());
        }

        // ----- null throwable ---------------------------------------------------
        try {
            MapUtilities.getOrThrow(map, "present", null);
            fail("Expected NullPointerException for null throwable");
        } catch (NullPointerException e) {
            assertEquals("Throwable object cannot be null", e.getMessage());
        }
    }
}
