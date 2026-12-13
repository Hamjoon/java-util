package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_computeKeyHashCode_18_SBDTest {

    /**
     * Subclass of CompactMap that allows us to control the case‑insensitivity
     * behaviour and expose the protected {@code computeKeyHashCode} method.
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

        /** expose the protected method for testing */
        int compute(Object key) {
            return computeKeyHashCode(key);
        }
    }

    @Test
    public void testComputeKeyHashCode() {
        // 1. Normal String – case‑sensitive (default false)
        TestMap caseSensitiveMap = new TestMap(false);
        String s = "TeSt";
        assertEquals("Case‑sensitive String should use normal hashCode",
                s.hashCode(),
                caseSensitiveMap.compute(s));

        // 2. Normal String – case‑insensitive
        TestMap caseInsensitiveMap = new TestMap(true);
        int expectedIgnoreCase = StringUtilities.hashCodeIgnoreCase(s);
        assertEquals("Case‑insensitive String should use hashCodeIgnoreCase",
                expectedIgnoreCase,
                caseInsensitiveMap.compute(s));

        // 3. Null key
        assertEquals("Null key should yield 0",
                0,
                caseSensitiveMap.compute(null));

        // 4. Self‑referential key (key == map instance)
        assertEquals("Self‑referential key should yield 37",
                37,
                caseSensitiveMap.compute(caseSensitiveMap));

        // 5. Non‑String object (e.g., Integer)
        Integer intKey = 42;
        assertEquals("Non‑String key should use its own hashCode",
                intKey.hashCode(),
                caseSensitiveMap.compute(intKey));
    }
}
