package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class TrackingMap_equals_8_SUTest {

    @Test
    public void testEquals() {
        // Create two TrackingMap instances with identical content
        TrackingMap<String, Integer> map1 = new TrackingMap<String, Integer>();
        map1.put("a", 1);
        map1.put("b", 2);

        TrackingMap<String, Integer> map2 = new TrackingMap<String, Integer>();
        map2.put("a", 1);
        map2.put("b", 2);

        // Equality should be true for identical TrackingMaps
        assertTrue("TrackingMap should be equal to another TrackingMap with same entries", map1.equals(map2));
        assertTrue("Symmetric equality failed", map2.equals(map1));

        // Equality with a regular HashMap that has the same entries
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("a", 1);
        hashMap.put("b", 2);
        assertTrue("TrackingMap should be equal to a HashMap with same entries", map1.equals(hashMap));
        assertTrue("HashMap should be equal to a TrackingMap with same entries", hashMap.equals(map1));

        // Modify map2 so it no longer matches map1
        map2.put("c", 3);
        assertFalse("TrackingMap should not be equal when entries differ", map1.equals(map2));

        // Equality with null should be false
        assertFalse("TrackingMap should not be equal to null", map1.equals(null));

        // Equality with an object of a different type should be false
        assertFalse("TrackingMap should not be equal to an object of a different class", map1.equals("not a map"));
    }
}
