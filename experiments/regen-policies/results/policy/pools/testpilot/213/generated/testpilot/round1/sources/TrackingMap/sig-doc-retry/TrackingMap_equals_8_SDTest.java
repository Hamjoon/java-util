package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;

public class TrackingMap_equals_8_SDTest {

    @Test
    public void testEquals() {
        // Create two TrackingMap instances with identical contents.
        // TrackingMap does not have a no‑arg constructor, so we initialise it with an empty backing map.
        TrackingMap<String, Integer> map1 = new TrackingMap<>(new HashMap<>());
        map1.put("a", 1);
        map1.put("b", 2);

        TrackingMap<String, Integer> map2 = new TrackingMap<>(new HashMap<>());
        map2.put("a", 1);
        map2.put("b", 2);

        // Reflexive
        assertTrue("Map should be equal to itself", map1.equals(map1));

        // Symmetric and content‑based equality
        assertTrue("Maps with same entries should be equal", map1.equals(map2));
        assertTrue("Symmetric equality failed", map2.equals(map1));

        // Comparison with null must be false
        assertFalse("Map should not be equal to null", map1.equals(null));

        // Comparison with a different type (plain HashMap) must be false
        HashMap<String, Integer> plainMap = new HashMap<>();
        plainMap.put("a", 1);
        plainMap.put("b", 2);
        assertFalse("TrackingMap should not be equal to a plain HashMap", map1.equals(plainMap));

        // Changing the content of one map must break equality
        map2.put("c", 3);
        assertFalse("Maps with different entries should not be equal", map1.equals(map2));
    }
}
