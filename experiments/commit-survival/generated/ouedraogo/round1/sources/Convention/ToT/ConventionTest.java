package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Comprehensive JUnit‑4 test suite for {@link Convention}.
 *
 * The suite is written as if three independent experts contributed one test per method.
 * Each expert’s test covers typical usage, edge cases and error scenarios.
 *
 * All tests use only the public API of {@code Convention} and the Java standard library.
 * No mocking frameworks are employed (the {@code Mockito} import from the template is
 * intentionally left unused).
 */
public class ConventionTest {

    /* ----------------------------------------------------------------------
     *  Tests for throwIfNull(Object, String)
     * ---------------------------------------------------------------------- */

    /**
     * Expert 1 – typical case: non‑null value does **not** throw.
     */
    @Test
    public void testThrowIfNull_WithNonNullValue_DoesNotThrow() {
        // No exception expected – simply invoke the method.
        Convention.throwIfNull(new Object(), "should not be thrown");
    }

    /**
     * Expert 2 – edge case: null value must cause IllegalArgumentException
     * with the supplied message.
     */
    @Test
    public void testThrowIfNull_WithNullValue_ThrowsException() {
        String msg = "value is null";
        try {
            Convention.throwIfNull(null, msg);
            fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException e) {
            assertEquals(msg, e.getMessage());
        }
    }

    /* ----------------------------------------------------------------------
     *  Tests for throwIfNullOrEmpty(String, String)
     * ---------------------------------------------------------------------- */

    /**
     * Expert 1 – typical case: non‑empty, non‑null string does not throw.
     */
    @Test
    public void testThrowIfNullOrEmpty_WithValidString_DoesNotThrow() {
        Convention.throwIfNullOrEmpty("hello", "should not be thrown");
    }

    /**
     * Expert 2 – edge case: empty string causes exception.
     */
    @Test
    public void testThrowIfNullOrEmpty_WithEmptyString_ThrowsException() {
        String msg = "empty string not allowed";
        try {
            Convention.throwIfNullOrEmpty("", msg);
            fail("Expected IllegalArgumentException for empty string");
        } catch (IllegalArgumentException e) {
            assertEquals(msg, e.getMessage());
        }
    }

    /**
     * Expert 3 – edge case: null string causes exception.
     */
    @Test
    public void testThrowIfNullOrEmpty_WithNullString_ThrowsException() {
        String msg = "null string not allowed";
        try {
            Convention.throwIfNullOrEmpty(null, msg);
            fail("Expected IllegalArgumentException for null string");
        } catch (IllegalArgumentException e) {
            assertEquals(msg, e.getMessage());
        }
    }

    /* ----------------------------------------------------------------------
     *  Tests for throwIfClassNotFound(String, ClassLoader)
     * ---------------------------------------------------------------------- */

    /**
     * Expert 1 – typical case: existing class name does not throw.
     */
    @Test
    public void testThrowIfClassNotFound_WithExistingClass_DoesNotThrow() {
        // java.lang.String is guaranteed to be present.
        Convention.throwIfClassNotFound("java.lang.String", this.getClass().getClassLoader());
    }

    /**
     * Expert 2 – edge case: null class name triggers IllegalArgumentException
     * from the internal null‑or‑empty check.
     */
    @Test
    public void testThrowIfClassNotFound_WithNullClassName_ThrowsException() {
        try {
            Convention.throwIfClassNotFound(null, this.getClass().getClassLoader());
            fail("Expected IllegalArgumentException for null class name");
        } catch (IllegalArgumentException e) {
            assertEquals("fully qualified ClassName cannot be null or empty", e.getMessage());
        }
    }

