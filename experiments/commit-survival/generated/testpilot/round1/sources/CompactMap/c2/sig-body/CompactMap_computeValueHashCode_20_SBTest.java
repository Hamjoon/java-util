package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_computeValueHashCode_20_SBTest {

    /**
     * Subclass exposing the protected computeValueHashCode method for testing.
     */
    private static class TestableCompactMap extends CompactMap<Object, Object> {
        public int compute(Object value) {
            return super.computeValueHashCode(value);
        }
    }

    @Test
    public void testComputeValueHashCode() {
        TestableCompactMap map = new TestableCompactMap();

        // Case 1: value is the map itself → should return 17
        assertEquals("Hash code for the map itself should be 17", 17, map.compute(map));

        // Case 2: value is null → should return 0
        assertEquals("Hash code for null should be 0", 0, map.compute(null));

        // Case 3: regular non‑null value → should delegate to value.hashCode()
        String str = "compact-map-test";
        assertEquals("Hash code should match String.hashCode()", str.hashCode(), map.compute(str));

        Integer number = 42;
        assertEquals("Hash code should match Integer.hashCode()", number.hashCode(), map.compute(number));

        // Custom object with overridden hashCode
        Object custom = new Object() {
            @Override
            public int hashCode() {
                return 123456;
            }
        };
        assertEquals("Hash code should match overridden hashCode()", 123456, map.compute(custom));
    }
}
