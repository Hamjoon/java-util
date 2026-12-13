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
public class MapUtilities_getOrThrow_2_SBDTest {

    @Test
    public void testGetOrThrow() {
        // ----- Normal operation: key present, value non‑null -----
        Map<String, String> map = new HashMap<>();
        map.put("a", "value");
        String result = (String) MapUtilities.getOrThrow(map, "a", new IllegalArgumentException("missing"));
        assertThat(result, Matchers.is("value"));

        // ----- Normal operation: key present, value null -----
        map.put("b", null);
        Object nullResult = MapUtilities.getOrThrow(map, "b", new IllegalStateException("missing"));
        assertNull(nullResult);

        // ----- Missing key: supplied throwable must be thrown -----
        IllegalStateException toThrow = new IllegalStateException("key not found");
        try {
            MapUtilities.getOrThrow(map, "c", toThrow);
            fail("Expected IllegalStateException to be thrown");
        } catch (IllegalStateException e) {
            // The same instance should be propagated
            assertSame(toThrow, e);
            assertThat(e.getMessage(), Matchers.is("key not found"));
        }

        // ----- Null map argument -----
        try {
            MapUtilities.getOrThrow(null, "a", new RuntimeException("oops"));
            fail("Expected NullPointerException for null map");
        } catch (NullPointerException e) {
            assertThat(e.getMessage(), Matchers.is("Map parameter cannot be null"));
        }

        // ----- Null throwable argument -----
        try {
            MapUtilities.getOrThrow(map, "a", null);
            fail("Expected NullPointerException for null throwable");
        } catch (NullPointerException e) {
            assertThat(e.getMessage(), Matchers.is("Throwable object cannot be null"));
        }
    }
}
