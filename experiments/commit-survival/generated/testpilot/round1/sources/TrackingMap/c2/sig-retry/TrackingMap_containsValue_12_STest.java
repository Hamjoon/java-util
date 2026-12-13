package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_containsValue_12_STest {

    @Test
    public void testContainsValue() {
        // Create a TrackingMap and populate it with several entries,
        // including a null value to verify null handling.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("one", 1);
        map.put("two", 2);
        map.put("nullValue", null);

        // Positive cases – values that are present in the map.
        assertTrue("Map should contain value 1", map.containsValue(1));
        assertTrue("Map should contain value 2", map.containsValue(2));
        assertTrue("Map should contain a null value", map.containsValue(null));

        // Negative case – a value that has never been added.
        assertFalse("Map should not contain value 3", map.containsValue(3));

        // Remove an entry and verify that its value is no longer reported.
        map.remove("one");
        assertFalse("After removal, map should not contain value 1", map.containsValue(1));

        // Ensure that other values remain unaffected.
        assertTrue("Map should still contain value 2", map.containsValue(2));
        assertTrue("Map should still contain a null value", map.containsValue(null));
    }
}
