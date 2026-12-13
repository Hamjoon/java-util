package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code isCaseInsensitive()} method of {@link CompactSet}.
 * The test creates a default (case‑sensitive) set and a case‑insensitive set
 * (using the constructor that accepts a boolean flag) and verifies that the
 * method reports the correct state for each instance.
 */
public class CompactSet_isCaseInsensitive_10_STest {

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // Default constructor – should be case‑sensitive.
        CompactSet caseSensitiveSet = new CompactSet();

        // Constructor that enables case‑insensitivity (if such a constructor exists).
        // If the library does not provide this constructor, the test will fail,
        // indicating that the API contract has changed.
        CompactSet caseInsensitiveSet = new CompactSet(true);

        // Access the protected method via reflection.
        Method isCaseInsensitiveMethod = CompactSet.class.getDeclaredMethod("isCaseInsensitive");
        isCaseInsensitiveMethod.setAccessible(true);

        boolean caseSensitiveResult = (Boolean) isCaseInsensitiveMethod.invoke(caseSensitiveSet);
        boolean caseInsensitiveResult = (Boolean) isCaseInsensitiveMethod.invoke(caseInsensitiveSet);

        // Verify the expected behaviour.
        assertFalse("Default CompactSet should be case‑sensitive", caseSensitiveResult);
        assertTrue("CompactSet constructed with true should be case‑insensitive", caseInsensitiveResult);
    }
}
