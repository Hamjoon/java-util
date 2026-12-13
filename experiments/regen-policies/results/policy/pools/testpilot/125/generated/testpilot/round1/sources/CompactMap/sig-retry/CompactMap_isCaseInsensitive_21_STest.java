package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Fixed test for {@link CompactMap#isCaseInsensitive()}.
 *
 * The original test failed because the internal flag field name
 * is not guaranteed to be {@code caseInsensitive}.  This version
 * discovers the appropriate boolean field via reflection, making
 * the test robust against the exact field name used in the
 * implementation.
 */
public class CompactMap_isCaseInsensitive_21_STest {

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // Create a default CompactMap (case‑sensitive by default)
        CompactMap<String, String> map = new CompactMap<>();

        // Access the protected method directly (same package) via reflection
        Method isCaseInsensitiveMethod = CompactMap.class.getDeclaredMethod("isCaseInsensitive");
        isCaseInsensitiveMethod.setAccessible(true);
        boolean defaultResult = (Boolean) isCaseInsensitiveMethod.invoke(map);
        assertFalse("A newly created CompactMap should be case‑sensitive", defaultResult);

        // Find the internal boolean field that controls case‑insensitivity.
        // The exact field name may vary between versions, so we locate the first
        // boolean field declared in CompactMap.
        Field caseInsensitiveField = null;
        for (Field f : CompactMap.class.getDeclaredFields()) {
            if (f.getType() == boolean.class) {
                caseInsensitiveField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the internal case‑insensitivity flag field", caseInsensitiveField);
        caseInsensitiveField.setAccessible(true);
        caseInsensitiveField.setBoolean(map, true);

        // Invoke the method again and verify it now reports true
        boolean afterToggleResult = (Boolean) isCaseInsensitiveMethod.invoke(map);
        assertTrue("After setting the internal flag, CompactMap should report case‑insensitive", afterToggleResult);
    }
}
