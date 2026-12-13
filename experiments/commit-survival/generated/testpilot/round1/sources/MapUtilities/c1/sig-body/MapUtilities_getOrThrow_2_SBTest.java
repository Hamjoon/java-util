package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapUtilities#getOrThrow(Map, Object, T)}.
 */
public class MapUtilities_getOrThrow_2_SBTest {

    @Test
    public void testGetOrThrow() {
        // 1. Normal case – key present
        Map<String, Integer> map = new HashMap<>();
        map.put("answer", 42);
        Object result = MapUtilities.getOrThrow(map, "answer", new IllegalStateException("should not be thrown"));
        assertEquals("Returned value should match the stored value", 42, result);

        // 2. Missing key – supplied throwable must be thrown (same instance)
        IllegalArgumentException supplied = new IllegalArgumentException("missing key");
        try {
            MapUtilities.getOrThrow(map, "missing", supplied);
            fail("Expected the supplied IllegalArgumentException to be thrown");
        } catch (IllegalArgumentException e) {
            assertSame("The thrown exception should be the exact instance supplied", supplied, e);
        }

        // 3. Null map – should throw NullPointerException with correct message
        try {
            MapUtilities.getOrThrow(null, "any", new RuntimeException("unused"));
            fail("Expected NullPointerException for null map");
        } catch (NullPointerException npe) {
            assertThat(npe.getMessage(), Matchers.containsString("Map parameter cannot be null"));
        }

        // 4. Null throwable – should throw NullPointerException with correct message
        try {
            MapUtilities.getOrThrow(map, "any", null);
            fail("Expected NullPointerException for null throwable");
        } catch (NullPointerException npe) {
            assertThat(npe.getMessage(), Matchers.containsString("Throwable object cannot be null"));
        }
    }
}
