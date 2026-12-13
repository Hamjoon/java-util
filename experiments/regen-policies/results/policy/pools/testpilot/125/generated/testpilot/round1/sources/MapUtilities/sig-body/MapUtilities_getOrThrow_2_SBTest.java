package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapUtilities#getOrThrow(Map, Object, Throwable)}.
 */
public class MapUtilities_getOrThrow_2_SBTest {

    @Test
    public void testGetOrThrow() {
        // ----- happy path: key present -----
        Map<String, String> map = new HashMap<>();
        map.put("present", "found");
        Object result = MapUtilities.getOrThrow(map, "present", new IllegalArgumentException("should not be thrown"));
        assertEquals("found", result);

        // ----- key absent: supplied throwable is thrown -----
        IllegalStateException missingKeyException = new IllegalStateException("key missing");
        try {
            MapUtilities.getOrThrow(map, "absent", missingKeyException);
            fail("Expected IllegalStateException to be thrown for missing key");
        } catch (IllegalStateException e) {
            // verify that the exact instance we passed is the one that propagates
            assertSame(missingKeyException, e);
        }

        // ----- null map: NullPointerException -----
        try {
            MapUtilities.getOrThrow(null, "any", new RuntimeException("dummy"));
            fail("Expected NullPointerException for null map");
        } catch (NullPointerException e) {
            assertThat(e.getMessage(), Matchers.containsString("Map parameter cannot be null"));
        }

        // ----- null throwable: NullPointerException -----
        try {
            MapUtilities.getOrThrow(map, "any", null);
            fail("Expected NullPointerException for null throwable");
        } catch (NullPointerException e) {
            assertThat(e.getMessage(), Matchers.containsString("Throwable object cannot be null"));
        }
    }
}
