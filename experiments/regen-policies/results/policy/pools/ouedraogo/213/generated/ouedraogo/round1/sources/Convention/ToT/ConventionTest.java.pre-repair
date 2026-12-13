package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.HashMap;
import java.util.Map;

/**
 * JUnit‑4 test suite for {@link Convention}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal operation (no exception thrown)</li>
 *   <li>Invalid arguments that should trigger {@link IllegalArgumentException}</li>
 *   <li>Edge cases such as {@code null} values, empty strings and duplicate map keys</li>
 * </ul>
 */
public class ConventionTest {

    /* --------------------------------------------------------------------- *
     *  throwIfNull
     * --------------------------------------------------------------------- */

    @Test
    public void throwIfNull_ShouldNotThrow_WhenValueIsNonNull() {
        // Arrange
        Object nonNull = new Object();
        String message = "must not be null";

        // Act & Assert – no exception expected
        Convention.throwIfNull(nonNull, message);
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwIfNull_ShouldThrow_WhenValueIsNull() {
        // Arrange
        Object nullValue = null;
        String message = "value cannot be null";

        // Act – exception expected
        Convention.throwIfNull(nullValue, message);
    }

    /* --------------------------------------------------------------------- *
     *  throwIfNullOrEmpty
     * --------------------------------------------------------------------- */

    @Test
    public void throwIfNullOrEmpty_ShouldNotThrow_WhenStringIsNonEmpty() {
        // Arrange
        String value = "non‑empty";
        String message = "must not be empty";

        // Act & Assert – no exception expected
        Convention.throwIfNullOrEmpty(value, message);
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwIfNullOrEmpty_ShouldThrow_WhenStringIsNull() {
        // Arrange
        String value = null;
        String message = "string cannot be null";

        // Act – exception expected
        Convention.throwIfNullOrEmpty(value, message);
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwIfNullOrEmpty_ShouldThrow_WhenStringIsEmpty() {
        // Arrange
        String value = "";
        String message = "string cannot be empty";

        // Act – exception expected
        Convention.throwIfNullOrEmpty(value, message);
    }

    /* --------------------------------------------------------------------- *
     *  throwIfClassNotFound
     * --------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void throwIfClassNotFound_ShouldThrow_WhenClassNameIsNull() {
        Convention.throwIfClassNotFound(null, getClass().getClassLoader());
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwIfClassNotFound_ShouldThrow_WhenClassNameIsEmpty() {
        Convention.throwIfClassNotFound("", getClass().getClassLoader());
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwIfClassNotFound_ShouldThrow_WhenLoaderIsNull() {
        Convention.throwIfClassNotFound("java.lang.String", null);
    }

    @Test
    public void throwIfClassNotFound_ShouldNotThrow_WhenClassExists() {
        // This test assumes that ClassUtilities.forName behaves like Class.forName.
        // Using a core JDK class guarantees its presence.
        Convention.throwIfClassNotFound("java.lang.String", getClass().getClassLoader());
    }

    /* --------------------------------------------------------------------- *
     *  throwIfKeyExists
     * --------------------------------------------------------------------- */

    @Test
    public void throwIfKeyExists_ShouldNotThrow_WhenKeyIsAbsent() {
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        map.put("b", 2);

        // Key "c" does not exist – no exception expected
        Convention.throwIfKeyExists(map, "c", "duplicate key");
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwIfKeyExists_ShouldThrow_WhenKeyIsPresent() {
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        map.put("b", 2);

        // Key "a" already present – exception expected
        Convention.throwIfKeyExists(map, "a", "duplicate key");
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwIfKeyExists_ShouldThrow_WhenMapIsNull() {
        Convention.throwIfKeyExists(null, "anyKey", "map cannot be null");
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwIfKeyExists_ShouldThrow_WhenKeyIsNull() {
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        Convention.throwIfKeyExists(map, null, "key cannot be null");
    }

    /* --------------------------------------------------------------------- *
     *  throwIfFalse
     * --------------------------------------------------------------------- */

    @Test
    public void throwIfFalse_ShouldNotThrow_WhenLogicIsTrue() {
        // No exception expected
        Convention.throwIfFalse(true, "should not fail");
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwIfFalse_ShouldThrow_WhenLogicIsFalse() {
        Convention.throwIfFalse(false, "logic failed");
    }

    /* --------------------------------------------------------------------- *
     *  Additional sanity checks (optional)
     * --------------------------------------------------------------------- */

    @Test
    public void constructor_ShouldBePrivate() throws Exception {
        // Verify that the class cannot be instantiated via reflection.
        java.lang.reflect.Constructor<Convention> ctor = Convention.class.getDeclaredConstructor();
        assertTrue("Constructor must be private", java.lang.reflect.Modifier.isPrivate(ctor.getModifiers()));
        ctor.setAccessible(true);
        try {
            ctor.newInstance();
            fail("Expected IllegalAccessException or InvocationTargetException due to private constructor");
        } catch (Exception ignored) {
            // Expected path – class is not intended to be instantiated.
        }
    }
}
