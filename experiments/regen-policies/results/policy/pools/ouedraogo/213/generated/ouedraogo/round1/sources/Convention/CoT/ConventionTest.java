package com.cedarsoftware.util;

// ---------------------------------------------------------------------------
// Imports
// ---------------------------------------------------------------------------
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.HashMap;
import java.util.Map;

/**
 * JUnit‑4 test suite for {@link Convention}.
 *
 * <p>This file is generated to satisfy the following requirements:
 *
 * <ul>
 *   <li>List all public methods (signatures) of {@code Convention}.</li>
 *   <li>Provide a basic test that verifies the normal (non‑exceptional) behaviour
 *       of each method.</li>
 *   <li>Identify edge‑cases and exception‑handling scenarios and create dedicated
 *       tests for them.</li>
 *   <li>Combine everything into a single, compilable test class named
 *       {@code ConventionTest}.</li>
 * </ul>
 *
 * The test class is written for JUnit 4 (uses {@code @Test} and the
 * {@code expected} attribute for exception verification). No external mocking
 * frameworks are required – only the standard JDK and the classes that appear
 * in the supplied source code.
 */
public class ConventionTest {

    // -----------------------------------------------------------------------
    // 1. List of public methods (signatures) in Convention
    // -----------------------------------------------------------------------
    //
    // public static void throwIfNull(Object value, String message)
    // public static void throwIfNullOrEmpty(String value, String message)
    // public static void throwIfClassNotFound(String fullyQualifiedClassName,
    //                                         ClassLoader loader)
    // public static <K,V> void throwIfKeyExists(Map<K,V> map,
    //                                          K key,
    //                                          String message)
    // public static void throwIfFalse(boolean logic, String message)
    //

    // -----------------------------------------------------------------------
    // 2. Basic (happy‑path) tests – ensure methods do NOT throw when inputs are
    //    valid.
    // -----------------------------------------------------------------------

    @Test
    public void testThrowIfNull_WithNonNullValue_DoesNotThrow() {
        // No exception expected – simply call the method.
        Convention.throwIfNull(new Object(), "should not throw");
    }

    @Test
    public void testThrowIfNullOrEmpty_WithNonEmptyString_DoesNotThrow() {
        Convention.throwIfNullOrEmpty("non‑empty", "should not throw");
    }

    @Test
    public void testThrowIfClassNotFound_WithValidClass_DoesNotThrow() {
        // Using a class that is guaranteed to exist and the current thread's
        // context class loader.
        Convention.throwIfClassNotFound("java.lang.String",
                Thread.currentThread().getContextClassLoader());
    }

    @Test
    public void testThrowIfKeyExists_WithMissingKey_DoesNotThrow() {
        Map<String, Integer> map = new HashMap<>();
        map.put("existing", 1);
        Convention.throwIfKeyExists(map, "missing", "key already present");
    }

    @Test
    public void testThrowIfFalse_WithTrueLogic_DoesNotThrow() {
        Convention.throwIfFalse(true, "should not throw");
    }

    // -----------------------------------------------------------------------
    // 3. Edge‑case / exception tests
    // -----------------------------------------------------------------------

    // ---- throwIfNull -------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfNull_WithNullValue_ThrowsException() {
        Convention.throwIfNull(null, "value was null");
    }

    // ---- throwIfNullOrEmpty -------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfNullOrEmpty_WithNullString_ThrowsException() {
        Convention.throwIfNullOrEmpty(null, "string was null");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfNullOrEmpty_WithEmptyString_ThrowsException() {
        Convention.throwIfNullOrEmpty("", "string was empty");
    }

    // ---- throwIfClassNotFound ------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfClassNotFound_NullClassName_ThrowsException() {
        Convention.throwIfClassNotFound(null,
                Thread.currentThread().getContextClassLoader());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfClassNotFound_EmptyClassName_ThrowsException() {
        Convention.throwIfClassNotFound("",
                Thread.currentThread().getContextClassLoader());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfClassNotFound_NullClassLoader_ThrowsException() {
        Convention.throwIfClassNotFound("java.lang.String", null);
    }

    // Note: The actual “class not found” scenario depends on the implementation
    // of ClassUtilities.forName. Because we cannot control that implementation
    // without additional source, we limit the test to the pre‑validation steps
    // that are guaranteed to throw.

    // ---- throwIfKeyExists ----------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfKeyExists_MapIsNull_ThrowsException() {
        Convention.<String, Integer>throwIfKeyExists(null, "key", "map null");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfKeyExists_KeyIsNull_ThrowsException() {
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        Convention.throwIfKeyExists(map, null, "key null");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfKeyExists_KeyAlreadyExists_ThrowsException() {
        Map<String, Integer> map = new HashMap<>();
        map.put("dup", 42);
        Convention.throwIfKeyExists(map, "dup", "duplicate key");
    }

    // ---- throwIfFalse --------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfFalse_WithFalseLogic_ThrowsException() {
        Convention.throwIfFalse(false, "logic failed");
    }

    @Test
    public void testThrowIfFalse_MessagePreservedInException() {
        String expectedMessage = "specific failure reason";
        try {
            Convention.throwIfFalse(false, expectedMessage);
            fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException ex) {
            assertThat(ex.getMessage(), is(expectedMessage));
        }
    }
}
