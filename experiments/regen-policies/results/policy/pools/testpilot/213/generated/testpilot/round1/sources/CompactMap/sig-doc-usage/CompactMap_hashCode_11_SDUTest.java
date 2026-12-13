package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class CompactMap_hashCode_11_SDUTest {

    @Test
    public void testHashCode() {
        // Create a CompactMap and populate it with a few entries
        CompactMap<String, Integer> map1 = new CompactMap<>();
        map1.put("a", 1);
        map1.put("b", 2);

        // Compute the expected hash code according to the Map contract:
        // sum of (keyHash ^ valueHash) for each entry
        int expected = 0;
        for (Map.Entry<String, Integer> e : map1.entrySet()) {
            int keyHash   = (e.getKey()   == null) ? 0 : e.getKey().hashCode();
            int valueHash = (e.getValue() == null) ? 0 : e.getValue().hashCode();
            expected += (keyHash ^ valueHash);
        }

        // Verify that CompactMap.hashCode() follows the contract
        assertEquals("Hash code should equal the sum of entry hash codes", expected, map1.hashCode());

        // Create a second map with the same entries but inserted in a different order
        CompactMap<String, Integer> map2 = new CompactMap<>();
        map2.put("b", 2);
        map2.put("a", 1);

        // The hash codes must be identical regardless of insertion order
        assertEquals("Hash codes must be order‑independent", map1.hashCode(), map2.hashCode());

        // The maps should also be equal according to CompactMap.equals()
        assertTrue("Maps with identical entries must be equal", map1.equals(map2));

        // Mutate the first map and ensure the hash code changes
        map1.remove("a");
        assertNotEquals("Hash code must change after mutation", expected, map1.hashCode());
    }
}
