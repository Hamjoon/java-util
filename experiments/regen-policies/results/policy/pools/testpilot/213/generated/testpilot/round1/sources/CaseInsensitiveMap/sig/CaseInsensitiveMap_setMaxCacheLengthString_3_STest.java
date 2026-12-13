package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for the static method {@link CaseInsensitiveMap#setMaxCacheLengthString(int)}.
 * The test verifies that the internal cache length field is updated correctly.
 */
public class CaseInsensitiveMap_setMaxCacheLengthString_3_STest {

    @Test
    public void testSetMaxCacheLengthString() throws Exception {
        // Obtain the private static field that stores the cache length.
        Field cacheField = CaseInsensitiveMap.class.getDeclaredField("maxCacheLengthString");
        cacheField.setAccessible(true);

        // Preserve the original value so we can restore it after the test.
        int originalValue = (int) cacheField.get(null);

        try {
            // Set a new cache length.
            int newLength = 10;
            CaseInsensitiveMap.setMaxCacheLengthString(newLength);

            // Verify that the static field now holds the new value.
            int actual = (int) cacheField.get(null);
            assertEquals("The cache length should be updated to the value passed to setMaxCacheLengthString",
                         newLength, actual);
        } finally {
            // Restore the original value to avoid side‑effects for other tests.
            CaseInsensitiveMap.setMaxCacheLengthString(originalValue);
        }
    }
}
