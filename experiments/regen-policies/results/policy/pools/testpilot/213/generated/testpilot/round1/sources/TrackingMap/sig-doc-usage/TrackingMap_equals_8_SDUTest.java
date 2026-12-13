package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@link TrackingMap#equals(Object)} implementation.
 */
public class TrackingMap_equals_8_SDUTest {

    @Test
    public void testEquals() {
        // Create two TrackingMap instances with identical contents
        TrackingMap<String, Integer> map1 = new TrackingMap<>();
        map1.put("alpha", 1);
        map1.put("beta", 2);
        map1.put("gamma", 3);

        TrackingMap<String, Integer> map2 = new TrackingMap<>();
        map2.put("alpha", 1);
        map2.put("beta", 2);
        map2.put("gamma", 3);

        // Reflexive
        assertTrue("A map must be equal to itself", map1.equals(map1));

        // Symmetric with another TrackingMap having the same entries
        assertTrue("Two TrackingMap instances with the same entries should be equal", map1.equals(map2));
        assertTrue("Equality must be symmetric", map2.equals(map1));

        // Equality with a standard HashMap having the same entries (Map contract)
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("alpha", 1);
        hashMap.put("beta", 2);
        hashMap.put("gamma", 3);
        assertTrue("TrackingMap should be equal to any Map with the same entries", map1.equals(hashMap));
        assertTrue("HashMap should be equal to TrackingMap with the same entries", hashMap.equals(map1));

        // Change map2 and verify inequality
        map2.put("delta", 4);
        assertFalse("Maps with different sizes should not be equal", map1.equals(map2));
        assertFalse("Inequality must be symmetric", map2.equals(map1));

        // Null comparison
        assertFalse("A map must not be equal to null", map1.equals(null));

        // Different type comparison
        assertFalse("A map must not be equal to an object of a different type", map1.equals("not a map"));
    }
}
