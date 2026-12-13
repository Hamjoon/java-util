package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Comprehensive JUnit‑4 test suite for {@link Convention}.
 *
 * The test class follows the requested steps:
 * <ol>
 *   <li>List all public static methods.</li>
 *   <li>Provide a basic test that verifies the normal (non‑exception) behaviour.</li>
 *   <li>Identify edge‑cases and exception‑handling scenarios.</li>
 *   <li>Implement dedicated tests for those edge‑cases.</li>
 * </ol>
 *
 * All tests are self‑contained and use only the classes that appear in the
 * supplied source code or in the standard JDK.
 */
public class ConventionTest {

    /* --------------------------------------------------------------------- */
    /* 1. Public methods (signatures)                                        */
    /* --------------------------------------------------------------------- */
    // public static void throwIfNull(Object value, String message)
    // public static void throwIfNullOrEmpty(String value, String message)
    // public static void throwIfClassNotFound(String fullyQualifiedClassName, ClassLoader loader)
    // public static <K,V> void throwIfKeyExists(Map<K,V> map, K key, String message)
    // public static void throwIfFalse(boolean logic, String message)

    /* --------------------------------------------------------------------- */
    /* 2. Basic (happy‑path) tests                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testThrowIfNull_WithNonNullDoesNotThrow() {
        // No exception expected
        Convention.throwIfNull(new Object(), "should not throw");
    }

    @Test
    public void testThrowIfNullOrEmpty_WithNonEmptyStringDoesNotThrow() {
        Convention.throwIfNullOrEmpty("not empty", "should not throw");
    }

    @Test
    public void testThrowIfClassNotFound_WithExistingClassDoesNotThrow() {
        // Using the system class loader and a known class name.
        Convention.throwIfClassNotFound("java.lang.String", ClassLoader.getSystemClassLoader());
    }

    @Test
    public void testThrowIfKeyExists_WithAbsentKeyDoesNotThrow() {
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        Convention.throwIfKeyExists(map, "two", "key already present");
    }

    @Test
    public void testThrowIfFalse_WithTrueDoesNotThrow() {
        Convention.throwIfFalse(true, "should not throw");
    }

    /* --------------------------------------------------------------------- */
    /* 3. Edge‑case & exception handling tests                               */
    /* --------------------------------------------------------------------- */

    // ---- throwIfNull -----------------------------------------------------

    @Test
    public void testThrowIfNull_WithNullThrowsIllegalArgumentException() {
        String expectedMessage = "value is null";
        try {
            Convention.throwIfNull(null, expectedMessage);
            fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException ex) {
            assertEquals(expectedMessage, ex.getMessage());
        }
    }

    // ---- throwIfNullOrEmpty ------------------------------------------------

    @Test
    public void testThrowIfNullOrEmpty_WithNullStringThrows() {
        String expectedMessage = "null string";
        try {
            Convention.throwIfNullOrEmpty(null, expectedMessage);
            fail("Expected IllegalArgumentException for null string");
        } catch (IllegalArgumentException ex) {
            assertEquals(expectedMessage, ex.getMessage());
        }
    }

    @Test
    public void testThrowIfNullOrEmpty_WithEmptyStringThrows() {
        String expectedMessage = "empty string";
        try {
            Convention.throwIfNullOrEmpty("", expectedMessage);
            fail("Expected IllegalArgumentException for empty string");
        } catch (IllegalArgumentException ex) {
            assertEquals(expectedMessage, ex.getMessage());
        }
    }

    // ---- throwIfClassNotFound ----------------------------------------------

    @Test
    public void testThrowIfClassNotFound_WithNullClassNameThrows() {
        String expectedMessage = "fully qualified ClassName cannot be null or empty";
        try {
            Convention.throwIfClassNotFound(null, ClassLoader.getSystemClassLoader());
            fail("Expected IllegalArgumentException for null class name");
        } catch (IllegalArgumentException ex) {
            assertEquals(expectedMessage, ex.getMessage());
        }
    }

    @Test
    public void testThrowIfClassNotFound_WithEmptyClassNameThrows() {
        String expectedMessage = "fully qualified ClassName cannot be null or empty";
        try {
            Convention.throwIfClassNotFound("   ", ClassLoader.getSystemClassLoader());
            fail("Expected IllegalArgumentException for empty class name");
        } catch (IllegalArgumentException ex) {
            assertEquals(expectedMessage, ex.getMessage());
        }
    }

    @Test
    public void testThrowIfClassNotFound_WithNullClassLoaderThrows() {
        String expectedMessage = "loader cannot be null";
        try {
            Convention.throwIfClassNotFound("java.lang.String", null);
            fail("Expected IllegalArgumentException for null class loader");
        } catch (IllegalArgumentException ex) {
            assertEquals(expectedMessage, ex.getMessage());
        }
    }

    @Test
    public void testThrowIfClassNotFound_WithUnknownClassThrows() {
        String unknownClass = "com.cedarsoftware.util.DoesNotExist";
        String expectedMessage = "Unknown class: " + unknownClass + " was not found.";
        try {
            Convention.throwIfClassNotFound(unknownClass, ClassLoader.getSystemClassLoader());
            fail("Expected IllegalArgumentException for unknown class");
        } catch (IllegalArgumentException ex) {
            assertEquals(expectedMessage, ex.getMessage());
        }
    }

    // ---- throwIfKeyExists ---------------------------------------------------

    @Test
    public void testThrowIfKeyExists_WithNullMapThrows() {
        String expectedMessage = "map cannot be null";
        try {
            Convention.throwIfKeyExists(null, "key", expectedMessage);
            fail("Expected IllegalArgumentException for null map");
        } catch (IllegalArgumentException ex) {
            assertEquals(expectedMessage, ex.getMessage());
        }
    }

    @Test
    public void testThrowIfKeyExists_WithNullKeyThrows() {
        Map<String, Integer> map = new HashMap<>();
        String expectedMessage = "key cannot be null";
        try {
            Convention.throwIfKeyExists(map, null, expectedMessage);
            fail("Expected IllegalArgumentException for null key");
        } catch (IllegalArgumentException ex) {
            assertEquals(expectedMessage, ex.getMessage());
        }
    }

    @Test
    public void testThrowIfKeyExists_WithExistingKeyThrows() {
        Map<String, Integer> map = new HashMap<>();
        map.put("exists", 42);
        String expectedMessage = "duplicate key";
        try {
            Convention.throwIfKeyExists(map, "exists", expectedMessage);
            fail("Expected IllegalArgumentException for existing key");
        } catch (IllegalArgumentException ex) {
            assertEquals(expectedMessage, ex.getMessage());
        }
    }

    // ---- throwIfFalse -------------------------------------------------------

    @Test
    public void testThrowIfFalse_WithFalseThrows() {
        String expectedMessage = "logic failed";
        try {
            Convention.throwIfFalse(false, expectedMessage);
            fail("Expected IllegalArgumentException when logic is false");
        } catch (IllegalArgumentException ex) {
            assertEquals(expectedMessage, ex.getMessage());
        }
    }
}
