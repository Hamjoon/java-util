package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code isCaseInsensitive()} method of {@link CompactCILinkedSet}.
 * The method is accessed via reflection because it is not public.
 */
public class CompactCILinkedSet_isCaseInsensitive_2_STest {

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // --------------------------------------------------------------------
        // 1. Default construction – should be case‑sensitive (i.e. false)
        // --------------------------------------------------------------------
        CompactCILinkedSet defaultSet = new CompactCILinkedSet();   // default = case‑sensitive
        Method isCaseInsensitive = CompactCILinkedSet.class
                .getDeclaredMethod("isCaseInsensitive");
        isCaseInsensitive.setAccessible(true);
        boolean resultDefault = (Boolean) isCaseInsensitive.invoke(defaultSet);
        assertFalse("Default CompactCILinkedSet should be case‑sensitive", resultDefault);

        // --------------------------------------------------------------------
        // 2. Construction with the case‑insensitive flag set to true
        // --------------------------------------------------------------------
        CompactCILinkedSet ciSet = new CompactCILinkedSet(true);   // explicitly case‑insensitive
        boolean resultCi = (Boolean) isCaseInsensitive.invoke(ciSet);
        assertTrue("CompactCILinkedSet constructed with true should be case‑insensitive", resultCi);

        // --------------------------------------------------------------------
        // 3. Construction with the case‑insensitive flag set to false
        // --------------------------------------------------------------------
        CompactCILinkedSet csSet = new CompactCILinkedSet(false); // explicitly case‑sensitive
        boolean resultCs = (Boolean) isCaseInsensitive.invoke(csSet);
        assertFalse("CompactCILinkedSet constructed with false should be case‑sensitive", resultCs);
    }
}
