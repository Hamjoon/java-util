package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_computeValueHashCode_20_SBTest {

    /**
     * Subclass of CompactMap that makes the protected {@code computeValueHashCode}
     * method publicly accessible for testing.
     */
    private static class TestCompactMap extends CompactMap<Object, Object> {
        public int compute(Object value) {
            return computeValueHashCode(value);
        }
    }

    @Test
    public void testComputeValueHashCode() {
        TestCompactMap map = new TestCompactMap();

        // 1. When the value is the map itself, the method should return the sentinel 17.
        assertEquals("Hash code for map itself should be 17", 17, map.compute(map));

        // 2. When the value is null, the method should return 0.
        assertEquals("Hash code for null should be 0", 0, map.compute(null));

        // 3. For a regular non‑null object, the method should delegate to the object's hashCode().
        String sample = "hello world";
        assertEquals("Hash code should match the object's hashCode()", sample.hashCode(), map.compute(sample));

        // 4. Verify that a custom hashCode implementation is respected.
        Object custom = new Object() {
            @Override
            public int hashCode() {
                return 12345;
            }
        };
        assertEquals("Custom hashCode should be returned unchanged", 12345, map.compute(custom));
    }
}
