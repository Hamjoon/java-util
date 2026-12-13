package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapUtilities_getOrThrow_2_SBTest {

    @Test
    public void testGetOrThrow() {
        // ----- happy path: key present -----
        Map<String, Integer> map = new HashMap<>();
        map.put("present", 42);
        IllegalStateException notUsed = new IllegalStateException("should not be thrown");
        Object result = MapUtilities.getOrThrow(map, "present", notUsed);
        assertEquals("Returned value should match the map entry", 42, result);

        // ----- key absent: supplied throwable should be thrown -----
        IllegalArgumentException expected = new IllegalArgumentException("key missing");
        try {
            MapUtilities.getOrThrow(map, "absent", expected);
            fail("Expected the supplied throwable to be thrown when key is absent");
        } catch (IllegalArgumentException e) {
            // The method re‑throws the exact instance supplied.
            assertSame("Thrown exception should be the same instance supplied", expected, e);
        }

        // ----- null map: should throw NullPointerException with correct message -----
        try {
            MapUtilities.getOrThrow(null, "any", new RuntimeException("unused"));
            fail("Expected NullPointerException when map is null");
        } catch (NullPointerException npe) {
            assertEquals("Map parameter cannot be null", npe.getMessage());
        }

        // ----- null throwable: should throw NullPointerException with correct message -----
        try {
            MapUtilities.getOrThrow(map, "any", null);
            fail("Expected NullPointerException when throwable is null");
        } catch (NullPointerException npe) {
            assertEquals("Throwable object cannot be null", npe.getMessage());
        }
    }
}
