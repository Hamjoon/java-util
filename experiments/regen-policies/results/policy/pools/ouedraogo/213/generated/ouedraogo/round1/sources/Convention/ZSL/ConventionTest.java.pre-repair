package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;

/**
 * Comprehensive JUnit‑4 test suite for {@link Convention}.
 * <p>
 * All public static methods are exercised for both the
 * “happy‑path” (no exception) and the failure cases (exception
 * with the expected message).
 */
public class ConventionTest {

    /** Helper that asserts an {@link IllegalArgumentException} is thrown with the expected message. */
    private void assertThrowsIAE(Runnable action, String expectedMessage) {
        try {
            action.run();
            fail("Expected IllegalArgumentException but none was thrown.");
        } catch (IllegalArgumentException e) {
            assertEquals("Exception message differs", expectedMessage, e.getMessage());
        }
    }

    /* ---------------------------------------------------------------------- */
    /* throwIfNull                                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testThrowIfNull_WithNonNull_DoesNotThrow() {
        // No exception should be thrown for a non‑null value.
        Convention.throwIfNull(new Object(), "should not matter");
    }

    @Test
    public void testThrowIfNull_WithNull_ThrowsIAEWithMessage() {
        String msg = "value must not be null";
        assertThrowsIAE(() -> Convention.throwIfNull(null, msg), msg);
    }

    /* ---------------------------------------------------------------------- */
    /* throwIfNullOrEmpty                                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testThrowIfNullOrEmpty_WithValidString_DoesNotThrow() {
        Convention.throwIfNullOrEmpty("valid", "won't be used");
    }

    @Test
    public void testThrowIfNullOrEmpty_WithNull_ThrowsIAE() {
        String msg = "string cannot be null or empty";
        assertThrowsIAE(() -> Convention.throwIfNullOrEmpty(null, msg), msg);
    }

    @Test
    public void testThrowIfNullOrEmpty_WithEmptyString_ThrowsIAE() {
        String msg = "empty not allowed";
        assertThrowsIAE(() -> Convention.throwIfNullOrEmpty("", msg), msg);
    }

    /* ---------------------------------------------------------------------- */
    /* throwIfClassNotFound                                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testThrowIfClassNotFound_WithNullClassName_ThrowsIAE() {
        String expected = "fully qualified ClassName cannot be null or empty";
        assertThrowsIAE(() -> Convention.throwIfClassNotFound(null, Convention.class.getClassLoader()), expected);
    }

    @Test
    public void testThrowIfClassNotFound_WithEmptyClassName_ThrowsIAE() {
        String expected = "fully qualified ClassName cannot be null or empty";
        assertThrowsIAE(() -> Convention.throwIfClassNotFound("", Convention.class.getClassLoader()), expected);
    }

    @Test
    public void testThrowIfClassNotFound_WithNullClassLoader_ThrowsIAE() {
        String expected = "loader cannot be null";
        assertThrowsIAE(() -> Convention.throwIfClassNotFound("java.lang.String", null), expected);
    }

    @Test
    public void testThrowIfClassNotFound_WithNonExistentClass_ThrowsIAE() {
        String className = "com.nonexistent.FooBarBaz";
        String expected = "Unknown class: " + className + " was not found.";
        assertThrowsIAE(() -> Convention.throwIfClassNotFound(className, Convention.class.getClassLoader()), expected);
    }

    @Test
    public void testThrowIfClassNotFound_WithExistingClass_DoesNotThrow() {
        // java.lang.String is guaranteed to exist.
        Convention.throwIfClassNotFound("java.lang.String", Convention.class.getClassLoader());
    }

    /* ---------------------------------------------------------------------- */
    /* throwIfKeyExists                                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testThrowIfKeyExists_WithNullMap_ThrowsIAE() {
        String expected = "map cannot be null";
        assertThrowsIAE(() -> Convention.throwIfKeyExists(null, "key", "msg"), expected);
    }

    @Test
    public void testThrowIfKeyExists_WithNullKey_ThrowsIAE() {
        Map<String, String> map = new HashMap<>();
        String expected = "key cannot be null";
        assertThrowsIAE(() -> Convention.throwIfKeyExists(map, null, "msg"), expected);
    }

    @Test
    public void testThrowIfKeyExists_KeyAlreadyPresent_ThrowsIAEWithProvidedMessage() {
        Map<String, Integer> map = new HashMap<>();
        map.put("existing", 1);
        String customMessage = "duplicate key not allowed";
        assertThrowsIAE(() -> Convention.throwIfKeyExists(map, "existing", customMessage), customMessage);
    }

    @Test
    public void testThrowIfKeyExists_KeyAbsent_DoesNotThrow() {
        Map<String, Integer> map = new HashMap<>();
        map.put("present", 42);
        // key "missing" is not in the map – no exception expected.
        Convention.throwIfKeyExists(map, "missing", "won't be used");
    }

    /* ---------------------------------------------------------------------- */
    /* throwIfFalse                                                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testThrowIfFalse_WithTrue_DoesNotThrow() {
        Convention.throwIfFalse(true, "should not be thrown");
    }

    @Test
    public void testThrowIfFalse_WithFalse_ThrowsIAEWithMessage() {
        String expected = "condition failed";
        assertThrowsIAE(() -> Convention.throwIfFalse(false, expected), expected);
    }
}
