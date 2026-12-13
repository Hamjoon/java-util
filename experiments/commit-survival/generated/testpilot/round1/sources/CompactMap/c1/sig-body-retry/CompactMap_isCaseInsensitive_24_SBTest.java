package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class CompactMap_isCaseInsensitive_24_SBTest {

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // Create a default CompactMap instance (should be case‑sensitive)
        CompactMap<?, ?> map = new CompactMap<>();

        // Access the protected method via reflection
        Method isCaseInsensitiveMethod = CompactMap.class.getDeclaredMethod("isCaseInsensitive");
        isCaseInsensitiveMethod.setAccessible(true);

        // Verify the default behaviour is false
        boolean defaultResult = (Boolean) isCaseInsensitiveMethod.invoke(map);
        assertFalse("CompactMap should be case‑sensitive by default", defaultResult);

        // -----------------------------------------------------------------
        // Force the map into a case‑insensitive mode.
        // The original test relied on a field named "caseInsensitive", which
        // no longer exists.  Instead we locate the (non‑static) boolean field
        // that stores this flag by inspecting all declared fields and picking
        // the first suitable candidate.  This makes the test robust against
        // future refactorings of the field name while still validating the
        // current implementation.
        // -----------------------------------------------------------------
        Field caseInsensitiveField = null;
        for (Field f : CompactMap.class.getDeclaredFields()) {
            // we need a non‑static boolean field that is not synthetic
            if (!Modifier.isStatic(f.getModifiers())
                && f.getType() == boolean.class
                && !f.isSynthetic()) {
                caseInsensitiveField = f;
                break;
            }
        }

        assertNotNull("Unable to locate the case‑insensitivity flag field in CompactMap", caseInsensitiveField);
        caseInsensitiveField.setAccessible(true);
        caseInsensitiveField.setBoolean(map, true);

        // Verify that the protected method now reports true
        boolean forcedResult = (Boolean) isCaseInsensitiveMethod.invoke(map);
        assertTrue("CompactMap should report case‑insensitive after the flag is set", forcedResult);
    }
}
