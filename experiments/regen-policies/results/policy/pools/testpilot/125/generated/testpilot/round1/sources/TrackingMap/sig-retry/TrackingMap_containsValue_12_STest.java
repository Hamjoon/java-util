package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_containsValue_12_STest {

    @Test
    public void testContainsValue() {
        // Create an empty TrackingMap and verify that it reports no values.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        assertFalse("Empty map should not contain any value", map.containsValue(1));

        // Populate the map with several entries, including a null value.
        map.put("one", 1);
        map.put("two", 2);
        map.put("nullValue", null);

        // Verify that existing values are reported correctly.
        assertTrue("Map should contain value 1", map.containsValue(1));
        assertTrue("Map should contain value 2", map.containsValue(2));
        assertTrue("Map should contain a null value", map.containsValue(null));

        // Verify that a non‑present value is reported as absent.
        assertFalse("Map should not contain value 3", map.containsValue(3));

        // Verify that containsValue uses equals, not identity.
        Integer anotherTwo = new Integer(2); // distinct instance, same logical value
        assertTrue("Map should contain an equal Integer value (different instance)", map.containsValue(anotherTwo));

        // Remove an entry and ensure the value is no longer reported.
        map.remove("two");
        assertFalse("After removal, map should no longer contain value 2", map.containsValue(2));

        // Clear the map and verify that even null is no longer reported.
        map.clear();
        assertFalse("After clear, map should not contain null", map.containsValue(null));
    }
}
