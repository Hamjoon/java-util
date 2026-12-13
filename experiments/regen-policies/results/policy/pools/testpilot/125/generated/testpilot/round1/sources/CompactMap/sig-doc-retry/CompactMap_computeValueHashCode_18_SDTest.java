package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_computeValueHashCode_18_SDTest {

    /**
     * Subclass that exposes the protected {@code computeValueHashCode} method for testing.
     */
    private static class TestMap extends CompactMap<Object, Object> {
        int compute(Object value) {
            return computeValueHashCode(value);
        }
    }

    @Test
    public void testComputeValueHashCode() {
        TestMap map = new TestMap();

        // 1. Null value should yield 0
        assertEquals("Hash code for null should be 0", 0, map.compute(null));

        // 2. Self‑referential value (the map itself) should yield its identity hash code
        int expectedSelfHash = System.identityHashCode(map);
        assertEquals("Hash code for self‑reference should be its identity hash code",
                     expectedSelfHash, map.compute(map));

        // 3. Normal non‑null value – String
        String str = "compact-map-test";
        assertEquals("Hash code should match the value's hashCode()", str.hashCode(), map.compute(str));

        // 4. Normal non‑null value – Integer
        Integer intVal = 42;
        assertEquals("Hash code should match the value's hashCode()", intVal.hashCode(), map.compute(intVal));

        // 5. Custom object with overridden hashCode
        Object custom = new Object() {
            @Override
            public int hashCode() {
                return 123456;
            }
        };
        assertEquals("Hash code should use the overridden hashCode()", 123456, map.compute(custom));
    }
}
