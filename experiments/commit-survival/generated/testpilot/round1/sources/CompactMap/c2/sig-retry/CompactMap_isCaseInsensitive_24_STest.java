package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code isCaseInsensitive()} method of {@link CompactMap}.
 * The test creates a default (case‑sensitive) map and a map explicitly constructed
 * as case‑insensitive via reflection (since the constructor is not public), then
 * invokes the protected method and verifies the returned values.
 */
public class CompactMap_isCaseInsensitive_24_STest {

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // Default constructor creates a case‑sensitive map
        CompactMap caseSensitiveMap = new CompactMap();

        // The case‑insensitive constructor is protected; obtain it via reflection
        Constructor<CompactMap> ciCtor = CompactMap.class.getDeclaredConstructor(boolean.class);
        ciCtor.setAccessible(true);
        CompactMap caseInsensitiveMap = ciCtor.newInstance(true);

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
