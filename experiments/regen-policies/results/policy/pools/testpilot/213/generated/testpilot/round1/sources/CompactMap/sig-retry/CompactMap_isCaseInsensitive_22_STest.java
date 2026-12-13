package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.*;

public class CompactMap_isCaseInsensitive_22_STest {

    // Subclass that exposes the protected isCaseInsensitive() method
    private static class TestCompactMap extends CompactMap {
        TestCompactMap(boolean caseInsensitive) {
            // CompactMap does not have a constructor that takes a boolean.
            // Use the Map‑based constructor and then set the protected flag directly.
            super(new HashMap<>());
            this.caseInsensitive = caseInsensitive;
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
