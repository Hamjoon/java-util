package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_computeKeyHashCode_18_SBTest {

    /**
     * Subclass that exposes the protected computeKeyHashCode method and allows us to
     * control the case‑insensitivity flag used by CompactMap.
     */
    private static class TestMap extends CompactMap {
        private boolean caseInsensitive = false;

        TestMap() {
            super();
        }

        void setCaseInsensitive(boolean ci) {
            this.caseInsensitive = ci;
        }

        @Override
        protected boolean isCaseInsensitive() {
            return caseInsensitive;
        }

        int compute(Object key) {
            return super.computeKeyHashCode(key);
        }
    }

    @Test
    public void testComputeKeyHashCode() {
        TestMap map = new TestMap();

        // 1. Normal (case‑sensitive) String key
        map.setCaseInsensitive(false);
        String caseSensitiveKey = "HelloWorld";
        assertEquals("Case‑sensitive String should use its own hashCode()",
                caseSensitiveKey.hashCode(),
                map.compute(caseSensitiveKey));

        // 2. Case‑insensitive String key
        map.setCaseInsensitive(true);
        String caseInsensitiveKey = "HeLLo";
        int expectedIgnoreCase = StringUtilities.hashCodeIgnoreCase(caseInsensitiveKey);
        assertEquals("Case‑insensitive String should use hashCodeIgnoreCase()",
                expectedIgnoreCase,
                map.compute(caseInsensitiveKey));

        // 3. Null key
        assertEquals("Null key should return 0",
                0,
                map.compute(null));

        // 4. The map itself as a key
        assertEquals("Key equal to the map instance should return 37",
                37,
                map.compute(map));

        // 5. Arbitrary non‑String, non‑null key (e.g., Integer)
        Integer intKey = 12345;
        assertEquals("Non‑String key should use its own hashCode()",
                intKey.hashCode(),
                map.compute(intKey));
    }
}
