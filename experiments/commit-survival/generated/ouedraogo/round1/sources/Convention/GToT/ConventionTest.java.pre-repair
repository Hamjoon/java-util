package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * JUnit‑4 test suite for {@link Convention}.
 *
 * The suite is organized as follows:
 * <ul>
 *   <li>Verification of the “happy path” – methods complete without throwing.</li>
 *   <li>Verification of expected {@link IllegalArgumentException} for invalid inputs.</li>
 *   <li>Edge‑case coverage (null values, empty strings, missing map entries, etc.).</li>
 * </ul>
 */
public class ConventionTest {

    /* --------------------------------------------------------------------- *
     *  throwIfNull(Object, String)                                           *
     * --------------------------------------------------------------------- */

    @Test
    public void throwIfNull_WithNonNullValue_DoesNotThrow() {
        // normal use – no exception expected
        Convention.throwIfNull(new Object(), "should not be thrown");
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwIfNull_WithNullValue_ThrowsException() {
        Convention.throwIfNull(null, "value is null");
    }

    @Test
    public void throwIfNull_ExceptionMessageIsPreserved() {
        String msg = "custom null message";
        try {
            Convention.throwIfNull(null, msg);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            assertEquals(msg, ex.getMessage());
        }
    }

    /* --------------------------------------------------------------------- *
     *  throwIfNullOrEmpty(String, String)                                    *
     * --------------------------------------------------------------------- */

    @Test
    public void throwIfNullOrEmpty_WithValidString_DoesNotThrow() {
        Convention.throwIfNullOrEmpty("hello", "should not be thrown");
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwIfNullOrEmpty_WithNullString_ThrowsException() {
        Convention.throwIfNullOrEmpty(null, "null string");
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwIfNullOrEmpty_WithEmptyString_ThrowsException() {
        Convention.throwIfNullOrEmpty("", "empty string");
    }

    @Test
    public void throwIfNullOrEmpty_ExceptionMessageIsPreserved() {
        String msg = "empty or null";
        try {
            Convention.throwIfNullOrEmpty("", msg);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            assertEquals(msg, ex.getMessage());
        }
    }

    /* --------------------------------------------------------------------- *
     *  throwIfClassNotFound(String, ClassLoader)                             *
     * --------------------------------------------------------------------- */

    @Test
    public void throwIfClassNotFound_WithValidClass_DoesNotThrow() {
        // java.lang.String definitely exists – the utility should locate it.
        Convention.throwIfClassNotFound("java.lang.String", this.getClass().getClassLoader());
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwIfClassNotFound_WithNullClassName_ThrowsException() {
        Convention.throwIfClassNotFound(null, this.getClass().getClassLoader());
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwIfClassNotFound_WithEmptyClassName_ThrowsException() {
        Convention.throwIfClassNotFound("", this.getClass().getClassLoader());
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwIfClassNotFound_WithNullClassLoader_ThrowsException() {
        Convention.throwIfClassNotFound("java.lang.String", null);
    }

    @Test
    public void throwIfClassNotFound_WithNonExistentClass_ThrowsException() {
        String bogusName = "com.this.class.DoesNotExist";
        try {
            Convention.throwIfClassNotFound(bogusName, this.getClass().getClassLoader());
            fail("Expected IllegalArgumentException for unknown class");
        } catch (IllegalArgumentException ex) {
            assertTrue(ex.getMessage().contains(bogusName));
        }
    }

    /* --------------------------------------------------------------------- *
     *  throwIfKeyExists(Map<K,V>, K, String)                                 *
     * --------------------------------------------------------------------- */

    @Test
    public void throwIfKeyExists_KeyAbsent_DoesNotThrow() {
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        Convention.throwIfKeyExists(map, "two", "key already present");
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwIfKeyExists_KeyPresent_ThrowsException() {
        Map<String, Integer> map = new HashMap<>();
        map.put("key", 42);
        Convention.throwIfKeyExists(map, "key", "duplicate key");
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwIfKeyExists_NullMap_ThrowsException() {
        Convention.throwIfKeyExists(null, "any", "map cannot be null");
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwIfKeyExists_NullKey_ThrowsException() {
        Map<String, Integer> map = new HashMap<>();
        map.put("present", 1);
        Convention.throwIfKeyExists(map, null, "key cannot be null");
    }

    @Test
    public void throwIfKeyExists_ExceptionMessageIsPreserved() {
        Map<String, String> map = new HashMap<>();
        map.put("a", "alpha");
        String msg = "key 'a' already exists";
        try {
            Convention.throwIfKeyExists(map, "a", msg);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            assertEquals(msg, ex.getMessage());
        }
    }

    /* --------------------------------------------------------------------- *
     *  throwIfFalse(boolean, String)                                         *
     * --------------------------------------------------------------------- */

    @Test
    public void throwIfFalse_WithTrueLogic_DoesNotThrow() {
        Convention.throwIfFalse(true, "should not be thrown");
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwIfFalse_WithFalseLogic_ThrowsException() {
        Convention.throwIfFalse(false, "logic failed");
    }

    @Test
    public void throwIfFalse_ExceptionMessageIsPreserved() {
        String msg = "failed assertion";
        try {
            Convention.throwIfFalse(false, msg);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ex) {
            assertEquals(msg, ex.getMessage());
        }
    }
}
