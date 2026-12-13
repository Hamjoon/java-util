package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class CompactMap_isCaseInsensitive_24_SBTest {

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // Create a default CompactMap instance (should be case‑sensitive)
        CompactMap<?,?> map = new CompactMap<>();

        // Access the protected method via reflection
        Method isCaseInsensitiveMethod = CompactMap.class.getDeclaredMethod("isCaseInsensitive");
        isCaseInsensitiveMethod.setAccessible(true);

        // Verify the default behaviour is false
        boolean defaultResult = (Boolean) isCaseInsensitiveMethod.invoke(map);
        assertFalse("CompactMap should be case‑sensitive by default", defaultResult);

        // Try to force the map into a case‑insensitive mode.
        // The implementation stores the flag in a private boolean field named "caseInsensitive".
        // If the field name changes, the test will fail, which is acceptable for a unit test that
        // validates the current implementation.
        Field caseInsensitiveField = CompactMap.class.getDeclaredField("caseInsensitive");
        caseInsensitiveField.setAccessible(true);
        caseInsensitiveField.setBoolean(map, true);

        // Verify that the protected method now reports true
        boolean forcedResult = (Boolean) isCaseInsensitiveMethod.invoke(map);
        assertTrue("CompactMap should report case‑insensitive after the flag is set", forcedResult);
    }
}
