package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code isCaseInsensitive()} method of {@link CompactCILinkedSet}.
 * The test creates two instances – one case‑sensitive and one case‑insensitive – and
 * verifies that the method reports the correct mode. Access to the protected method
 * (and the internal flag for the case‑insensitive instance) is obtained via reflection.
 */
public class CompactCILinkedSet_isCaseInsensitive_2_STest {

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // Obtain the protected method via reflection and make it accessible.
        Method isCaseInsensitiveMethod = CompactCILinkedSet.class
                .getDeclaredMethod("isCaseInsensitive");
        isCaseInsensitiveMethod.setAccessible(true);

        // -----------------------------------------------------------------
        // 1. Case‑sensitive instance (expects false)
        // -----------------------------------------------------------------
        // The class provides a no‑arg constructor that creates a case‑sensitive set.
        CompactCILinkedSet caseSensitive = new CompactCILinkedSet();
        boolean caseSensitiveResult = (Boolean) isCaseInsensitiveMethod.invoke(caseSensitive);
        assertFalse("A case‑sensitive CompactCILinkedSet should report false",
                caseSensitiveResult);

        // -----------------------------------------------------------------
        // 2. Case‑insensitive instance (expects true)
        // -----------------------------------------------------------------
        // The public API does not expose a constructor that directly sets the
        // case‑insensitivity flag, so we create a normal instance and flip the
        // internal flag via reflection.
        CompactCILinkedSet caseInsensitive = new CompactCILinkedSet();

        // The field that stores the flag is named "caseInsensitive" in the
        // implementation.  It is private, so we make it accessible.
        Field caseInsensitiveField = CompactCILinkedSet.class.getDeclaredField("caseInsensitive");
        caseInsensitiveField.setAccessible(true);
        caseInsensitiveField.set(caseInsensitive, Boolean.TRUE);

        boolean caseInsensitiveResult = (Boolean) isCaseInsensitiveMethod.invoke(caseInsensitive);
        assertTrue("A case‑insensitive CompactCILinkedSet should report true",
                caseInsensitiveResult);
    }
}
