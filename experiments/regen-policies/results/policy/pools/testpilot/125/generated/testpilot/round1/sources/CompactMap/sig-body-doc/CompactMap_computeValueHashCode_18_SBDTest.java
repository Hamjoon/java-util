package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_computeValueHashCode_18_SBDTest {

    /**
     * Subclass of CompactMap that exposes the protected computeValueHashCode method
     * for testing purposes.
     */
    private static class TestCompactMap extends CompactMap<Object, Object> {
        public int publicComputeValueHashCode(Object value) {
            return computeValueHashCode(value);
        }
    }

    @Test
    public void testComputeValueHashCode() {
        TestCompactMap map = new TestCompactMap();

        // 1. Null value should yield 0
        assertEquals("Null value should return 0", 0, map.publicComputeValueHashCode(null));

        // 2. Self‑reference (value == this map) should yield 17
        assertEquals("Self‑reference should return 17", 17, map.publicComputeValueHashCode(map));

        // 3. Ordinary non‑null object should return its hashCode()
        String sample = "testString";
        assertEquals("Ordinary object should return its hashCode",
                sample.hashCode(),
                map.publicComputeValueHashCode(sample));

        // 4. Object with overridden hashCode should return the overridden value
        Object custom = new Object() {
            @Override
            public int hashCode() {
                return 42_424;
            }
        };
        assertEquals("Custom hashCode should be returned",
                42_424,
                map.publicComputeValueHashCode(custom));
    }
}
