package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_hashCode_10_STest {

    @Test
    public void testHashCode() {
        // Two maps with the same entries (different insertion order) must have identical hash codes
        CompactMap<String, Integer> map1 = new CompactMap<>();
        map1.put("a", 1);
        map1.put("b", 2);

        CompactMap<String, Integer> map2 = new CompactMap<>();
        map2.put("b", 2);
        map2.put("a", 1);

        assertEquals("Hash codes should be equal for maps with identical entries", map1.hashCode(), map2.hashCode());

        // Changing the content must change the hash code
        int originalHash = map1.hashCode();
        map1.put("c", 3);
        assertNotEquals("Hash code should change after mutating the map", originalHash, map1.hashCode());

        // An empty CompactMap should have a hash code of 0 (consistent with java.util.Map contract)
        CompactMap<String, Integer> emptyMap = new CompactMap<>();
        assertEquals("Empty map should have hash code 0", 0, emptyMap.hashCode());
    }
}
