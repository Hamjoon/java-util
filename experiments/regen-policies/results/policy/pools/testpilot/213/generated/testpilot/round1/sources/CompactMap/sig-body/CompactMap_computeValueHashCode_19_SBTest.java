package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_computeValueHashCode_19_SBTest {

    /**
     * Subclass that exposes the protected computeValueHashCode method for testing.
     */
    private static class TestCompactMap extends CompactMap<Object, Object> {
        public int computeValueHashCodePublic(Object value) {
            return super.computeValueHashCode(value);
        }
    }

    @Test
    public void testComputeValueHashCode() {
        TestCompactMap map = new TestCompactMap();

        // 1. When the value is the map itself, the method should return 17.
        int selfHash = map.computeValueHashCodePublic(map);
        assertEquals("Hash code for map referencing itself should be 17", 17, selfHash);

        // 2. When the value is null, the method should return 0.
        int nullHash = map.computeValueHashCodePublic(null);
        assertEquals("Hash code for null value should be 0", 0, nullHash);

        // 3. For a regular non‑null object, the method should delegate to the object's hashCode().
        Object obj = new Object() {
            @Override
            public int hashCode() {
                return 123456;
            }
        };
        int objHash = map.computeValueHashCodePublic(obj);
        assertEquals("Hash code should match the object's hashCode()", 123456, objHash);

        // 4. For a different object with default hashCode, ensure the returned value equals its hashCode().
        Object defaultObj = new Object();
        int defaultHash = map.computeValueHashCodePublic(defaultObj);
        assertEquals("Hash code should equal default object's hashCode()", defaultObj.hashCode(), defaultHash);
    }
}
