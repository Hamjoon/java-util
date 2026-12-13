package com.cedarsoftware.util;

// JUnit 4 imports
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

// Java standard library imports
import java.util.HashMap;
import java.util.Map;

/**
 * Comprehensive tests for {@link Convention}.
 *
 * The test suite follows the “three‑expert” discussion model:
 * <ul>
 *   <li>Each public static method is exercised by at least one “expert” test case.</li>
 *   <li>Typical, edge‑case and error‑scenario variations are covered.</li>
 *   <li>No mocking frameworks are used – only real objects created via public APIs.</li>
 * </ul>
 */
public class ConventionTest {

    /* -------------------------------------------------
     *  Tests for throwIfNull(Object, String)
     * ------------------------------------------------- */

    @Test
    public void throwIfNull_WithNonNullValue_DoesNotThrow() {
        // Normal usage – a non‑null value should pass silently.
        Convention.throwIfNull(new Object(), "must not be null");
    }

    @Test
    public void throwIfNull_WithNullValue_ThrowsIllegalArgumentException() {
        String expectedMessage = "value is required";
        try {
            Convention.throwIfNull(null, expectedMessage);
            fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), is(expectedMessage));
        }
    }

    /* -------------------------------------------------
     *  Tests for throwIfNullOrEmpty(String, String)
     * ------------------------------------------------- */

    @Test
    public void throwIfNullOrEmpty_WithValidString_DoesNotThrow() {
        Convention.throwIfNullOrEmpty("non‑empty", "should not fail");
    }

    @Test
    public void throwIfNullOrEmpty_WithEmptyString_ThrowsIllegalArgumentException() {
        String expectedMessage = "empty not allowed";
        try {
            Convention.throwIfNullOrEmpty("", expectedMessage);
            fail("Expected IllegalArgumentException for empty string");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), is(expectedMessage));
        }
    }

    @Test
    public void throwIfNullOrEmpty_WithNullString_ThrowsIllegalArgumentException() {
        String expectedMessage = "null not allowed";
        try {
            Convention.throwIfNullOrEmpty(null, expectedMessage);
            fail("Expected IllegalArgumentException for null string");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), is(expectedMessage));
        }
    }

    /* -------------------------------------------------
     *  Tests for throwIfClassNotFound(String, ClassLoader)
     * ------------------------------------------------- */

    @Test
    public void throwIfClassNotFound_WithExistingClass_DoesNotThrow() {
        // java.lang.String is guaranteed to exist.
        Convention.throwIfClassNotFound("java.lang.String", this.getClass().getClassLoader());
    }

    @Test
    public void throwIfClassNotFound_WithNullClassName_ThrowsFromNullOrEmptyCheck() {
        String expectedMessage = "fully qualified ClassName cannot be null or empty";
        try {
            Convention.throwIfClassNotFound(null, this.getClass().getClassLoader());
            fail("Expected IllegalArgumentException for null class name");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), is(expectedMessage));
        }
    }

    @Test
    public void throwIfClassNotFound_WithEmptyClassName_ThrowsFromNullOrEmptyCheck() {
        String expectedMessage = "fully qualified ClassName cannot be null or empty";
        try {
            Convention.throwIfClassNotFound("", this.getClass().getClassLoader());
            fail("Expected IllegalArgumentException for empty class name");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), is(expectedMessage));
        }
    }

    @Test
    public void throwIfClassNotFound_WithNullClassLoader_ThrowsIllegalArgumentException() {
        String expectedMessage = "loader cannot be null";
        try {
            Convention.throwIfClassNotFound("java.lang.String", null);
            fail("Expected IllegalArgumentException for null class loader");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), is(expectedMessage));
        }
    }

    @Test
    public void throwIfClassNotFound_WithUnknownClass_ThrowsIllegalArgumentException() {
        String bogusClass = "com.cedarsoftware.util.DoesNotExist";
        String expectedMessage = "Unknown class: " + bogusClass + " was not found.";
        try {
            Convention.throwIfClassNotFound(bogusClass, this.getClass().getClassLoader());
            fail("Expected IllegalArgumentException for unknown class");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), is(expectedMessage));
        }
    }

    /* -------------------------------------------------
     *  Tests for throwIfKeyExists(Map<K,V>, K, String)
     * ------------------------------------------------- */

    @Test
    public void throwIfKeyExists_KeyAbsent_DoesNotThrow() {
        Map<String, Integer> map = new HashMap<>();
        map.put("alpha", 1);
        Convention.throwIfKeyExists(map, "beta", "key already present");
    }

    @Test
    public void throwIfKeyExists_KeyPresent_ThrowsIllegalArgumentException() {
        Map<String, Integer> map = new HashMap<>();
        map.put("key", 42);
        String expectedMessage = "duplicate key";
        try {
            Convention.throwIfKeyExists(map, "key", expectedMessage);
            fail("Expected IllegalArgumentException for existing key");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), is(expectedMessage));
        }
    }

    @Test
    public void throwIfKeyExists_NullMap_ThrowsIllegalArgumentException() {
        String expectedMessage = "map cannot be null";
        try {
            Convention.throwIfKeyExists(null, "any", "won't be used");
            fail("Expected IllegalArgumentException for null map");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), is(expectedMessage));
        }
    }

    @Test
    public void throwIfKeyExists_NullKey_ThrowsIllegalArgumentException() {
        Map<String, Integer> map = new HashMap<>();
        String expectedMessage = "key cannot be null";
        try {
            Convention.throwIfKeyExists(map, null, "won't be used");
            fail("Expected IllegalArgumentException for null key");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), is(expectedMessage));
        }
    }

    /* -------------------------------------------------
     *  Tests for throwIfFalse(boolean, String)
     * ------------------------------------------------- */

    @Test
    public void throwIfFalse_WithTrueLogic_DoesNotThrow() {
        Convention.throwIfFalse(5 > 3, "should not fail");
    }

    @Test
    public void throwIfFalse_WithFalseLogic_ThrowsIllegalArgumentException() {
        String expectedMessage = "logic failed";
        try {
            Convention.throwIfFalse(2 > 5, expectedMessage);
            fail("Expected IllegalArgumentException when logic is false");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), is(expectedMessage));
        }
    }
}
