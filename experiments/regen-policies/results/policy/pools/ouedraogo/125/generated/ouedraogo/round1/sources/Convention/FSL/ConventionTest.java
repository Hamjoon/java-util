package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Comprehensive JUnit‑4 test suite for {@link Convention}.
 */
public class ConventionTest {

    /* --------------------------------------------------------------------- */
    /*  throwIfNull                                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testThrowIfNull_WithNonNull_DoesNotThrow() {
        // Should simply return without an exception.
        Convention.throwIfNull(new Object(), "object must not be null");
    }

    @Test
    public void testThrowIfNull_WithNull_ThrowsIllegalArgumentException() {
        try {
            Convention.throwIfNull(null, "value is null");
            fail("Expected IllegalArgumentException to be thrown");
        } catch (IllegalArgumentException ex) {
            assertEquals("value is null", ex.getMessage());
        }
    }

    /* --------------------------------------------------------------------- */
    /*  throwIfNullOrEmpty                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testThrowIfNullOrEmpty_WithValidString_DoesNotThrow() {
        Convention.throwIfNullOrEmpty("non‑empty", "must not be empty");
    }

    @Test
    public void testThrowIfNullOrEmpty_WithNull_ThrowsIllegalArgumentException() {
        try {
            Convention.throwIfNullOrEmpty(null, "null string not allowed");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            assertEquals("null string not allowed", ex.getMessage());
        }
    }

    @Test
    public void testThrowIfNullOrEmpty_WithEmptyString_ThrowsIllegalArgumentException() {
        try {
            Convention.throwIfNullOrEmpty("", "empty string not allowed");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            assertEquals("empty string not allowed", ex.getMessage());
        }
    }

    /* --------------------------------------------------------------------- */
    /*  throwIfClassNotFound                                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testThrowIfClassNotFound_WithExistingClass_DoesNotThrow() {
        // java.lang.String definitely exists.
        Convention.throwIfClassNotFound("java.lang.String",
                Thread.currentThread().getContextClassLoader());
    }

    @Test
    public void testThrowIfClassNotFound_WithNullClassName_ThrowsIllegalArgumentException() {
        try {
            Convention.throwIfClassNotFound(null,
                    Thread.currentThread().getContextClassLoader());
            fail("Expected IllegalArgumentException for null class name");
        } catch (IllegalArgumentException ex) {
            assertEquals("fully qualified ClassName cannot be null or empty", ex.getMessage());
        }
    }

    @Test
    public void testThrowIfClassNotFound_WithEmptyClassName_ThrowsIllegalArgumentException() {
        try {
            Convention.throwIfClassNotFound("",
                    Thread.currentThread().getContextClassLoader());
            fail("Expected IllegalArgumentException for empty class name");
        } catch (IllegalArgumentException ex) {
            assertEquals("fully qualified ClassName cannot be null or empty", ex.getMessage());
        }
    }

    @Test
    public void testThrowIfClassNotFound_WithNullClassLoader_ThrowsIllegalArgumentException() {
        try {
            Convention.throwIfClassNotFound("java.lang.String", null);
            fail("Expected IllegalArgumentException for null class loader");
        } catch (IllegalArgumentException ex) {
            assertEquals("loader cannot be null", ex.getMessage());
        }
    }

    @Test
    public void testThrowIfClassNotFound_WithUnknownClass_ThrowsIllegalArgumentException() {
        String bogus = "com.cedarsoftware.util.DoesNotExist";
        try {
            Convention.throwIfClassNotFound(bogus,
                    Thread.currentThread().getContextClassLoader());
            fail("Expected IllegalArgumentException for unknown class");
        } catch (IllegalArgumentException ex) {
            assertEquals("Unknown class: " + bogus + " was not found.", ex.getMessage());
        }
    }

    /* --------------------------------------------------------------------- */
    /*  throwIfKeyExists                                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testThrowIfKeyExists_KeyAbsent_DoesNotThrow() {
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        Convention.throwIfKeyExists(map, "b", "key b already present");
    }

    @Test
    public void testThrowIfKeyExists_KeyPresent_ThrowsIllegalArgumentException() {
        Map<String, Integer> map = new HashMap<>();
        map.put("key", 42);
        try {
            Convention.throwIfKeyExists(map, "key", "duplicate key");
            fail("Expected IllegalArgumentException for existing key");
        } catch (IllegalArgumentException ex) {
            assertEquals("duplicate key", ex.getMessage());
        }
    }

    @Test
    public void testThrowIfKeyExists_NullMap_ThrowsIllegalArgumentException() {
        try {
            Convention.throwIfKeyExists(null, "any", "should fail");
            fail("Expected IllegalArgumentException for null map");
        } catch (IllegalArgumentException ex) {
            assertEquals("map cannot be null", ex.getMessage());
        }
    }

    @Test
    public void testThrowIfKeyExists_NullKey_ThrowsIllegalArgumentException() {
        Map<String, Integer> map = new HashMap<>();
        map.put("present", 1);
        try {
            Convention.throwIfKeyExists(map, null, "null key not allowed");
            fail("Expected IllegalArgumentException for null key");
        } catch (IllegalArgumentException ex) {
            assertEquals("key cannot be null", ex.getMessage());
        }
    }

    /* --------------------------------------------------------------------- */
    /*  throwIfFalse                                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testThrowIfFalse_WithTrue_DoesNotThrow() {
        Convention.throwIfFalse(true, "should not be thrown");
    }

    @Test
    public void testThrowIfFalse_WithFalse_ThrowsIllegalArgumentException() {
        try {
            Convention.throwIfFalse(false, "condition failed");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            assertEquals("condition failed", ex.getMessage());
        }
    }
}
