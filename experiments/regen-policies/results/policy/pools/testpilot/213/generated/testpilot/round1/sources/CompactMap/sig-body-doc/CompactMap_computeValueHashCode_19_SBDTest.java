package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_computeValueHashCode_19_SBDTest {

    /**
     * Subclass that exposes the protected computeValueHashCode method for testing.
     */
    private static class TestCompactMap extends CompactMap<Object, Object> {
        public int computeHash(Object value) {
            return super.computeValueHashCode(value);
        }
    }

    @Test
    public void testComputeValueHashCode() {
        TestCompactMap map = new TestCompactMap();

        // 1. Null value should yield 0
        assertEquals("Null value should return 0", 0, map.computeHash(null));

        // 2. Self‑reference (value == this map) should yield 17
        assertEquals("Self‑reference should return 17", 17, map.computeHash(map));

        // 3. Regular non‑null object should return its own hashCode
        String sample = "sampleString";
        assertEquals("Regular object should return its hashCode",
                sample.hashCode(), map.computeHash(sample));

        // 4. Object with overridden hashCode should return the overridden value
        Object custom = new Object() {
            @Override
            public int hashCode() {
                return 12345;
            }
        };
        assertEquals("Custom hashCode should be returned",
                12345, map.computeHash(custom));
    }
}
