package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class CompactMap_isCaseInsensitive_24_SBTest {

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // Obtain the protected method via reflection
        Method isCaseInsensitiveMethod = CompactMap.class.getDeclaredMethod("isCaseInsensitive");
        isCaseInsensitiveMethod.setAccessible(true);

        // 1. Verify a map created as case‑sensitive reports false
        CompactMap caseSensitiveMap = new CompactMap(false);
        boolean caseSensitiveResult = (Boolean) isCaseInsensitiveMethod.invoke(caseSensitiveMap);
        assertFalse("Expected isCaseInsensitive() to be false for a case‑sensitive map", caseSensitiveResult);

        // 2. Verify a map created as case‑insensitive reports true
        CompactMap caseInsensitiveMap = new CompactMap(true);
        boolean caseInsensitiveResult = (Boolean) isCaseInsensitiveMethod.invoke(caseInsensitiveMap);
        assertTrue("Expected isCaseInsensitive() to be true for a case‑insensitive map", caseInsensitiveResult);
    }
}
