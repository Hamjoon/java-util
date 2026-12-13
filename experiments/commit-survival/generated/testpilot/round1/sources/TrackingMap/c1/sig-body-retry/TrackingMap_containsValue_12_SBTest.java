package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_containsValue_12_SBTest {

    @Test
    public void testContainsValue() {
        // TrackingMap does not provide a no‑arg constructor, so initialise it with an empty HashMap.
        TrackingMap<String, Object> map = new TrackingMap<>(new java.util.HashMap<>());

        // Populate the map with a few entries.
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Positive case: value that is present.
        assertTrue("Map should contain value 2", map.containsValue(2));

        // Negative case: value that is not present.
        assertFalse("Map should not contain value 99", map.containsValue(99));

        // Null handling: add a null value and verify detection.
        map.put("nullKey", null);
        assertTrue("Map should contain a null value", map.containsValue(null));

        // Equality handling: use an object with a custom equals implementation.
        Object custom = new Object() {
            @Override
            public boolean equals(Object o) {
                // Consider equal to the string "customValue".
                return o instanceof String && "customValue".equals(o);
            }

            @Override
            public int hashCode() {
                return "customValue".hashCode();
            }
        };
        map.put("customKey", custom);

        // The map should report that it contains the logical value "customValue".
        assertTrue(
                "Map should contain value equal to \"customValue\" via custom equals",
                map.containsValue("customValue")
        );
    }
}
