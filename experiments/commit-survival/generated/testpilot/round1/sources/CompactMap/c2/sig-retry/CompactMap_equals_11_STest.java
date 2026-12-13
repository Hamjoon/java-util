package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;

public class CompactMap_equals_11_STest {

    @Test
    public void testEquals() {
        // two CompactMaps with identical entries (different insertion order) must be equal
        CompactMap<String, Integer> map1 = new CompactMap<>();
        map1.put("a", 1);
        map1.put("b", 2);

        CompactMap<String, Integer> map2 = new CompactMap<>();
        map2.put("b", 2);
        map2.put("a", 1);

        assertTrue("Maps with same entries should be equal", map1.equals(map2));
        assertTrue("Equality must be symmetric", map2.equals(map1));

        // a CompactMap with a different value for a key must not be equal
        CompactMap<String, Integer> map3 = new CompactMap<>();
        map3.put("a", 1);
        map3.put("b", 3);
        assertFalse("Maps with different values should not be equal", map1.equals(map3));

        // equality with null must be false
        assertFalse("Map should not be equal to null", map1.equals(null));

        // equality with a different type (e.g., java.util.HashMap) must be true because CompactMap
        // implements Map and its equals follows the Map contract (compares entries regardless of concrete type)
        HashMap<String, Integer> hashMap = new HashMap<>();
        hashMap.put("a", 1);
        hashMap.put("b", 2);
        assertTrue("CompactMap should be equal to a HashMap with the same entries", map1.equals(hashMap));

        // a map must be equal to itself
        assertTrue("Map should be equal to itself", map1.equals(map1));

        // a copy constructed from the original must be equal, but diverges after mutation
        CompactMap<String, Integer> mapCopy = new CompactMap<>(map1);
        assertTrue("Copy constructed from original should be equal", map1.equals(mapCopy));
        mapCopy.put("c", 3);
        assertFalse("Maps should not be equal after one is mutated", map1.equals(mapCopy));
    }
}
