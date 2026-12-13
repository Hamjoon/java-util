package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_computeKeyHashCode_19_SBTest {

    /**
     * Subclass of CompactMap that exposes the protected computeKeyHashCode method
     * and allows us to control the case‑insensitivity flag.
     */
    private static class TestCompactMap extends CompactMap<Object, Object> {
        private final boolean caseInsensitive;

        TestCompactMap(boolean caseInsensitive) {
            this.caseInsensitive = caseInsensitive;
        }

        @Override
        protected boolean isCaseInsensitive() {
            return caseInsensitive;
        }

        int computeKeyHashCodePublic(Object key) {
            return super.computeKeyHashCode(key);
        }
    }

    @Test
    public void testComputeKeyHashCode() {
        // 1. String key, case‑sensitive (isCaseInsensitive == false)
        TestCompactMap mapSensitive = new TestCompactMap(false);
        String caseSensitiveKey = "TestKey";
        assertEquals("Case‑sensitive String should use normal hashCode()",
                caseSensitiveKey.hashCode(),
                mapSensitive.computeKeyHashCodePublic(caseSensitiveKey));

        // 2. String key, case‑insensitive (isCaseInsensitive == true)
        TestCompactMap mapInsensitive = new TestCompactMap(true);
        String caseInsensitiveKey = "TeStKeY";
        int expectedInsensitiveHash = StringUtilities.hashCodeIgnoreCase(caseInsensitiveKey);
        assertEquals("Case‑insensitive String should use StringUtilities.hashCodeIgnoreCase()",
                expectedInsensitiveHash,
                mapInsensitive.computeKeyHashCodePublic(caseInsensitiveKey));

        // 3. Null key
        assertEquals("Null key should return 0",
                0,
                mapSensitive.computeKeyHashCodePublic(null));

        // 4. Key is the map itself
        assertEquals("Key equal to the map instance should return 37",
                37,
                mapSensitive.computeKeyHashCodePublic(mapSensitive));

        // 5. Arbitrary non‑String, non‑null key (e.g., Integer)
        Integer intKey = 12345;
        assertEquals("Non‑String key should use its own hashCode()",
                intKey.hashCode(),
                mapSensitive.computeKeyHashCodePublic(intKey));
    }
}
