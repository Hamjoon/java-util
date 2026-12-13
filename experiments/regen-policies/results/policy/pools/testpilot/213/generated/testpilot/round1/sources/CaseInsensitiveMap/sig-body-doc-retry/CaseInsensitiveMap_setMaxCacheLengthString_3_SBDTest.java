package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Fixed test for {@link CaseInsensitiveMap#setMaxCacheLengthString(int)}.
 * The original test attempted to access a non‑existent class
 * {@code com.cedarsoftware.util.CaseInsensitiveString}.  The cache length
 * field actually resides in {@code CaseInsensitiveMap}, so the reflection
 * target has been corrected.
 */
public class CaseInsensitiveMap_setMaxCacheLengthString_3_SBDTest {

    @Test
    public void testSetMaxCacheLengthString() throws Exception {
        // Preserve original value to avoid side‑effects for other tests
        Field cacheField = CaseInsensitiveMap.class.getDeclaredField("maxCacheLengthString");
        cacheField.setAccessible(true);
        int original = (int) cacheField.get(null);

        try {
            // ---- valid length ----
            int validLength = 15;
            CaseInsensitiveMap.setMaxCacheLengthString(validLength);
            int afterValid = (int) cacheField.get(null);
            assertEquals("maxCacheLengthString should be updated to the valid length",
                         validLength, afterValid);

            // ---- invalid length (below minimum) ----
            try {
                CaseInsensitiveMap.setMaxCacheLengthString(5);
                fail("Expected IllegalArgumentException for length < 10");
            } catch (IllegalArgumentException e) {
                assertEquals("Max cache String length must be at least 10.", e.getMessage());
            }

            // Ensure the field was not changed by the failed call
            int afterInvalid = (int) cacheField.get(null);
            assertEquals("maxCacheLengthString should remain unchanged after illegal call",
                         validLength, afterInvalid);
        } finally {
            // Restore original value
            cacheField.set(null, original);
        }
    }
}
