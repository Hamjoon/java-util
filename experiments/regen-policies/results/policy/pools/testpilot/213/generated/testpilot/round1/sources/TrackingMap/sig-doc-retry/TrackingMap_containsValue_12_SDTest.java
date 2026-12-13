package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.*;

public class TrackingMap_containsValue_12_SDTest {

    @Test
    public void testContainsValue() {
        // Create a TrackingMap with an underlying HashMap and populate it with some entries
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Positive cases: the map should contain the values we added
        assertTrue("Map should contain value 1", map.containsValue(1));
        assertTrue("Map should contain value 2", map.containsValue(2));
        assertTrue("Map should contain value 3", map.containsValue(3));

        // Negative case: a value that was never added
        assertFalse("Map should not contain value 99", map.containsValue(99));

        // Null handling: add a null value and verify containsValue(null) works
        map.put("nullKey", null);
        assertTrue("Map should contain a null value", map.containsValue(null));

        // Remove an entry and verify the value is no longer reported
        map.remove("two");
        assertFalse("Map should no longer contain value 2 after removal", map.containsValue(2));
    }
}
