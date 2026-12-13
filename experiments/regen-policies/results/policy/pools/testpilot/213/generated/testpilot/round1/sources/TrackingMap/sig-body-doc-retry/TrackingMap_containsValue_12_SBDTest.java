package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.*;

public class TrackingMap_containsValue_12_SBDTest {

    @Test
    public void testContainsValue() {
        // Create a TrackingMap and populate it with several entries.
        // TrackingMap does not have a zero‑argument constructor, so we wrap a regular HashMap.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        map.put("nullValue", null); // include a null value entry

        // Positive cases – values that are present in the map
        assertTrue("Map should contain value 1", map.containsValue(1));
        assertTrue("Map should contain value 2", map.containsValue(2));
        assertTrue("Map should contain value 3", map.containsValue(3));
        assertTrue("Map should contain null value", map.containsValue(null));

        // Negative cases – values that are not present in the map
        assertFalse("Map should not contain value 4", map.containsValue(4));

        // A different Integer instance with the same value is considered equal,
        // so containsValue should return true.
        assertTrue("Map should contain a different Integer object with same content",
                map.containsValue(new Integer(2)));

        // Different type – should be false
        assertFalse("Map should not contain value \"two\" (different type)", map.containsValue("two"));
    }
}
