package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Comprehensive JUnit‑4 test suite for {@link Convention}.
 */
public class ConventionTest {

    /* --------------------------------------------------------------------- *
     *  throwIfNull(Object, String)                                           *
     * --------------------------------------------------------------------- */

    @Test
    public void throwIfNull_WithNonNullValue_DoesNotThrow() {
        // No exception expected for a non‑null value
        Convention.throwIfNull(new Object(), "should not fail");
    }

    @Test
    public void throwIfNull_WithNullValue_ThrowsIllegalArgumentException() {
        final String expectedMessage = "value must not be null";
        try {
            Convention.throwIfNull(null, expectedMessage);
            fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException e) {
            assertEquals(expectedMessage, e.getMessage());
        }
    }

    /* --------------------------------------------------------------------- *
     *  throwIfNullOrEmpty(String, String)                                    *
     * --------------------------------------------------------------------- */

    @Test
    public void throwIfNullOrEmpty_WithValidString_DoesNotThrow() {
        Convention.throwIfNullOrEmpty("non‑empty", "should not fail");
    }

    @Test
    public void throwIfNullOrEmpty_WithNull_ThrowsIllegalArgumentException() {
        final String expectedMessage = "null is illegal";
        try {
            Convention.throwIfNullOrEmpty(null, expectedMessage);
            fail("Expected IllegalArgumentException for null string");
        } catch (IllegalArgumentException e) {
            assertEquals(expectedMessage, e.getMessage());
        }
    }

    @Test
    public void throwIfNullOrEmpty_WithEmptyString_ThrowsIllegalArgumentException() {
        final String expectedMessage = "empty is illegal";
        try {
            Convention.throwIfNullOrEmpty("", expectedMessage);
            fail("Expected IllegalArgumentException for empty string");
        } catch (IllegalArgumentException e) {
            assertEquals(expectedMessage, e.getMessage());
        }
    }

    /* --------------------------------------------------------------------- *
     *  throwIfClassNotFound(String, ClassLoader)                             *
     * --------------------------------------------------------------------- */

    @Test
    public void throwIfClassNotFound_WithExistingClass_DoesNotThrow() {
        // java.lang.String is guaranteed to exist
        Convention.throwIfClassNotFound("java.lang.String", ClassLoader.getSystemClassLoader());
    }

    @Test
    public void throwIfClassNotFound_WithNonExistingClass_ThrowsIllegalArgumentException() {
        final String bogusClass = "com.nonexistent.FooBarBaz";
        try {
            Convention.throwIfClassNotFound(bogusClass, ClassLoader.getSystemClassLoader());
            fail("Expected IllegalArgumentException for unknown class");
        } catch (IllegalArgumentException e) {
            String expectedPrefix = "Unknown class: " + bogusClass + " was not found.";
            assertEquals(expectedPrefix, e.getMessage());
        }
    }

    @Test
    public void throwIfClassNotFound_WithNullClassName_ThrowsIllegalArgumentException() {
        try {
            Convention.throwIfClassNotFound(null, ClassLoader.getSystemClassLoader());
            fail("Expected IllegalArgumentException for null class name");
        } catch (IllegalArgumentException e) {
            assertEquals("fully qualified ClassName cannot be null or empty", e.getMessage());
        }
    }

    @Test
    public void throwIfClassNotFound_WithEmptyClassName_ThrowsIllegalArgumentException() {
        try {
            Convention.throwIfClassNotFound("", ClassLoader.getSystemClassLoader());
            fail("Expected IllegalArgumentException for empty class name");
        } catch (IllegalArgumentException e) {
            assertEquals("fully qualified ClassName cannot be null or empty", e.getMessage());
        }
    }

    @Test
    public void throwIfClassNotFound_WithNullClassLoader_ThrowsIllegalArgumentException() {
        try {
            Convention.throwIfClassNotFound("java.lang.String", null);
            fail("Expected IllegalArgumentException for null class loader");
        } catch (IllegalArgumentException e) {
            assertEquals("loader cannot be null", e.getMessage());
        }
    }

    /* --------------------------------------------------------------------- *
     *  throwIfKeyExists(Map<K,V>, K, String)                                 *
     * --------------------------------------------------------------------- */

    @Test
    public void throwIfKeyExists_KeyAbsent_DoesNotThrow() {
        Map<String, Integer> map = new HashMap<>();
        map.put("existing", 1);
        Convention.throwIfKeyExists(map, "missing", "key should not exist");
    }

    @Test
    public void throwIfKeyExists_KeyPresent_ThrowsIllegalArgumentException() {
        Map<String, Integer> map = new HashMap<>();
        map.put("present", 42);
        final String expectedMessage = "duplicate key";

        try {
            Convention.throwIfKeyExists(map, "present", expectedMessage);
            fail("Expected IllegalArgumentException for existing key");
        } catch (IllegalArgumentException e) {
            assertEquals(expectedMessage, e.getMessage());
        }
    }

    @Test
    public void throwIfKeyExists_NullMap_ThrowsIllegalArgumentException() {
        try {
            Convention.throwIfKeyExists(null, "anyKey", "map is null");
            fail("Expected IllegalArgumentException for null map");
        } catch (IllegalArgumentException e) {
            assertEquals("map cannot be null", e.getMessage());
        }
    }

    @Test
    public void throwIfKeyExists_NullKey_ThrowsIllegalArgumentException() {
        Map<String, String> map = new HashMap<>();
        map.put("k", "v");
        try {
            Convention.throwIfKeyExists(map, null, "key is null");
            fail("Expected IllegalArgumentException for null key");
        } catch (IllegalArgumentException e) {
            assertEquals("key cannot be null", e.getMessage());
        }
    }

    /* --------------------------------------------------------------------- *
     *  throwIfFalse(boolean, String)                                         *
     * --------------------------------------------------------------------- */

    @Test
    public void throwIfFalse_WithTrue_DoesNotThrow() {
        Convention.throwIfFalse(true, "should not fail");
    }

    @Test
    public void throwIfFalse_WithFalse_ThrowsIllegalArgumentException() {
        final String expectedMessage = "condition failed";
        try {
            Convention.throwIfFalse(false, expectedMessage);
            fail("Expected IllegalArgumentException for false condition");
        } catch (IllegalArgumentException e) {
            assertEquals(expectedMessage, e.getMessage());
        }
    }
}
