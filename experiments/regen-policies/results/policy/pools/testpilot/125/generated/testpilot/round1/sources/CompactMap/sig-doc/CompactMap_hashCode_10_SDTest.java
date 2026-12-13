package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class CompactMap_hashCode_10_SDTest {

    @Test
    public void testHashCode() {
        // 1. Empty map should have hash code 0 (sum of no entries)
        CompactMap<String, Integer> empty = new CompactMap<>();
        assertEquals("Empty map hashCode should be 0", 0, empty.hashCode());

        // 2. Populate a map and verify that its hashCode equals the sum of its entry hashCodes
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        int expectedSum = 0;
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            expectedSum += e.hashCode();
        }
        assertEquals("hashCode should be the sum of entry hashCodes", expectedSum, map.hashCode());

        // 3. Two maps with identical content (different insertion order) must have the same hashCode
        CompactMap<String, Integer> map2 = new CompactMap<>();
        map2.put("gamma", 3);
        map2.put("alpha", 1);
        map2.put("beta", 2);

        assertTrue("Maps with same entries must be equal", map.equals(map2));
        assertEquals("Hash codes of equal maps must be identical", map.hashCode(), map2.hashCode());

        // 4. Changing a map must change its hashCode
        int originalHash = map.hashCode();
        map2.put("delta", 4); // mutate map2
        assertNotEquals("Hash code must change after mutation", originalHash, map2.hashCode());

        // 5. Verify handling of null keys and values
        CompactMap<String, String> nullMap = new CompactMap<>();
        nullMap.put(null, null);
        nullMap.put("key", null);
        nullMap.put(null, "value");

        int nullExpected = 0;
        for (Map.Entry<String, String> e : nullMap.entrySet()) {
            nullExpected += e.hashCode(); // Map.Entry's hashCode handles nulls correctly
        }
        assertEquals("Hash code with null keys/values should match sum of entry hashCodes",
                nullExpected, nullMap.hashCode());
    }
}
