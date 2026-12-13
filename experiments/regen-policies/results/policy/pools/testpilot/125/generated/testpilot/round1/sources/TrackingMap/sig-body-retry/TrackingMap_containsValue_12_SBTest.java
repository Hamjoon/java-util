package com.cedarsoftware.util;

import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.*;

public class TrackingMap_containsValue_12_SBTest {

    @Test
    public void testContainsValue() {
        // TrackingMap does not provide a no‑arg constructor; it expects an underlying map.
        // We supply a plain HashMap as the delegate.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // Populate the map, including a null value to verify null handling.
        map.put("one", 1);
        map.put("two", 2);
        map.put("nullValue", null);

        // Positive cases: values that are present should be reported as such.
        assertTrue("Map should contain value 1", map.containsValue(1));
        assertTrue("Map should contain value 2", map.containsValue(2));
        assertTrue("Map should contain a null value", map.containsValue(null));

        // Negative case: a value that was never added should not be reported.
        assertFalse("Map should not contain value 3", map.containsValue(3));

        // Remove an entry and verify that the value is no longer reported.
        map.remove("one");
        assertFalse("Map should no longer contain value 1 after removal", map.containsValue(1));

        // Ensure that other values remain unaffected.
        assertTrue("Map should still contain value 2", map.containsValue(2));
        assertTrue("Map should still contain null value", map.containsValue(null));
    }
}
