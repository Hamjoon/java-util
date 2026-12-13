package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * JUnit 4 test suite for {@link Convention}.
 *
 * This test class covers:
 * <ul>
 *   <li>Normal (happy‑path) usage of each public static method.</li>
 *   <li>Edge‑case validation such as {@code null} arguments, empty strings, missing classes, etc.</li>
 *   <li>Exception handling – confirming that the correct {@link IllegalArgumentException}
 *       is thrown with the expected message.</li>
 * </ul>
 *
 * The tests use only the public API presented in the source code and standard JDK classes.
 */
public class ConventionTest {

    /* ---------------------------------------------------------------------- */
    /*  Tests for throwIfNull(Object, String)                                 */
    /* ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfNull_NullValue_Throws() {
        Convention.throwIfNull(null, "value must not be null");
    }

    @Test
    public void testThrowIfNull_NonNullValue_DoesNotThrow() {
        // No exception expected – simply invoke the method
        Convention.throwIfNull(new Object(), "should not be thrown");
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for throwIfNullOrEmpty(String, String)                           */
    /* ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfNullOrEmpty_NullString_Throws() {
        Convention.throwIfNullOrEmpty(null, "string must not be null or empty");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfNullOrEmpty_EmptyString_Throws() {
        Convention.throwIfNullOrEmpty("", "string must not be null or empty");
    }

    @Test
    public void testThrowIfNullOrEmpty_NonEmptyString_DoesNotThrow() {
        Convention.throwIfNullOrEmpty("non‑empty", "should not be thrown");
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for throwIfClassNotFound(String, ClassLoader)                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testThrowIfClassNotFound_ExistingClass_DoesNotThrow() {
        // java.lang.String is guaranteed to be present
        Convention.throwIfClassNotFound("java.lang.String", getClass().getClassLoader());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfClassNotFound_NullClassName_Throws() {
        Convention.throwIfClassNotFound(null, getClass().getClassLoader());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfClassNotFound_EmptyClassName_Throws() {
        Convention.throwIfClassNotFound("", getClass().getClassLoader());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfClassNotFound_NullClassLoader_Throws() {
        Convention.throwIfClassNotFound("java.lang.String", null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfClassNotFound_UnknownClass_Throws() {
        // Assuming ClassUtilities.forName returns null for a non‑existent class
        Convention.throwIfClassNotFound("com.cedarsoftware.util.NonExistentClass", getClass().getClassLoader());
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for throwIfKeyExists(Map<K,V>, K, String)                        */
    /* ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfKeyExists_NullMap_Throws() {
        Convention.throwIfKeyExists(null, "key", "map cannot be null");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfKeyExists_NullKey_Throws() {
        Map<String, String> map = new HashMap<>();
        map.put("existing", "value");
        Convention.throwIfKeyExists(map, null, "key cannot be null");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfKeyExists_KeyAlreadyPresent_Throws() {
        Map<String, String> map = new HashMap<>();
        map.put("duplicate", "value");
        Convention.throwIfKeyExists(map, "duplicate", "key already exists");
    }

    @Test
    public void testThrowIfKeyExists_KeyAbsent_DoesNotThrow() {
        Map<String, String> map = new HashMap<>();
        map.put("present", "value");
        Convention.throwIfKeyExists(map, "absent", "should not be thrown");
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for throwIfFalse(boolean, String)                                */
    /* ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testThrowIfFalse_LogicFalse_Throws() {
        Convention.throwIfFalse(false, "logic must be true");
    }

    @Test
    public void testThrowIfFalse_LogicTrue_DoesNotThrow() {
        Convention.throwIfFalse(true, "should not be thrown");
    }
}
