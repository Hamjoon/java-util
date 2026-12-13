package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code isCaseInsensitive()} method of {@link CompactSet}.
 * The test uses reflection to access the method and verifies its return value
 * for both case‑sensitive (default) and case‑insensitive constructions.
 */
public class CompactSet_isCaseInsensitive_10_STest {

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // ----- case‑sensitive instance (default constructor) -----
        CompactSet<Object> caseSensitive = new CompactSet<>();
        Method mi = CompactSet.class.getDeclaredMethod("isCaseInsensitive");
        mi.setAccessible(true);
        boolean caseSensitiveResult = (Boolean) mi.invoke(caseSensitive);
        assertFalse("Default CompactSet should be case‑sensitive", caseSensitiveResult);

        // ----- case‑insensitive instance (constructor with flag) -----
        // CompactSet has a constructor that accepts a boolean indicating case‑insensitivity.
        CompactSet<Object> caseInsensitive = new CompactSet<Object>(true);
        boolean caseInsensitiveResult = (Boolean) mi.invoke(caseInsensitive);
        assertTrue("CompactSet constructed with true should be case‑insensitive", caseInsensitiveResult);
    }
}
