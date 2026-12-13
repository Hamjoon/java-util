package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class CaseInsensitiveMap_setMaxCacheLengthString_3_SBDTest {

    @Test
    public void testSetMaxCacheLengthString() throws Exception {
        // Preserve original value to avoid side‑effects for other tests
        Field cacheField = Class.forName("com.cedarsoftware.util.CaseInsensitiveString")
                               .getDeclaredField("maxCacheLengthString");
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
