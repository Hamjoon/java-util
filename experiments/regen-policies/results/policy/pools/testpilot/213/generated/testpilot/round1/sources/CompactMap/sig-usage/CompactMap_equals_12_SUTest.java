package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link CompactMap#equals(Object)}.
 */
public class CompactMap_equals_12_SUTest {

    @Test
    public void testEquals() {
        // --- equal CompactMap instances with identical content ---
        CompactMap<String, Integer> map1 = new CompactMap<>();
        CompactMap<String, Integer> map2 = new CompactMap<>();
        map1.put("one", 1);
        map1.put("two", 2);
        map2.put("one", 1);
        map2.put("two", 2);
        assertTrue("Two CompactMaps with the same entries must be equal", map1.equals(map2));
        assertTrue("Symmetric equality must hold", map2.equals(map1));

        // --- unequal CompactMap instances (different values) ---
        CompactMap<String, Integer> map3 = new CompactMap<>();
        map3.put("one", 1);
        map3.put("two", 99); // different value
        assertFalse("CompactMaps with different values must not be equal", map1.equals(map3));

        // --- unequal CompactMap instances (different keys) ---
        CompactMap<String, Integer> map4 = new CompactMap<>();
        map4.put("one", 1);
        map4.put("three", 3);
        assertFalse("CompactMaps with different keys must not be equal", map1.equals(map4));

        // --- equality with a standard HashMap having the same entries ---
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("one", 1);
        hashMap.put("two", 2);
        assertTrue("CompactMap should be equal to a regular Map with identical entries", map1.equals(hashMap));
        assertTrue("Regular Map should be equal to CompactMap with identical entries", hashMap.equals(map1));

        // --- comparison with null ---
        assertFalse("CompactMap must not be equal to null", map1.equals(null));

        // --- comparison with an object of a different type ---
        String notAMap = "I am not a map";
        assertFalse("CompactMap must not be equal to an object of a different class", map1.equals(notAMap));
    }
}
