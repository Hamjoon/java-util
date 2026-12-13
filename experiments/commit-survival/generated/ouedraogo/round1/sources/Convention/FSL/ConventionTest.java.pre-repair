package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class ConventionTest {

    // ----------------------------------------------------------------------
    // Tests for throwIfNull
    // ----------------------------------------------------------------------
    @Test
    public void testThrowIfNull_WithNonNull_DoesNotThrow() {
        // Should simply return without exception
        Convention.throwIfNull(new Object(), "object must not be null");
    }

    @Test
    public void testThrowIfNull_WithNull_ThrowsIllegalArgumentException() {
        try {
            Convention.throwIfNull(null, "value is null");
            fail("Expected IllegalArgumentException to be thrown");
        } catch (IllegalArgumentException e) {
            assertEquals("value is null", e.getMessage());
        }
    }

    // ----------------------------------------------------------------------
    // Tests for throwIfNullOrEmpty
    // ----------------------------------------------------------------------
    @Test
    public void testThrowIfNullOrEmpty_WithNonEmptyString_DoesNotThrow() {
        Convention.throwIfNullOrEmpty("non‑empty", "must not be empty");
    }

    @Test
    public void testThrowIfNullOrEmpty_WithEmptyString_ThrowsIllegalArgumentException() {
        try {
            Convention.throwIfNullOrEmpty("", "empty string not allowed");
            fail("Expected IllegalArgumentException for empty string");
        } catch (IllegalArgumentException e) {
            assertEquals("empty string not allowed", e.getMessage());
        }
    }

    @Test
    public void testThrowIfNullOrEmpty_WithNull_ThrowsIllegalArgumentException() {
        try {
            Convention.throwIfNullOrEmpty(null, "null string not allowed");
            fail("Expected IllegalArgumentException for null string");
        } catch (IllegalArgumentException e) {
            assertEquals("null string not allowed", e.getMessage());
        }
    }

    // ----------------------------------------------------------------------
    // Tests for throwIfClassNotFound
    // ----------------------------------------------------------------------
    @Test
    public void testThrowIfClassNotFound_WithExistingClass_DoesNotThrow() {
        // Use this test class itself – it certainly exists.
        Convention.throwIfClassNotFound(
                Convention.class.getName(),
                Convention.class.getClassLoader()
        );
    }

    @Test
    public void testThrowIfClassNotFound_WithNullClassName_ThrowsIllegalArgumentException() {
        try {
            Convention.throwIfClassNotFound(null, Convention.class.getClassLoader());
            fail("Expected IllegalArgumentException for null class name");
        } catch (IllegalArgumentException e) {
            assertEquals("fully qualified ClassName cannot be null or empty", e.getMessage());
        }
    }

    @Test
    public void testThrowIfClassNotFound_WithEmptyClassName_ThrowsIllegalArgumentException() {
        try {
            Convention.throwIfClassNotFound("", Convention.class.getClassLoader());
            fail("Expected IllegalArgumentException for empty class name");
        } catch (IllegalArgumentException e) {
            assertEquals("fully qualified ClassName cannot be null or empty", e.getMessage());
        }
    }

    @Test
    public void testThrowIfClassNotFound_WithNullClassLoader_ThrowsIllegalArgumentException() {
        try {
            Convention.throwIfClassNotFound("java.lang.String", null);
            fail("Expected IllegalArgumentException for null class loader");
        } catch (IllegalArgumentException e) {
            assertEquals("loader cannot be null", e.getMessage());
        }
    }

    @Test
    public void testThrowIfClassNotFound_WithNonExistentClass_ThrowsIllegalArgumentException() {
        String bogusName = "com.cedarsoftware.util.DoesNotExist12345";
        try {
            Convention.throwIfClassNotFound(bogusName, Convention.class.getClassLoader());
            fail("Expected IllegalArgumentException for unknown class");
        } catch (IllegalArgumentException e) {
            assertEquals("Unknown class: " + bogusName + " was not found.", e.getMessage());
        }
    }

    // ----------------------------------------------------------------------
    // Tests for throwIfKeyExists
    // ----------------------------------------------------------------------
    @Test
    public void testThrowIfKeyExists_KeyAbsent_DoesNotThrow() {
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        Convention.throwIfKeyExists(map, "two", "key already present");
    }

    @Test
    public void testThrowIfKeyExists_KeyPresent_ThrowsIllegalArgumentException() {
        Map<String, Integer> map = new HashMap<>();
        map.put("key", 42);
        try {
            Convention.throwIfKeyExists(map, "key", "duplicate key");
            fail("Expected IllegalArgumentException for existing key");
        } catch (IllegalArgumentException e) {
            assertEquals("duplicate key", e.getMessage());
        }
    }

    @Test
    public void testThrowIfKeyExists_NullMap_ThrowsIllegalArgumentException() {
        try {
            Convention.throwIfKeyExists(null, "any", "map cannot be null");
            fail("Expected IllegalArgumentException for null map");
        } catch (IllegalArgumentException e) {
            assertEquals("map cannot be null", e.getMessage());
        }
    }

    @Test
    public void testThrowIfKeyExists_NullKey_ThrowsIllegalArgumentException() {
        Map<String, Integer> map = new HashMap<>();
        map.put("present", 1);
        try {
            Convention.throwIfKeyExists(map, null, "key cannot be null");
            fail("Expected IllegalArgumentException for null key");
        } catch (IllegalArgumentException e) {
            assertEquals("key cannot be null", e.getMessage());
        }
    }

    // ----------------------------------------------------------------------
    // Tests for throwIfFalse
    // ----------------------------------------------------------------------
    @Test
    public void testThrowIfFalse_LogicTrue_DoesNotThrow() {
        Convention.throwIfFalse(true, "should not throw");
    }

    @Test
    public void testThrowIfFalse_LogicFalse_ThrowsIllegalArgumentException() {
        try {
            Convention.throwIfFalse(false, "logic failed");
            fail("Expected IllegalArgumentException because logic is false");
        } catch (IllegalArgumentException e) {
            assertEquals("logic failed", e.getMessage());
        }
    }
}
