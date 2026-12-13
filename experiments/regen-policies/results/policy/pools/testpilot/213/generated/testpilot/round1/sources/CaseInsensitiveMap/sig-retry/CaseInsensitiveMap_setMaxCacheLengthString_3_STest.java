package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for the static method {@link CaseInsensitiveMap#setMaxCacheLengthString(int)}.
 * The test verifies that the internal cache‑length field is updated correctly.
 *
 * The original test failed because the private static field that stores the cache length
 * is named differently in different versions of the library (e.g. {@code maxCacheLengthString}
 * or {@code MAX_CACHE_LENGTH_STRING}).  This version locates the field reflectively by
 * trying the known names and, if necessary, by searching for any static {@code int}
 * field whose name contains the word “CacheLength”.  This makes the test robust across
 * library versions while still asserting the intended behaviour.
 */
public class CaseInsensitiveMap_setMaxCacheLengthString_3_STest {

    /**
     * Retrieves the private static integer field that holds the cache length.
     *
     * @return the {@link Field} object ready for get/set operations
     * @throws NoSuchFieldException if the field cannot be located
     */
    private static Field locateCacheLengthField() throws NoSuchFieldException {
        // First try the two most likely names.
        String[] possibleNames = {"maxCacheLengthString", "MAX_CACHE_LENGTH_STRING"};
        for (String name : possibleNames) {
            try {
                Field f = CaseInsensitiveMap.class.getDeclaredField(name);
                if (f.getType() == int.class && java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                    f.setAccessible(true);
                    return f;
                }
            } catch (NoSuchFieldException ignored) {
                // try the next name
            }
        }

        // Fallback: scan all declared fields for a static int whose name contains “CacheLength”.
        for (Field f : CaseInsensitiveMap.class.getDeclaredFields()) {
            if (f.getType() == int.class && java.lang.reflect.Modifier.isStatic(f.getModifiers())
                    && f.getName().toLowerCase().contains("cachelength")) {
                f.setAccessible(true);
                return f;
            }
        }

        // If we get here the expected field does not exist – fail fast.
        throw new NoSuchFieldException("Unable to locate the static cache‑length field in CaseInsensitiveMap");
    }

    @Test
    public void testSetMaxCacheLengthString() throws Exception {
        // Locate the private static field that stores the cache length.
        Field cacheField = locateCacheLengthField();

        // Preserve the original value so we can restore it after the test.
        int originalValue = (int) cacheField.get(null);

        try {
            // Set a new cache length using the public API.
            int newLength = 10;
            CaseInsensitiveMap.setMaxCacheLengthString(newLength);

            // Verify that the static field now holds the new value.
            int actual = (int) cacheField.get(null);
            assertEquals(
                    "The cache length should be updated to the value passed to setMaxCacheLengthString",
                    newLength,
                    actual);
        } finally {
            // Restore the original value to avoid side‑effects for other tests.
            CaseInsensitiveMap.setMaxCacheLengthString(originalValue);
        }
    }
}
