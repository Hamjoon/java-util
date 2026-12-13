package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link TrackingMap#setWrappedMap(Map)}.
 */
public class TrackingMap_setWrappedMap_21_SBTest {

    @Test
    public void testSetWrappedMap() {
        // 1. Verify that passing a null map throws the expected exception.
        TrackingMap<String, Integer> tm = new TrackingMap<>();
        try {
            tm.setWrappedMap(null);
            fail("Expected IllegalArgumentException when passing null to setWrappedMap");
        } catch (IllegalArgumentException e) {
            // Expected path – the exception message is not asserted because it is
            // produced by Convention.throwIfNull which may vary.
        }

        // 2. Populate the TrackingMap with some initial data.
        tm.put("a", 1);
        tm.put("b", 2);
        assertEquals("Initial size should be 2", 2, tm.size());
        assertTrue("Should contain key 'a'", tm.containsKey("a"));
        assertTrue("Should contain key 'b'", tm.containsKey("b"));

        // 3. Create a new map to wrap.
        Map<String, Integer> newMap = new HashMap<>();
        newMap.put("x", 10);
        newMap.put("y", 20);

        // 4. Call setWrappedMap with the new map.
        tm.setWrappedMap(newMap);

        // 5. Verify that the TrackingMap now reflects exactly the contents of newMap.
        assertEquals("Size after setWrappedMap should match new map size", newMap.size(), tm.size());
        assertTrue("Should contain key 'x' after setWrappedMap", tm.containsKey("x"));
        assertTrue("Should contain key 'y' after setWrappedMap", tm.containsKey("y"));
        assertEquals(Integer.valueOf(10), tm.get("x"));
        assertEquals(Integer.valueOf(20), tm.get("y"));

        // 6. Verify that previous entries have been cleared.
        assertFalse("Old key 'a' should have been cleared", tm.containsKey("a"));
        assertFalse("Old key 'b' should have been cleared", tm.containsKey("b"));
    }
}
