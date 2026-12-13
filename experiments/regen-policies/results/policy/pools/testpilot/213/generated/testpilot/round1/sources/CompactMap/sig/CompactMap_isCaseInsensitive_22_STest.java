package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_isCaseInsensitive_22_STest {

    // Subclass that exposes the protected isCaseInsensitive() method
    private static class TestCompactMap extends CompactMap {
        TestCompactMap(boolean caseInsensitive) {
            super(caseInsensitive);
        }

        boolean exposeIsCaseInsensitive() {
            return super.isCaseInsensitive();
        }
    }

    @Test
    public void testIsCaseInsensitive() {
        // When constructed as case‑insensitive the flag should be true
        TestCompactMap caseInsensitiveMap = new TestCompactMap(true);
        assertTrue("Expected map to be case‑insensitive", caseInsensitiveMap.exposeIsCaseInsensitive());

        // When constructed as case‑sensitive the flag should be false
        TestCompactMap caseSensitiveMap = new TestCompactMap(false);
        assertFalse("Expected map to be case‑sensitive", caseSensitiveMap.exposeIsCaseInsensitive());
    }
}
