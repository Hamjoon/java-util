package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link CaseInsensitiveMap#equals(Object)}.
 */
public class CaseInsensitiveMap_equals_10_SDUTest {

    @Test
    public void testEquals() {
        // Create first map with mixed‑case keys
        CaseInsensitiveMap<String, Integer> map1 = new CaseInsensitiveMap<>();
        map1.put("One", 1);
        map1.put("TWO", 2);
        map1.put("ThReE", 3);

        // Create second map with the same logical keys but different casing
        CaseInsensitiveMap<String, Integer> map2 = new CaseInsensitiveMap<>();
        map2.put("one", 1);
        map2.put("two", 2);
        map2.put("three", 3);

        // They should be equal because key comparison is case‑insensitive
        assertTrue("Maps with same entries (different key case) must be equal", map1.equals(map2));
        assertTrue("Symmetric equality must hold", map2.equals(map1));

        // Changing a value makes them unequal
        map2.put("ONE", 99);
        assertFalse("Maps differing by a value must not be equal", map1.equals(map2));

        // Restore the original value
        map2.put("ONE", 1);
        assertTrue("Maps are equal again after restoring the value", map1.equals(map2));

        // Adding an extra entry makes them unequal
        map2.put("four", 4);
        assertFalse("Maps with different number of entries must not be equal", map1.equals(map2));

        // Equality with a plain HashMap that has the same entries (same case) should be true
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("ONE", 1);
        hashMap.put("two", 2);
        hashMap.put("THREE", 3);
        assertTrue("CaseInsensitiveMap should be equal to a regular Map with matching keys/values", map1.equals(hashMap));
        assertTrue("Regular Map should be equal to CaseInsensitiveMap with matching keys/values", hashMap.equals(map1));

        // Equality with null must be false
        assertFalse("Map must not be equal to null", map1.equals(null));

        // Equality with an object of a different type must be false
        assertFalse("Map must not be equal to an object of a different type", map1.equals("not a map"));
    }
}
