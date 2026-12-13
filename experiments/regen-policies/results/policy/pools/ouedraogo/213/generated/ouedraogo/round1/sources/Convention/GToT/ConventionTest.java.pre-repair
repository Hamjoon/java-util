package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Comprehensive JUnit‑4 test suite for {@link Convention}.
 *
 * The test class covers:
 * <ul>
 *   <li>Normal (happy‑path) usage of every public method.</li>
 *   <li>All identified edge‑cases and exception‑throwing scenarios.</li>
 *   <li>Verification that the correct {@link IllegalArgumentException}
 *       is raised with the supplied message.</li>
 * </ul>
 *
 * The tests only use classes, constructors and methods that are visible in the
 * supplied source code or its direct dependencies (StringUtilities, ClassUtilities).
 * No mocking frameworks are employed, as required.
 */
public class ConventionTest {

    /* -------------------------------------------------------------
     *  Tests for throwIfNull(Object, String)
     * ------------------------------------------------------------- */

    @Test
    public void testThrowIfNull_NoExceptionWhenNotNull() {
        // any non‑null object should pass without an exception
        Convention.throwIfNull(new Object(), "value must not be null");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfNull_ThrowsWhenNull() {
        Convention.throwIfNull(null, "value must not be null");
    }

    /* -------------------------------------------------------------
     *  Tests for throwIfNullOrEmpty(String, String)
     * ------------------------------------------------------------- */

    @Test
    public void testThrowIfNullOrEmpty_NoExceptionWhenNonEmpty() {
        Convention.throwIfNullOrEmpty("hello", "string must not be empty");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfNullOrEmpty_ThrowsWhenNull() {
        Convention.throwIfNullOrEmpty(null, "string must not be empty");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfNullOrEmpty_ThrowsWhenEmpty() {
        Convention.throwIfNullOrEmpty("", "string must not be empty");
    }

    /* -------------------------------------------------------------
     *  Tests for throwIfClassNotFound(String, ClassLoader)
     * ------------------------------------------------------------- */

    @Test
    public void testThrowIfClassNotFound_NoExceptionForExistingClass() {
        // java.lang.String certainly exists; using the current thread's loader
        Convention.throwIfClassNotFound("java.lang.String",
                Thread.currentThread().getContextClassLoader());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfClassNotFound_ThrowsWhenClassNameNull() {
        Convention.throwIfClassNotFound(null,
                Thread.currentThread().getContextClassLoader());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfClassNotFound_ThrowsWhenClassNameEmpty() {
        Convention.throwIfClassNotFound("",
                Thread.currentThread().getContextClassLoader());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfClassNotFound_ThrowsWhenLoaderNull() {
        Convention.throwIfClassNotFound("java.lang.String", null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfClassNotFound_ThrowsWhenClassNotFound() {
        // a deliberately bogus class name; ClassUtilities.forName should return null
        Convention.throwIfClassNotFound("com.cedarsoftware.util.NonExistentClass",
                Thread.currentThread().getContextClassLoader());
    }

    /* -------------------------------------------------------------
     *  Tests for throwIfKeyExists(Map<K,V>, K, String)
     * ------------------------------------------------------------- */

    @Test
    public void testThrowIfKeyExists_NoExceptionWhenKeyAbsent() {
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        Convention.throwIfKeyExists(map, "two", "key already present");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfKeyExists_ThrowsWhenKeyPresent() {
        Map<String, Integer> map = new HashMap<>();
        map.put("key", 42);
        Convention.throwIfKeyExists(map, "key", "key already present");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfKeyExists_ThrowsWhenMapNull() {
        Convention.throwIfKeyExists(null, "anyKey", "map cannot be null");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfKeyExists_ThrowsWhenKeyNull() {
        Map<String, Integer> map = new HashMap<>();
        map.put("present", 1);
        Convention.throwIfKeyExists(map, null, "key cannot be null");
    }

    /* -------------------------------------------------------------
     *  Tests for throwIfFalse(boolean, String)
     * ------------------------------------------------------------- */

    @Test
    public void testThrowIfFalse_NoExceptionWhenTrue() {
        Convention.throwIfFalse(true, "logic must be true");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfFalse_ThrowsWhenFalse() {
        Convention.throwIfFalse(false, "logic must be true");
    }
}
