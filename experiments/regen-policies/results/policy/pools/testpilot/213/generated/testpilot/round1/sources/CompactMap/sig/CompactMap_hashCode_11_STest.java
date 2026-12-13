package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_hashCode_11_STest {

    @Test
    public void testHashCode() {
        // Create two maps with identical entries but inserted in different order
        CompactMap<String, Integer> map1 = new CompactMap<>();
        map1.put("alpha", 1);
        map1.put("beta", 2);
        map1.put(null, null); // include a null key/value pair

        CompactMap<String, Integer> map2 = new CompactMap<>();
        map2.put("beta", 2);
        map2.put(null, null);
        map2.put("alpha", 1);

        // Verify that the maps are equal according to Map.equals()
        assertEquals("Maps with same entries should be equal", map1, map2);

        // Their hashCodes must also be equal (Map contract)
        assertEquals("Equal maps must have identical hashCode", map1.hashCode(), map2.hashCode());

        // Capture the original hashCode
        int originalHash = map1.hashCode();

        // Mutate map1 and ensure the hashCode changes
        map1.put("gamma", 3);
        int mutatedHash = map1.hashCode();
        assertNotEquals("HashCode should change after mutation", originalHash, mutatedHash);

        // Remove the added entry and verify hashCode returns to original value
        map1.remove("gamma");
        assertEquals("HashCode should revert after removing the mutation", originalHash, map1.hashCode());

        // Verify that a map with different content has a different hashCode
        CompactMap<String, Integer> differentMap = new CompactMap<>();
        differentMap.put("alpha", 1);
        differentMap.put("beta", 99); // different value
        differentMap.put(null, null);
        assertNotEquals("Maps with different entries should have different hashCodes", map1.hashCode(), differentMap.hashCode());
    }
}
