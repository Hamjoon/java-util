package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Test suite for {@link Convention}.
 *
 * This class:
 * 1. Lists all public static methods of {@code Convention}.
 * 2. Provides a basic test for the normal (non‑exceptional) behaviour of each method.
 * 3. Provides additional tests that cover edge‑cases, null handling and expected
 *    {@link IllegalArgumentException}s.
 */
public class ConventionTest {

    /* ----------------------------------------------------------------------
     *  PUBLIC METHOD SIGNATURES (extracted from Convention.java)
     * ----------------------------------------------------------------------
     *
     * public static void throwIfNull(Object value, String message)
     * public static void throwIfNullOrEmpty(String value, String message)
     * public static void throwIfClassNotFound(String fullyQualifiedClassName, ClassLoader loader)
     * public static <K,V> void throwIfKeyExists(Map<K,V> map, K key, String message)
     * public static void throwIfFalse(boolean logic, String message)
     *
     */

    /* ----------------------------------------------------------------------
     *  BASIC FUNCTIONALITY TESTS
     * ---------------------------------------------------------------------- */

    @Test
    public void testThrowIfNull_WithNonNull_DoesNotThrow() {
        // should simply return when value is not null
        Convention.throwIfNull(new Object(), "must not be null");
    }

    @Test
    public void testThrowIfNullOrEmpty_WithNonEmptyString_DoesNotThrow() {
        Convention.throwIfNullOrEmpty("hello", "must not be empty");
    }

    @Test
    public void testThrowIfClassNotFound_WithExistingClass_DoesNotThrow() {
        // java.lang.String is guaranteed to exist in any standard JRE
        Convention.throwIfClassNotFound("java.lang.String", Convention.class.getClassLoader());
    }

    @Test
    public void testThrowIfKeyExists_KeyAbsent_DoesNotThrow() {
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        Convention.throwIfKeyExists(map, "two", "key already present");
    }

    @Test
    public void testThrowIfFalse_WithTrue_DoesNotThrow() {
        Convention.throwIfFalse(true, "logic failed");
    }

    /* ----------------------------------------------------------------------
     *  EDGE CASE / EXCEPTION HANDLING TESTS
     * ---------------------------------------------------------------------- */

    // ---- throwIfNull -----------------------------------------------------

    @Test
    public void testThrowIfNull_WithNull_ThrowsIllegalArgumentException() {
        String expectedMessage = "value is required";
        try {
            Convention.throwIfNull(null, expectedMessage);
            fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException e) {
            assertEquals(expectedMessage, e.getMessage());
        }
    }

    // ---- throwIfNullOrEmpty ------------------------------------------------

    @Test
    public void testThrowIfNullOrEmpty_WithNull_ThrowsIllegalArgumentException() {
        String expectedMessage = "null string not allowed";
        try {
            Convention.throwIfNullOrEmpty(null, expectedMessage);
            fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException e) {
            assertEquals(expectedMessage, e.getMessage());
        }
    }

    @Test
    public void testThrowIfNullOrEmpty_WithEmptyString_ThrowsIllegalArgumentException() {
        String expectedMessage = "empty string not allowed";
        try {
            Convention.throwIfNullOrEmpty("", expectedMessage);
            fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException e) {
            assertEquals(expectedMessage, e.getMessage());
        }
    }

    // ---- throwIfClassNotFound ----------------------------------------------

    @Test
    public void testThrowIfClassNotFound_WithNullClassName_ThrowsIllegalArgumentException() {
        String expectedMessage = "fully qualified ClassName cannot be null or empty";
        try {
            Convention.throwIfClassNotFound(null, Convention.class.getClassLoader());
            fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException e) {
            assertEquals(expectedMessage, e.getMessage());
        }
    }

    @Test
    public void testThrowIfClassNotFound_WithEmptyClassName_ThrowsIllegalArgumentException() {
        String expectedMessage = "fully qualified ClassName cannot be null or empty";
        try {
            Convention.throwIfClassNotFound("   ", Convention.class.getClassLoader());
            fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException e) {
            assertEquals(expectedMessage, e.getMessage());
        }
    }

    @Test
    public void testThrowIfClassNotFound_WithNullClassLoader_ThrowsIllegalArgumentException() {
        String expectedMessage = "loader cannot be null";
        try {
            Convention.throwIfClassNotFound("java.lang.String", null);
            fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException e) {
            assertEquals(expectedMessage, e.getMessage());
        }
    }

    @Test
    public void testThrowIfClassNotFound_WithUnknownClass_ThrowsIllegalArgumentException() {
        String bogusClass = "com.cedarsoftware.util.DoesNotExist";
        String expectedMessage = "Unknown class: " + bogusClass + " was not found.";
        try {
            Convention.throwIfClassNotFound(bogusClass, Convention.class.getClassLoader());
            fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException e) {
            assertEquals(expectedMessage, e.getMessage());
        }
    }

    // ---- throwIfKeyExists ---------------------------------------------------

    @Test
    public void testThrowIfKeyExists_WithNullMap_ThrowsIllegalArgumentException() {
        String expectedMessage = "map cannot be null";
        try {
            Convention.throwIfKeyExists(null, "key", "should not happen");
            fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException e) {
            assertEquals(expectedMessage, e.getMessage());
        }
    }

    @Test
    public void testThrowIfKeyExists_WithNullKey_ThrowsIllegalArgumentException() {
        Map<String, Integer> map = new HashMap<>();
        String expectedMessage = "key cannot be null";
        try {
            Convention.throwIfKeyExists(map, null, "should not happen");
            fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException e) {
            assertEquals(expectedMessage, e.getMessage());
        }
    }

    @Test
    public void testThrowIfKeyExists_WithExistingKey_ThrowsIllegalArgumentException() {
        Map<String, Integer> map = new HashMap<>();
        map.put("present", 42);
        String expectedMessage = "duplicate key not allowed";
        try {
            Convention.throwIfKeyExists(map, "present", expectedMessage);
            fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException e) {
            assertEquals(expectedMessage, e.getMessage());
        }
    }

    // ---- throwIfFalse -------------------------------------------------------

    @Test
    public void testThrowIfFalse_WithFalse_ThrowsIllegalArgumentException() {
        String expectedMessage = "condition failed";
        try {
            Convention.throwIfFalse(false, expectedMessage);
            fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException e) {
            assertEquals(expectedMessage, e.getMessage());
        }
    }

    // Additional sanity test: ensure that a true condition never throws
    @Test
    public void testThrowIfFalse_WithTrue_DoesNotThrow() {
        Convention.throwIfFalse(1 < 2, "should not throw");
    }
}
