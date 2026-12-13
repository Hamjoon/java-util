package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code isCaseInsensitive()} method of {@link CompactSet}.
 * The method is protected, so we access it via reflection.
 */
public class CompactSet_isCaseInsensitive_20_SBTest {

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // Create a plain CompactSet instance using its public no‑arg constructor.
        CompactSet<Object> set = new CompactSet<>();

        // Obtain the protected method via reflection.
        Method isCaseInsensitiveMethod = CompactSet.class.getDeclaredMethod("isCaseInsensitive");
        isCaseInsensitiveMethod.setAccessible(true);

        // Invoke the method and verify the default behaviour (case‑sensitive => false).
        boolean caseInsensitive = (boolean) isCaseInsensitiveMethod.invoke(set);
        assertFalse("CompactSet should be case‑sensitive by default (isCaseInsensitive == false)", caseInsensitive);
    }
}
