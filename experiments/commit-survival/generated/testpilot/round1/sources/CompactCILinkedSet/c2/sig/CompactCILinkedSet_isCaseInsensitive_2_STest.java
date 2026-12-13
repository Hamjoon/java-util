package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code isCaseInsensitive()} method of {@link CompactCILinkedSet}.
 * The test creates two instances – one case‑sensitive and one case‑insensitive – and
 * verifies that the method reports the correct mode.  Access to the protected method
 * is obtained via reflection.
 */
public class CompactCILinkedSet_isCaseInsensitive_2_STest {

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // Obtain the protected method via reflection and make it accessible.
        Method isCaseInsensitiveMethod = CompactCILinkedSet.class
                .getDeclaredMethod("isCaseInsensitive");
        isCaseInsensitiveMethod.setAccessible(true);

        // 1. Case‑sensitive instance (expects false)
        CompactCILinkedSet caseSensitive = new CompactCILinkedSet(false);
        boolean caseSensitiveResult = (Boolean) isCaseInsensitiveMethod.invoke(caseSensitive);
        assertFalse("A case‑sensitive CompactCILinkedSet should report false",
                caseSensitiveResult);

        // 2. Case‑insensitive instance (expects true)
        CompactCILinkedSet caseInsensitive = new CompactCILinkedSet(true);
        boolean caseInsensitiveResult = (Boolean) isCaseInsensitiveMethod.invoke(caseInsensitive);
        assertTrue("A case‑insensitive CompactCILinkedSet should report true",
                caseInsensitiveResult);
    }
}
