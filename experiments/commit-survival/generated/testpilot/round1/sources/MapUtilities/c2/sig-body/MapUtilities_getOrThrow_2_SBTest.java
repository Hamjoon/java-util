package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.HashMap;
import java.util.Map;

public class MapUtilities_getOrThrow_2_SBTest {

    @Test
    public void testGetOrThrow() {
        // Prepare a non‑empty map
        Map<String, Integer> map = new HashMap<>();
        map.put("present", 42);

        // 1. When the key exists, the value is returned
        Object value = MapUtilities.getOrThrow(map, "present", new IllegalStateException("should not be thrown"));
        assertEquals(42, value);

        // 2. When the key is missing, the supplied throwable is thrown (same instance)
        IllegalArgumentException missingKeyException = new IllegalArgumentException("key missing");
        try {
            MapUtilities.getOrThrow(map, "absent", missingKeyException);
            fail("Expected the supplied IllegalArgumentException to be thrown");
        } catch (IllegalArgumentException e) {
            assertSame("The thrown exception should be the exact instance supplied", missingKeyException, e);
        }

        // 3. Null map argument results in NullPointerException with the correct message
        try {
            MapUtilities.getOrThrow(null, "any", new RuntimeException("unused"));
            fail("Expected NullPointerException for null map");
        } catch (NullPointerException npe) {
            assertThat(npe.getMessage(), Matchers.containsString("Map parameter cannot be null"));
        }

        // 4. Null throwable argument results in NullPointerException with the correct message
        try {
            MapUtilities.getOrThrow(map, "present", null);
            fail("Expected NullPointerException for null throwable");
        } catch (NullPointerException npe) {
            assertThat(npe.getMessage(), Matchers.containsString("Throwable object cannot be null"));
        }
    }
}
