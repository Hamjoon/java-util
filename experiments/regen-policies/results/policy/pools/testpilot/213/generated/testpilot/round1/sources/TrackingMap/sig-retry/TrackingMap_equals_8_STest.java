package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class TrackingMap_equals_8_STest {

    @Test
    public void testEquals() {
        // Empty maps should be equal
        TrackingMap<String, Integer> map1 = new TrackingMap<String, Integer>();
        TrackingMap<String, Integer> map2 = new TrackingMap<String, Integer>();
        assertTrue(map1.equals(map2));
        assertTrue(map2.equals(map1));

        // Same reference is equal
        assertTrue(map1.equals(map1));

        // Null and unrelated types are not equal
        assertFalse(map1.equals(null));
        assertFalse(map1.equals("not a map"));

        // Populate both maps with identical entries
        map1.put("a", 1);
        map1.put("b", 2);
        map2.put("a", 1);
        map2.put("b", 2);
        assertTrue(map1.equals(map2));
        assertTrue(map2.equals(map1));

        // Changing a value makes them unequal
        map2.put("b", 3);
        assertFalse(map1.equals(map2));

        // Restoring the original value makes them equal again
        map2.put("b", 2);
        assertTrue(map1.equals(map2));

        // Adding an extra entry makes them unequal
        map2.put("c", 3);
        assertFalse(map1.equals(map2));

        // Removing the extra entry restores equality
        map2.remove("c");
        assertTrue(map1.equals(map2));

        // Equality should work against a regular HashMap with the same contents
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("a", 1);
        hashMap.put("b", 2);
        assertTrue(map1.equals(hashMap));
        // HashMap's equals is symmetric, so this should also be true
        assertTrue(hashMap.equals(map1));
    }
}
