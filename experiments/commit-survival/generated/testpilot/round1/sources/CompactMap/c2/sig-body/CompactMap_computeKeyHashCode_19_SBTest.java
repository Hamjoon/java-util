package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_computeKeyHashCode_19_SBTest {

    /**
     * Subclass of CompactMap that exposes the protected computeKeyHashCode method
     * and allows us to control the case‑insensitivity flag.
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

        /** Public wrapper for the protected method under test. */
        int compute(Object key) {
            return super.computeKeyHashCode(key);
        }
    }

    @Test
    public void testComputeKeyHashCode() {
        // 1. Non‑case‑insensitive String – should use normal hashCode()
        TestMap mapNormal = new TestMap(false);
        String s1 = "HelloWorld";
        assertEquals("Normal String hash should be its hashCode()", s1.hashCode(),
                mapNormal.compute(s1));

        // 2. Case‑insensitive String – should use StringUtilities.hashCodeIgnoreCase()
        TestMap mapCaseInsensitive = new TestMap(true);
        String s2 = "HeLLoWoRLd";
        int expectedIgnoreCase = StringUtilities.hashCodeIgnoreCase(s2);
        assertEquals("Case‑insensitive String hash should use StringUtilities.hashCodeIgnoreCase",
                expectedIgnoreCase, mapCaseInsensitive.compute(s2));

        // 3. Null key – should return 0
        assertEquals("Null key should yield 0", 0, mapNormal.compute(null));

        // 4. Key that is the map itself – should return constant 37
        assertEquals("Key equal to the map itself should yield 37", 37, mapNormal.compute(mapNormal));

        // 5. Arbitrary non‑String, non‑null key – should return its hashCode()
        Object otherKey = new Object();
        int expectedOtherHash = otherKey.hashCode();
        assertEquals("Non‑String key should return its own hashCode()", expectedOtherHash,
                mapNormal.compute(otherKey));
    }
}
