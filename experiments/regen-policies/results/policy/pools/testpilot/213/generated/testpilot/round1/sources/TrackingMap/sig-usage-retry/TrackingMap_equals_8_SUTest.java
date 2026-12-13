package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class TrackingMap_equals_8_SUTest {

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

        // Basic equality – same entries, same type
        assertTrue("Maps with identical entries should be equal", map1.equals(map2));
        assertTrue("Equality should be symmetric", map2.equals(map1));

        // Change a value in map2 – now they differ
        map2.put("b", 3);
        assertFalse("Maps with differing values should not be equal", map1.equals(map2));

        // Restore equality
        map2.put("b", 2);
        assertTrue("Restored identical entries should be equal again", map1.equals(map2));

        // Compare with a plain HashMap having the same entries
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("a", 1);
        hashMap.put("b", 2);
        assertTrue("TrackingMap should be equal to a regular Map with same entries", map1.equals(hashMap));
        assertTrue("Regular Map should be equal to TrackingMap with same entries", hashMap.equals(map1));

        // Equality against null and unrelated types
        assertFalse("Map should not be equal to null", map1.equals(null));
        assertFalse("Map should not be equal to an object of different class", map1.equals("not a map"));

        // Verify that internal tracking (adds/removes) does not affect equality once the logical content matches
        map2.put("c", 3);   // add a temporary entry
        map2.remove("c");   // remove it again
        assertTrue("Transient tracking changes should not affect equality", map1.equals(map2));

        // Clear and repopulate map2 to ensure equals works after bulk operations
        map2.clear();
        map2.putAll(map1);
        assertTrue("After clear and putAll, maps should be equal", map1.equals(map2));
    }
}
