package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link TrackingMap#isEmpty()}.
 */
public class TrackingMap_isEmpty_7_STest {

    @Test
    public void testIsEmpty() {
        // Create a fresh TrackingMap – it should be empty.
        TrackingMap<String, Integer> map = new TrackingMap<>();
        assertTrue("Newly created map must be empty", map.isEmpty());

        // Add an entry – map should no longer be empty.
        map.put("one", 1);
        assertFalse("Map with one entry must not be empty", map.isEmpty());

        // Remove the entry – map should be empty again.
        map.remove("one");
        assertTrue("Map after removing its only entry must be empty", map.isEmpty());

        // Add multiple entries, then clear – map must be empty.
        map.put("a", 10);
        map.put("b", 20);
        map.put("c", 30);
        assertFalse("Map with several entries must not be empty", map.isEmpty());

        map.clear();
        assertTrue("Map after clear() must be empty", map.isEmpty());

        // Verify that isEmpty works correctly when a null value is stored.
        map.put("nullValue", null);
        assertFalse("Map containing a key with null value must not be empty", map.isEmpty());
        map.remove("nullValue");
        assertTrue("Map should be empty after removing the null-valued key", map.isEmpty());
    }
}
