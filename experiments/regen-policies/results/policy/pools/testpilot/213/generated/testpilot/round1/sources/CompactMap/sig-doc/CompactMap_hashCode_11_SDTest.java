package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class CompactMap_hashCode_11_SDTest {

    @Test
    public void testHashCode() {
        // Create two maps with the same entries but inserted in different order
        CompactMap<String, Integer> map1 = new CompactMap<>();
        map1.put("a", 1);
        map1.put("b", 2);

        CompactMap<String, Integer> map2 = new CompactMap<>();
        map2.put("b", 2);
        map2.put("a", 1);

        // Hash codes must be equal because the maps are equal
        assertEquals("Hash codes of equal maps should match", map1.hashCode(), map2.hashCode());

        // Verify that the hash code equals the sum of the entry hash codes
        int expectedSum = 0;
        for (Map.Entry<String, Integer> e : map1.entrySet()) {
            expectedSum += e.hashCode();
        }
        assertEquals("Hash code should be the sum of its entries' hash codes", expectedSum, map1.hashCode());

        // Changing a map must change its hash code
        map2.put("c", 3);
        assertNotEquals("Hash code must change after mutation", map1.hashCode(), map2.hashCode());

        // Restoring equality should restore identical hash codes
        map2.remove("c");
        assertEquals("Hash codes should be equal after maps become equal again", map1.hashCode(), map2.hashCode());
    }
}
