package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class CompactMap_equals_12_STest {

    @Test
    public void testEquals() {
        // Create two CompactMap instances with identical contents
        CompactMap<String, Integer> map1 = new CompactMap<>();
        map1.put("a", 1);
        map1.put("b", 2);

        CompactMap<String, Integer> map2 = new CompactMap<>();
        map2.put("a", 1);
        map2.put("b", 2);

        // Reflexive
        assertTrue("Map should be equal to itself", map1.equals(map1));

        // Symmetric and content equality
        assertTrue("Maps with same entries should be equal (map1 vs map2)", map1.equals(map2));
        assertTrue("Maps with same entries should be equal (map2 vs map1)", map2.equals(map1));

        // Different content
        CompactMap<String, Integer> map3 = new CompactMap<>();
        map3.put("a", 1);
        map3.put("b", 3);
        assertFalse("Maps with different values should not be equal", map1.equals(map3));

        // Different size
        CompactMap<String, Integer> map4 = new CompactMap<>();
        map4.put("a", 1);
        assertFalse("Maps with different sizes should not be equal", map1.equals(map4));

        // Null comparison
        assertFalse("Map should not be equal to null", map1.equals(null));

        // Comparison with a different Map implementation having the same entries
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("a", 1);
        hashMap.put("b", 2);
        assertTrue("CompactMap should be equal to a standard Map with same entries", map1.equals(hashMap));

        // Ensure that the equality is not true when the other map has a different entry
        hashMap.put("c", 3);
        assertFalse("CompactMap should not be equal when the other map has extra entries", map1.equals(hashMap));
    }
}
