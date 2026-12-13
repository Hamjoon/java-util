package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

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

        // Flip the internal flag that controls case‑insensitivity.
        // The field name in CompactMap is 'caseInsensitive' (checked via source inspection).
        Field caseInsensitiveField = CompactMap.class.getDeclaredField("caseInsensitive");
        caseInsensitiveField.setAccessible(true);
        caseInsensitiveField.setBoolean(map, true);

        // Invoke the method again and verify it now reports true
        boolean afterToggleResult = (Boolean) isCaseInsensitiveMethod.invoke(map);
        assertTrue("After setting the internal flag, CompactMap should report case‑insensitive", afterToggleResult);
    }
}
