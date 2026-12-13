package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_computeKeyHashCode_17_SBDTest {

    /**
     * Simple concrete subclass that exposes the protected {@code computeKeyHashCode}
     * method and allows us to control the case‑insensitivity flag.
     */
    private static class TestMap extends CompactMap<Object, Object> {
        private final boolean caseInsensitive;

        TestMap(boolean caseInsensitive) {
            this.caseInsensitive = caseInsensitive;
        }

        @Override
        protected boolean isCaseInsensitive() {
            return caseInsensitive;
        }

        /** Public wrapper used by the test cases. */
        int compute(Object key) {
            return computeKeyHashCode(key);
        }
    }

    @Test
    public void testComputeKeyHashCode() {
        // -----------------------------------------------------------------
        // 1. Normal (case‑sensitive) String key
        // -----------------------------------------------------------------
        TestMap caseSensitiveMap = new TestMap(false);
        String normal = "HelloWorld";
        assertEquals("Case‑sensitive String should use its own hashCode()",
                normal.hashCode(),
                caseSensitiveMap.compute(normal));

        // -----------------------------------------------------------------
        // 2. Case‑insensitive String key
        // -----------------------------------------------------------------
        TestMap caseInsensitiveMap = new TestMap(true);
        // StringUtilities.hashCodeIgnoreCase is the algorithm used by CompactMap
        int expectedIgnoreCase = StringUtilities.hashCodeIgnoreCase(normal);
        assertEquals("Case‑insensitive String should use hashCodeIgnoreCase()",
                expectedIgnoreCase,
                caseInsensitiveMap.compute(normal));

        // -----------------------------------------------------------------
        // 3. Null key
        // -----------------------------------------------------------------
        assertEquals("Null key must yield 0",
                0,
                caseSensitiveMap.compute(null));

        // -----------------------------------------------------------------
        // 4. Self‑referential key (key == map instance)
        // -----------------------------------------------------------------
        assertEquals("Self‑referential key must yield constant 37",
                37,
                caseSensitiveMap.compute(caseSensitiveMap));

        // -----------------------------------------------------------------
        // 5. Arbitrary non‑String, non‑null key (e.g., Integer)
        // -----------------------------------------------------------------
        Integer number = 42;
        assertEquals("Non‑String key should delegate to its own hashCode()",
                number.hashCode(),
                caseSensitiveMap.compute(number));
    }
}
