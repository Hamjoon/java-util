package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class CompactSet_isCaseInsensitive_10_SBTest {

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // Create a default CompactSet instance (case‑sensitive by default)
        CompactSet<String> set = new CompactSet<>();

        // Access the protected isCaseInsensitive() method via reflection
        Method isCaseInsensitiveMethod = CompactSet.class.getDeclaredMethod("isCaseInsensitive");
        isCaseInsensitiveMethod.setAccessible(true);
        boolean caseInsensitive = (Boolean) isCaseInsensitiveMethod.invoke(set);

        // Verify that the default CompactSet is NOT case‑insensitive
        assertFalse("CompactSet should be case‑sensitive by default", caseInsensitive);
    }
}
