package com.cedarsoftware.util;

import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_containsKey_3_STest {

    @Test
    public void testContainsKey() {
        // Create a TrackingMap with an underlying HashMap and populate it
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("one", 1);
        map.put("two", 2);

        // Existing keys – should return true
        assertTrue("Map should contain key \"one\"", map.containsKey("one"));
        // Different String instance but equal value
        assertTrue("Map should contain key equal to \"two\"", map.containsKey(new String("two")));

        // Absent key – should return false
        assertFalse("Map should not contain key \"three\"", map.containsKey("three"));

        // Null key handling
        map.put(null, 0);
        assertTrue("Map should contain null key after insertion", map.containsKey(null));
        map.remove(null);
        assertFalse("Map should not contain null key after removal", map.containsKey(null));

        // containsKey must not modify the map (size stays the same)
        int sizeBefore = map.size();
        map.containsKey("one");
        assertEquals("containsKey must not change map size", sizeBefore, map.size());
    }
}
