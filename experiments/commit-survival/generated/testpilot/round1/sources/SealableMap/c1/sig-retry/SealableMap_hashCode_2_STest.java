package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SealableMap_hashCode_2_STest {

    @Test
    public void testHashCode() {
        // Create a SealableMap and populate it
        @SuppressWarnings("unchecked")
        SealableMap map1 = new SealableMap();
        map1.put("one", 1);
        map1.put("two", 2);
        int hashBefore = map1.hashCode();

        // A second map with the same entries must produce the same hash code
        @SuppressWarnings("unchecked")
        SealableMap map2 = new SealableMap();
        map2.put("one", 1);
        map2.put("two", 2);
        assertEquals("Hash codes of equal maps should be equal", hashBefore, map2.hashCode());

        // Changing the map must change its hash code
        map1.put("three", 3);
        int hashAfterAdd = map1.hashCode();
        assertNotEquals("Hash code should change after mutation", hashBefore, hashAfterAdd);

        // No further mutations – hash code must stay the same
        int hashAfterNoChange = map1.hashCode();
        assertEquals("Hash code must remain stable when the map is not mutated", hashAfterAdd, hashAfterNoChange);
    }
}
