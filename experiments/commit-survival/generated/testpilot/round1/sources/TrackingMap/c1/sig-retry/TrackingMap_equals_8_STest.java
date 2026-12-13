package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class TrackingMap_equals_8_STest {

    @Test
    public void testEquals() {
        // Create two TrackingMap instances with identical contents
        TrackingMap<String, Integer> map1 = new TrackingMap<String, Integer>(new HashMap<String, Integer>());
        map1.put("a", 1);
        map1.put("b", 2);

        TrackingMap<String, Integer> map2 = new TrackingMap<String, Integer>(new HashMap<String, Integer>());
        map2.put("a", 1);
        map2.put("b", 2);

        // Verify that they are equal to each other
        assertTrue(map1.equals(map2));
        assertTrue(map2.equals(map1));

        // Verify that a regular HashMap with the same entries is considered equal
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("a", 1);
        hashMap.put("b", 2);
        assertTrue(map1.equals(hashMap));
        // HashMap's own equals should also see the TrackingMap as equal
        assertTrue(hashMap.equals(map1));

        // Create a different TrackingMap and verify inequality
        TrackingMap<String, Integer> map3 = new TrackingMap<String, Integer>(new HashMap<String, Integer>());
        map3.put("a", 1);
        map3.put("c", 3);
        assertFalse(map1.equals(map3));

        // Verify that equals returns false for null
        assertFalse(map1.equals(null));

        // Verify that equals returns false for an object of a different type
        assertFalse(map1.equals("not a map"));
    }
}
