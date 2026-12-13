package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Unit tests for {@link Convention}.
 *
 * These tests cover every public static method in the Convention class,
 * exercising both the “happy path” (no exception) and the error paths
 * (IllegalArgumentException with the expected message).
 */
public class ConventionTest {

    /*--------------------------------------------------------------------
     * Tests for throwIfNull
     *--------------------------------------------------------------------*/

    @Test
    public void throwIfNull_WithNonNullValue_DoesNotThrow() {
        // No exception should be thrown for a non‑null value.
        Convention.throwIfNull(new Object(), "must not be null");
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwIfNull_WithNullValue_ThrowsException() {
        // The method must throw IllegalArgumentException with the supplied message.
        Convention.throwIfNull(null, "value is null");
    }

    @Test
    public void throwIfNull_ExceptionMessageMatchesProvidedMessage() {
        String expectedMessage = "custom null message";
        try {
            Convention.throwIfNull(null, expectedMessage);
            fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException ex) {
            assertEquals(expectedMessage, ex.getMessage());
        }
    }

    /*--------------------------------------------------------------------
     * Tests for throwIfNullOrEmpty
     *--------------------------------------------------------------------*/

    @Test
    public void throwIfNullOrEmpty_WithNonEmptyString_DoesNotThrow() {
        Convention.throwIfNullOrEmpty("non‑empty", "should not fail");
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwIfNullOrEmpty_WithNullString_ThrowsException() {
        Convention.throwIfNullOrEmpty(null, "null string not allowed");
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwIfNullOrEmpty_WithEmptyString_ThrowsException() {
        Convention.throwIfNullOrEmpty("", "empty string not allowed");
    }

    @Test
    public void throwIfNullOrEmpty_ExceptionMessageMatchesProvidedMessage() {
        String expectedMessage = "my custom message";
        try {
            Convention.throwIfNullOrEmpty("", expectedMessage);
            fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException ex) {
            assertEquals(expectedMessage, ex.getMessage());
        }
    }

    /*--------------------------------------------------------------------
     * Tests for throwIfClassNotFound
     *--------------------------------------------------------------------*/

    @Test
    public void throwIfClassNotFound_WithExistingClass_DoesNotThrow() {
        // Use a class that is guaranteed to exist in the JDK.
        String className = "java.lang.String";
        ClassLoader loader = Thread.currentThread().getContextClassLoader();
        Convention.throwIfClassNotFound(className, loader);
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwIfClassNotFound_WithNullClassName_ThrowsException() {
        Convention.throwIfClassNotFound(null, Thread.currentThread().getContextClassLoader());
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwIfClassNotFound_WithEmptyClassName_ThrowsException() {
        Convention.throwIfClassNotFound("", Thread.currentThread().getContextClassLoader());
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwIfClassNotFound_WithNullLoader_ThrowsException() {
        Convention.throwIfClassNotFound("java.lang.String", null);
    }

    @Test
    public void throwIfClassNotFound_WithNonexistentClass_ThrowsExceptionWithCorrectMessage() {
        String bogusClass = "com.cedarsoftware.util.DoesNotExist";
        ClassLoader loader = Thread.currentThread().getContextClassLoader();
        try {
            Convention.throwIfClassNotFound(bogusClass, loader);
            fail("Expected IllegalArgumentException was not thrown for unknown class");
        } catch (IllegalArgumentException ex) {
            String expectedStart = "Unknown class: " + bogusClass + " was not found.";
            assertEquals(expectedStart, ex.getMessage());
        }
    }

    /*--------------------------------------------------------------------
     * Tests for throwIfKeyExists
     *--------------------------------------------------------------------*/

    @Test
    public void throwIfKeyExists_KeyAbsent_DoesNotThrow() {
        Map<String, Integer> map = new HashMap<>();
        map.put("existing", 1);
        Convention.throwIfKeyExists(map, "missing", "key already present");
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwIfKeyExists_KeyPresent_ThrowsException() {
        Map<String, Integer> map = new HashMap<>();
        map.put("key", 42);
        Convention.throwIfKeyExists(map, "key", "duplicate key");
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwIfKeyExists_NullMap_ThrowsException() {
        Convention.throwIfKeyExists(null, "anyKey", "map cannot be null");
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwIfKeyExists_NullKey_ThrowsException() {
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        Convention.throwIfKeyExists(map, null, "key cannot be null");
    }

    @Test
    public void throwIfKeyExists_ExceptionMessageMatchesProvidedMessage() {
        Map<String, String> map = new HashMap<>();
        map.put("dup", "value");
        String expectedMessage = "duplicate entry not allowed";
        try {
            Convention.throwIfKeyExists(map, "dup", expectedMessage);
            fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException ex) {
            assertEquals(expectedMessage, ex.getMessage());
        }
    }

    /*--------------------------------------------------------------------
     * Tests for throwIfFalse
     *--------------------------------------------------------------------*/

    @Test
    public void throwIfFalse_WithTrueLogic_DoesNotThrow() {
        Convention.throwIfFalse(true, "should not fail");
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwIfFalse_WithFalseLogic_ThrowsException() {
        Convention.throwIfFalse(false, "logic evaluated to false");
    }

    @Test
    public void throwIfFalse_ExceptionMessageMatchesProvidedMessage() {
        String expectedMessage = "my false condition";
        try {
            Convention.throwIfFalse(false, expectedMessage);
            fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException ex) {
            assertEquals(expectedMessage, ex.getMessage());
        }
    }
}
