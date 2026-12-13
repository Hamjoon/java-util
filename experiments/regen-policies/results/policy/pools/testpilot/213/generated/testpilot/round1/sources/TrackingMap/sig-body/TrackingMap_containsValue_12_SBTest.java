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
        // Arrange: create a TrackingMap and populate it with known key/value pairs,
        // including a null value to verify null handling.
        TrackingMap<String, String> map = new TrackingMap<>(new HashMap<>());
        map.put("alpha", "A");
        map.put("beta", "B");
        map.put("gamma", null);

        // Act & Assert: verify that containsValue correctly reports presence and absence.
        assertTrue("Map should contain value \"A\"", map.containsValue("A"));
        assertTrue("Map should contain value \"B\"", map.containsValue("B"));
        assertTrue("Map should contain a null value", map.containsValue(null));

        assertFalse("Map should not contain value \"C\"", map.containsValue("C"));
        assertFalse("Map should not contain value \"\"", map.containsValue(""));
    }
}
