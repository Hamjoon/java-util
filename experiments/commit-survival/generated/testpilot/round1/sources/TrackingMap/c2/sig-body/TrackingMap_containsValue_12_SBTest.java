package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;

/**
 * Tests for {@link TrackingMap#containsValue(Object)}.
 */
public class TrackingMap_containsValue_12_SBTest {

    @Test
    public void testContainsValue() {
        // Create a TrackingMap with a simple HashMap backing store.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // Populate the map with known entries.
        map.put("one", 1);
        map.put("two", 2);

        // Positive case – value is present.
        assertTrue("Map should contain value 1", map.containsValue(1));

        // Negative case – value is not present.
        assertFalse("Map should not contain value 3", map.containsValue(3));

        // Null handling – add a null value and verify detection.
        map.put("nullKey", null);
        assertTrue("Map should contain a null value", map.containsValue(null));

        // Remove the null entry and verify it is no longer reported.
        map.remove("nullKey");
        assertFalse("Map should no longer contain a null value", map.containsValue(null));
    }
}
