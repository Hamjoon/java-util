package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_setMaxCacheLengthString_3_STest {

    @Test
    public void testSetMaxCacheLengthString() throws Exception {
        // Access the private static field that stores the cache length
        java.lang.reflect.Field cacheLengthField = CaseInsensitiveMap.class.getDeclaredField("maxCacheLengthString");
        cacheLengthField.setAccessible(true);

        // Capture the original value so we can restore it later
        int originalLength = (int) cacheLengthField.get(null);

        // Choose a new length that is different from the original (avoid 0 which may be special)
        int newLength = (originalLength == 10) ? 20 : 10;

        // Invoke the method under test
        CaseInsensitiveMap.setMaxCacheLengthString(newLength);

        // Verify that the static field was updated
        int updatedLength = (int) cacheLengthField.get(null);
        assertEquals("Cache length should be updated to the value passed to setMaxCacheLengthString",
                     newLength, updatedLength);

        // Restore the original value to avoid side‑effects for other tests
        CaseInsensitiveMap.setMaxCacheLengthString(originalLength);
        int restoredLength = (int) cacheLengthField.get(null);
        assertEquals("Cache length should be restored to its original value", originalLength, restoredLength);
    }
}
