package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.lang.reflect.Field;

public class CompactLinkedMap_isCaseInsensitive_2_SBTest {

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // Create a plain instance – by default it should be case‑sensitive (i.e. false)
        CompactLinkedMap map = new CompactLinkedMap();

        // Access the protected method via reflection
        Method isCaseInsensitiveMethod = CompactLinkedMap.class.getDeclaredMethod("isCaseInsensitive");
        isCaseInsensitiveMethod.setAccessible(true);

        // Verify the default behaviour
        boolean defaultResult = (Boolean) isCaseInsensitiveMethod.invoke(map);
        assertFalse("Default CompactLinkedMap should not be case‑insensitive", defaultResult);

        // The implementation stores the flag in a protected field named 'caseInsensitive'.
        // Flip the flag to true via reflection and verify the method reflects the change.
        Field caseInsensitiveField = CompactLinkedMap.class.getDeclaredField("caseInsensitive");
        caseInsensitiveField.setAccessible(true);
        caseInsensitiveField.set(map, true);

        boolean afterToggleResult = (Boolean) isCaseInsensitiveMethod.invoke(map);
        assertTrue("CompactLinkedMap should report case‑insensitive after flag is set to true", afterToggleResult);
    }
}
