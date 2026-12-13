package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;

/**
 * Unit tests for {@link Convention}.
 */
public class ConventionTest {

    /* -----------------------------------------------------------
     * Tests for throwIfNull
     * ----------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfNull_WithNull_ThrowsException() {
        Convention.throwIfNull(null, "value must not be null");
    }

    @Test
    public void testThrowIfNull_WithNonNull_DoesNotThrow() {
        // No exception expected
        Convention.throwIfNull(new Object(), "should not matter");
    }

    /* -----------------------------------------------------------
     * Tests for throwIfNullOrEmpty
     * ----------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfNullOrEmpty_WithNull_ThrowsException() {
        Convention.throwIfNullOrEmpty(null, "string cannot be null or empty");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfNullOrEmpty_WithEmptyString_ThrowsException() {
        Convention.throwIfNullOrEmpty("", "string cannot be null or empty");
    }

    @Test
    public void testThrowIfNullOrEmpty_WithNonEmpty_DoesNotThrow() {
        Convention.throwIfNullOrEmpty("non-empty", "should not matter");
    }

    /* -----------------------------------------------------------
     * Tests for throwIfClassNotFound
     * ----------------------------------------------------------- */

    @Test
    public void testThrowIfClassNotFound_WithExistingClass_DoesNotThrow() {
        // Using a class that is guaranteed to exist in the JVM
        String className = "java.lang.String";
        ClassLoader loader = Thread.currentThread().getContextClassLoader();

        // Should not throw because java.lang.String exists
        Convention.throwIfClassNotFound(className, loader);
    }

    @Test
    public void testThrowIfClassNotFound_WithNonExistingClass_ThrowsException() {
        String bogusClassName = "com.cedarsoftware.util.DoesNotExist12345";
        ClassLoader loader = Thread.currentThread().getContextClassLoader();

        try {
            Convention.throwIfClassNotFound(bogusClassName, loader);
            fail("Expected IllegalArgumentException for unknown class");
        } catch (IllegalArgumentException ex) {
            assertThat(ex.getMessage(),
                    containsString("Unknown class: " + bogusClassName + " was not found."));
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfClassNotFound_WithNullClassName_ThrowsException() {
        Convention.throwIfClassNotFound(null, Thread.currentThread().getContextClassLoader());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfClassNotFound_WithEmptyClassName_ThrowsException() {
        Convention.throwIfClassNotFound("", Thread.currentThread().getContextClassLoader());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfClassNotFound_WithNullLoader_ThrowsException() {
        Convention.throwIfClassNotFound("java.lang.String", null);
    }

    /* -----------------------------------------------------------
     * Tests for throwIfKeyExists
     * ----------------------------------------------------------- */

    @Test
    public void testThrowIfKeyExists_KeyNotPresent_DoesNotThrow() {
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        Convention.throwIfKeyExists(map, "two", "Key already exists");
    }

    @Test
    public void testThrowIfKeyExists_KeyPresent_ThrowsException() {
        Map<String, Integer> map = new HashMap<>();
        map.put("key", 42);

        try {
            Convention.throwIfKeyExists(map, "key", "Duplicate key");
            fail("Expected IllegalArgumentException because key already exists");
        } catch (IllegalArgumentException ex) {
            assertEquals("Duplicate key", ex.getMessage());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfKeyExists_NullMap_ThrowsException() {
        Convention.throwIfKeyExists(null, "any", "map cannot be null");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfKeyExists_NullKey_ThrowsException() {
        Map<String, Integer> map = new HashMap<>();
        Convention.throwIfKeyExists(map, null, "key cannot be null");
    }

    /* -----------------------------------------------------------
     * Tests for throwIfFalse
     * ----------------------------------------------------------- */

    @Test
    public void testThrowIfFalse_WithTrue_DoesNotThrow() {
        Convention.throwIfFalse(true, "Should not throw");
    }

    @Test
    public void testThrowIfFalse_WithFalse_ThrowsException() {
        try {
            Convention.throwIfFalse(false, "Logic failed");
            fail("Expected IllegalArgumentException because logic was false");
        } catch (IllegalArgumentException ex) {
            assertEquals("Logic failed", ex.getMessage());
        }
    }
}
