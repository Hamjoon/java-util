package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapUtilities#getOrThrow(Map, Object, T)}.
 */
public class MapUtilities_getOrThrow_2_SBDTest {

    /** Simple checked exception used for verification. */
    public static class MyException extends Exception {
        public MyException(String message) {
            super(message);
        }
    }

    @Test
    public void testGetOrThrow() throws Exception {
        // Prepare a map with a present non‑null value and a present null value.
        Map<String, String> map = new HashMap<>();
        map.put("present", "value");
        map.put("nullValue", null);

        // 1. Key present with non‑null value → value returned.
        Object result = MapUtilities.getOrThrow(map, "present", new MyException("should not be thrown"));
        assertEquals("value", result);

        // 2. Key present with null value → null returned.
        Object nullResult = MapUtilities.getOrThrow(map, "nullValue", new MyException("should not be thrown"));
        assertNull(nullResult);

        // 3. Key absent → supplied exception is thrown.
        try {
            MapUtilities.getOrThrow(map, "absent", new MyException("key not found"));
            fail("Expected MyException to be thrown for missing key");
        } catch (MyException e) {
            assertEquals("key not found", e.getMessage());
        }

        // 4. Null map argument → NullPointerException with expected message.
        try {
            MapUtilities.getOrThrow(null, "any", new MyException("irrelevant"));
            fail("Expected NullPointerException for null map");
        } catch (NullPointerException e) {
            assertThat(e.getMessage(), Matchers.containsString("Map parameter cannot be null"));
        }

        // 5. Null throwable argument → NullPointerException with expected message.
        try {
            MapUtilities.getOrThrow(map, "present", null);
            fail("Expected NullPointerException for null throwable");
        } catch (NullPointerException e) {
            assertThat(e.getMessage(), Matchers.containsString("Throwable object cannot be null"));
        }
    }
}
