package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class CaseInsensitiveMap_setMaxCacheLengthString_3_SBTest {

    @Test
    public void testSetMaxCacheLengthString() throws Exception {
        // Use reflection to access the private static field that stores the cache length
        Field cacheField = CaseInsensitiveMap.class.getDeclaredField("maxCacheLengthString");
        cacheField.setAccessible(true);

        // 1. Set a valid cache length and verify the field is updated
        int validLength = 25;
        CaseInsensitiveMap.setMaxCacheLengthString(validLength);
        int storedLength = (int) cacheField.get(null);
        assertEquals("The cache length should be updated to the valid value.", validLength, storedLength);

        // 2. Attempt to set an invalid cache length (less than 10) and verify exception
        try {
            CaseInsensitiveMap.setMaxCacheLengthString(5);
            fail("Expected IllegalArgumentException for cache length < 10");
        } catch (IllegalArgumentException e) {
            assertEquals("Max cache String length must be at least 10.", e.getMessage());
        }

        // 3. Ensure the static field was not changed by the failed call
        int afterExceptionLength = (int) cacheField.get(null);
        assertEquals("The cache length should remain unchanged after an illegal argument.", validLength, afterExceptionLength);
    }
}
