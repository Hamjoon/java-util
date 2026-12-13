package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.HashMap;

/**
 * Tests for {@link TrackingMap#isEmpty()}.
 */
public class TrackingMap_isEmpty_7_SBTest {

    @Test
    public void testIsEmpty() {
        // Create a TrackingMap backed by a simple HashMap
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // Initially the map should be empty
        assertTrue("Map should be empty immediately after construction", map.isEmpty());

        // Add an entry and verify the map is no longer empty
        map.put("one", 1);
        assertFalse("Map should not be empty after adding an entry", map.isEmpty());

        // Remove the entry and verify the map becomes empty again
        map.remove("one");
        assertTrue("Map should be empty after removing the only entry", map.isEmpty());

        // Add multiple entries, clear the map and verify emptiness
        map.put("a", 10);
        map.put("b", 20);
        map.put("c", 30);
        assertFalse("Map should not be empty after adding multiple entries", map.isEmpty());

        map.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());

        // Verify that isEmpty reflects the underlying internal map state
        // (internalMap is private, but we can infer its state via size)
        assertEquals("Size should be zero when map reports empty", 0, map.size());
    }
}
