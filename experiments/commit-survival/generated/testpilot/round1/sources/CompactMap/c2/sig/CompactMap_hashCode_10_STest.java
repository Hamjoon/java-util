package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Objects;

public class CompactMap_hashCode_10_STest {

    @Test
    public void testHashCode() {
        // Create two maps with identical entries but inserted in different order
        CompactMap<String, Integer> map1 = new CompactMap<>();
        map1.put("a", 1);
        map1.put("b", 2);

        CompactMap<String, Integer> map2 = new CompactMap<>();
        map2.put("b", 2);
        map2.put("a", 1);

        // Hash codes must be equal because the logical content is the same
        assertEquals("Hash codes of maps with same entries should be equal", map1.hashCode(), map2.hashCode());

        // Consistency: repeated calls return the same value
        int firstHash = map1.hashCode();
        int secondHash = map1.hashCode();
        assertEquals("Hash code should be consistent across multiple invocations", firstHash, secondHash);

        // A map with a different entry must have a different hash code
        CompactMap<String, Integer> map3 = new CompactMap<>();
        map3.put("a", 1);
        map3.put("b", 3); // different value for key "b"
        assertNotEquals("Hash codes should differ when map contents differ", map1.hashCode(), map3.hashCode());

        // Changing the map after hashCode calculation must affect the hash code
        int originalHash = map1.hashCode();
        map1.put("c", 5);
        int modifiedHash = map1.hashCode();
        assertNotEquals("Hash code should change after the map is mutated", originalHash, modifiedHash);

        // Verify that the hash code follows the contract of Map.hashCode():
        // sum of entry hash codes (key.hashCode() ^ value.hashCode())
        int expectedHash = 0;
        for (CompactMap.Entry<String, Integer> e : map2.entrySet()) {
            expectedHash += Objects.hashCode(e.getKey()) ^ Objects.hashCode(e.getValue());
        }
        assertEquals("Hash code should match the sum of entry hash codes", expectedHash, map2.hashCode());
    }
}