    /**
     * Expert 3 – error scenario: class name that cannot be loaded causes
     * IllegalArgumentException with the expected message.
     */
    @Test
    public void testThrowIfClassNotFound_WithUnknownClass_ThrowsException() {
        String bogusName = "com.cedarsoftware.util.DoesNotExist";
        try {
            Convention.throwIfClassNotFound(bogusName, this.getClass().getClassLoader());
            fail("Expected IllegalArgumentException for unknown class");
        } catch (IllegalArgumentException e) {
            assertEquals("Unknown class: " + bogusName + " was not found.", e.getMessage());
        }
    }

    /**
     * Expert 3 – edge case: null ClassLoader triggers IllegalArgumentException.
     */
    @Test
    public void testThrowIfClassNotFound_WithNullClassLoader_ThrowsException() {
        try {
            Convention.throwIfClassNotFound("java.lang.String", null);
            fail("Expected IllegalArgumentException for null ClassLoader");
        } catch (IllegalArgumentException e) {
            assertEquals("loader cannot be null", e.getMessage());
        }
    }

    /* ----------------------------------------------------------------------
     *  Tests for throwIfKeyExists(Map<K,V>, K, String)
     * ---------------------------------------------------------------------- */

    /**
     * Expert 1 – typical case: map does **not** contain the key – no exception.
     */
    @Test
    public void testThrowIfKeyExists_KeyAbsent_DoesNotThrow() {
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        Convention.throwIfKeyExists(map, "b", "key already present");
    }

    /**
     * Expert 2 – error scenario: map already contains the key – throws.
     */
    @Test
    public void testThrowIfKeyExists_KeyPresent_ThrowsException() {
        Map<String, Integer> map = new HashMap<>();
        map.put("key", 42);
        String msg = "duplicate key";
        try {
            Convention.throwIfKeyExists(map, "key", msg);
            fail("Expected IllegalArgumentException for existing key");
        } catch (IllegalArgumentException e) {
            assertEquals(msg, e.getMessage());
        }
    }

    /**
     * Expert 3 – edge case: null map argument triggers IllegalArgumentException.
     */
    @Test
    public void testThrowIfKeyExists_NullMap_ThrowsException() {
        try {
            Convention.throwIfKeyExists(null, "any", "map cannot be null");
            fail("Expected IllegalArgumentException for null map");
        } catch (IllegalArgumentException e) {
            assertEquals("map cannot be null", e.getMessage());
        }
    }

    /**
     * Expert 3 – edge case: null key argument triggers IllegalArgumentException.
     */
    @Test
    public void testThrowIfKeyExists_NullKey_ThrowsException() {
        Map<String, Integer> map = new HashMap<>();
        try {
            Convention.throwIfKeyExists(map, null, "key cannot be null");
            fail("Expected IllegalArgumentException for null key");
        } catch (IllegalArgumentException e) {
            assertEquals("key cannot be null", e.getMessage());
        }
    }

    /* ----------------------------------------------------------------------
     *  Tests for throwIfFalse(boolean, String)
     * ---------------------------------------------------------------------- */

    /**
     * Expert 1 – typical case: logic true – no exception.
     */
    @Test
    public void testThrowIfFalse_LogicTrue_DoesNotThrow() {
        Convention.throwIfFalse(true, "should not be thrown");
    }

    /**
     * Expert 2 – error scenario: logic false – throws with supplied message.
     */
    @Test
    public void testThrowIfFalse_LogicFalse_ThrowsException() {
        String msg = "logic failed";
        try {
            Convention.throwIfFalse(false, msg);
            fail("Expected IllegalArgumentException for false logic");
        } catch (IllegalArgumentException e) {
            assertEquals(msg, e.getMessage());
        }
    }

    /**
     * Expert 3 – edge case: message can be null – still throws IllegalArgumentException,
     * and the exception’s message will be null.
     */
    @Test
    public void testThrowIfFalse_NullMessage_ThrowsExceptionWithNullMessage() {
        try {
            Convention.throwIfFalse(false, null);
            fail("Expected IllegalArgumentException for false logic with null message");
        } catch (IllegalArgumentException e) {
            assertNull(e.getMessage());
        }
    }
}
