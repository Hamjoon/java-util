package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_computeValueHashCode_18_SBTest {

    @Test
    public void testComputeValueHashCode() {
        // Create a CompactMap instance (raw type to avoid generic complications)
        CompactMap map = new CompactMap();

        // 1. When the value is the map itself, the method should return 17
        int selfHash = map.computeValueHashCode(map);
        assertEquals("Hash code for the map itself should be 17", 17, selfHash);

        // 2. When the value is null, the method should return 0
        int nullHash = map.computeValueHashCode(null);
        assertEquals("Hash code for null should be 0", 0, nullHash);

        // 3. For a regular non‑null object, the method should delegate to the object's hashCode()
        Integer intValue = 42;
        int intHash = map.computeValueHashCode(intValue);
        assertEquals("Hash code should match Integer.hashCode()", intValue.hashCode(), intHash);

        // 4. Verify with a custom object that overrides hashCode()
        Object custom = new Object() {
            @Override
            public int hashCode() {
                return 12345;
            }
        };
        int customHash = map.computeValueHashCode(custom);
        assertEquals("Hash code should match the custom object's hashCode()", 12345, customHash);
    }
}
