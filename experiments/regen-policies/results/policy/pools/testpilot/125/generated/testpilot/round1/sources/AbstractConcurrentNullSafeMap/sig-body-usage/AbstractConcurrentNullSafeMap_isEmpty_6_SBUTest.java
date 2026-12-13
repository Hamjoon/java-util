package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_isEmpty_6_SBUTest {

    @Test
    public void testIsEmpty() {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        AbstractConcurrentNullSafeMap<String, Integer> map = new AbstractConcurrentNullSafeMap<String, Integer>() {};

        // Initially the map should be empty.
        assertTrue("Map should be empty right after construction", map.isEmpty());

        // After adding an entry the map must report non‑empty.
        map.put("key", 42);
        assertFalse("Map should not be empty after a put()", map.isEmpty());

        // Clearing the map brings it back to the empty state.
        map.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());
    }
}
