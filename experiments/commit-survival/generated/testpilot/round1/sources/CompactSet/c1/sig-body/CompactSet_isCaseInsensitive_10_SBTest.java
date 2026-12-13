package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code isCaseInsensitive()} method of {@link CompactSet}.
 * The method is accessed via reflection because it is not public.
 */
public class CompactSet_isCaseInsensitive_10_SBTest {

    /**
     * Verifies that a newly created CompactSet reports {@code false} for
     * {@code isCaseInsensitive()}. The test accesses the protected method
     * using reflection and asserts the expected result.
     */
    @Test
    public void testIsCaseInsensitive() throws Exception {
        // Create a default CompactSet instance (no case‑insensitivity flag supplied)
        CompactSet<String> set = new CompactSet<>();

        // Obtain the protected method via reflection
        Method isCaseInsensitiveMethod = CompactSet.class.getDeclaredMethod("isCaseInsensitive");
        isCaseInsensitiveMethod.setAccessible(true);

        // Invoke the method on the instance
        boolean result = (Boolean) isCaseInsensitiveMethod.invoke(set);

        // The default implementation should return false
        assertFalse("CompactSet should be case‑sensitive by default", result);
    }
}
