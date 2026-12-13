package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

@SuppressWarnings("unchecked")
public class SealableMap_hashCode_2_STest {

    @Test
    public void testHashCode() {
        // Create first map and populate it
        SealableMap map1 = new SealableMap();
        map1.put("a", 1);
        map1.put("b", 2);
        int hash1 = map1.hashCode();

        // Create second map with the same entries – hash codes must be equal
        SealableMap map2 = new SealableMap();
        map2.put("a", 1);
        map2.put("b", 2);
        int hash2 = map2.hashCode();
        assertEquals("Hash codes of maps with identical contents should be equal", hash1, hash2);

        // Change map1 – hash code must change
        map1.put("c", 3);
        int hashAfterChange = map1.hashCode();
        assertNotEquals("Hash code should change after the map content changes", hash1, hashAfterChange);
    }
}
