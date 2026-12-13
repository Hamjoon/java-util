package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code isCaseInsensitive()} method of {@link CompactMap}.
 * The test creates a default (case‑sensitive) map and a map explicitly constructed
 * as case‑insensitive, then uses reflection to invoke the protected method and
 * verifies the returned values.
 */
public class CompactMap_isCaseInsensitive_24_STest {

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // Default constructor creates a case‑sensitive map
        CompactMap caseSensitiveMap = new CompactMap();

        // Constructor with a boolean argument creates a case‑insensitive map
        // (the library defines such a constructor; if it does not exist, the test will
        // fail at compile time, which correctly signals a mismatch with the library.)
        CompactMap caseInsensitiveMap = new CompactMap(true);

        // Access the protected method via reflection
        Method isCaseInsensitiveMethod = CompactMap.class.getDeclaredMethod("isCaseInsensitive");
        isCaseInsensitiveMethod.setAccessible(true);

        // Verify the default map reports false
        boolean resultSensitive = (Boolean) isCaseInsensitiveMethod.invoke(caseSensitiveMap);
        assertFalse("CompactMap created with the default constructor should be case‑sensitive",
                resultSensitive);

        // Verify the explicitly case‑insensitive map reports true
        boolean resultInsensitive = (Boolean) isCaseInsensitiveMethod.invoke(caseInsensitiveMap);
        assertTrue("CompactMap created with the case‑insensitive constructor should report true",
                resultInsensitive);
    }
}
