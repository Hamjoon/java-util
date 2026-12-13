package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class CaseInsensitiveMap_setMaxCacheLengthString_3_SBDTest {

    @Test
    public void testSetMaxCacheLengthString() throws Exception {
        // Obtain the private static field that holds the cache length
        Field cacheField = CaseInsensitiveMap.class.getDeclaredField("maxCacheLengthString");
        cacheField.setAccessible(true);

        // Preserve original value to avoid side‑effects on other tests
        int originalValue = (int) cacheField.get(null);

        try {
            // ---- Valid value ----
            int validLength = 15;
            CaseInsensitiveMap.setMaxCacheLengthString(validLength);
            int afterValidSet = (int) cacheField.get(null);
            assertEquals("Cache length should be updated to the valid value", validLength, afterValidSet);

            // ---- Invalid value (below minimum) ----
            int invalidLength = 9;
            try {
                CaseInsensitiveMap.setMaxCacheLengthString(invalidLength);
                fail("Expected IllegalArgumentException for length < 10");
            } catch (IllegalArgumentException e) {
                assertThat(e.getMessage(), org.hamcrest.Matchers.containsString("at least 10"));
            }

            // Ensure the cache length was not changed by the failed call
            int afterInvalidSet = (int) cacheField.get(null);
            assertEquals("Cache length should remain unchanged after illegal argument",
                         validLength, afterInvalidSet);
        } finally {
            // Restore original value to keep test isolation
            cacheField.set(null, originalValue);
        }
    }
}
