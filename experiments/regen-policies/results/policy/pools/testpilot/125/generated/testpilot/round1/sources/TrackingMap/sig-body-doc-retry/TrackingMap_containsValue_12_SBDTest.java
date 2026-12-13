package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.*;

public class TrackingMap_containsValue_12_SBDTest {

    @Test
    public void testContainsValue() {
        // TrackingMap requires a backing map in its constructor.
        TrackingMap<Object, Object> map = new TrackingMap<>(new HashMap<>());

        // Populate it with several entries, including a null value.
        map.put("one", 1);
        map.put("two", 2);
        map.put("nullValue", null);

        // Verify that containsValue returns true for values that are present.
        assertTrue("Map should contain value 1", map.containsValue(1));
        assertTrue("Map should contain value 2", map.containsValue(2));
        assertTrue("Map should contain a null value", map.containsValue(null));

        // Verify that containsValue returns false for a value that is not present.
        assertFalse("Map should not contain value 3", map.containsValue(3));

        // Remove an entry and ensure the value is no longer reported as present.
        map.remove("one");
        assertFalse("Map should no longer contain value 1 after removal", map.containsValue(1));

        // Test with a non‑String key and a distinct object value to ensure equals semantics are used.
        Object complexKey = new Object();
        String complexValue = new String("complex");
        map.put(complexKey, complexValue);
        assertTrue("Map should contain the complex value", map.containsValue(complexValue));

        // Changing the original reference should not affect the map's stored value.
        complexValue = "different";
        assertFalse("Map should not contain the new string after reference change", map.containsValue(complexValue));
    }
}
