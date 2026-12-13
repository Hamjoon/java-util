package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_computeKeyHashCode_19_STest {

    /**
     * Subclass that makes the protected {@code computeKeyHashCode} method visible for testing.
     */
    private static class TestableCompactMap extends CompactMap {
        public TestableCompactMap() {
            super();
        }

        public int computeKeyHashCodePublic(Object key) {
            return super.computeKeyHashCode(key);
        }
    }

    @Test
    public void testComputeKeyHashCode() {
        TestableCompactMap map = new TestableCompactMap();

        // 1. Null key must yield hash code 0.
        assertEquals("Null key should produce hash 0", 0, map.computeKeyHashCodePublic(null));

        // 2. A regular key should produce a deterministic, non‑negative hash.
        String key = "sampleKey";
        int hash = map.computeKeyHashCodePublic(key);
        assertTrue("Hash for a non‑null key should be non‑negative", hash >= 0);

        // 3. Equal keys must produce the same hash code.
        Integer a = 42;
        Integer b = Integer.valueOf(42); // distinct object but equal value
        assertEquals("Equal keys must have identical hash codes",
                map.computeKeyHashCodePublic(a),
                map.computeKeyHashCodePublic(b));

        // 4. Different keys are expected to produce different hash codes (most common case).
        Integer c = 43;
        assertNotEquals("Different keys should normally have different hash codes",
                map.computeKeyHashCodePublic(a),
                map.computeKeyHashCodePublic(c));

        // 5. The computation must be deterministic – repeated calls give the same result.
        int first = map.computeKeyHashCodePublic(key);
        int second = map.computeKeyHashCodePublic(key);
        assertEquals("Hash code computation must be deterministic", first, second);
    }
}
