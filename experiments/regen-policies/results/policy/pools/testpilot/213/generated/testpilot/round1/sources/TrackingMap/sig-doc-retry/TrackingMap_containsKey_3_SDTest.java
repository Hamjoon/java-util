package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.*;

public class TrackingMap_containsKey_3_SDTest {

    @Test
    public void testContainsKey() {
        // Create a TrackingMap and populate it with a few entries.
        // TrackingMap does not have a no‑arg constructor, so we wrap a regular HashMap.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Positive cases – the keys we added must be reported as present
        assertTrue("Map should contain key \"one\"", map.containsKey("one"));
        assertTrue("Map should contain key \"two\"", map.containsKey("two"));
        assertTrue("Map should contain key \"three\"", map.containsKey("three"));

        // Negative cases – keys that were never added must be reported as absent
        assertFalse("Map should not contain key \"four\"", map.containsKey("four"));
        assertFalse("Map should not contain a null key when none was added", map.containsKey(null));

        // Edge case – after removing a key, containsKey must reflect the change
        map.remove("two");
        assertFalse("Map should not contain key \"two\" after removal", map.containsKey("two"));
    }
}
