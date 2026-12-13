package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentHashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_isEmpty_6_STest {

    @Test
    public void testIsEmpty() {
        // Create a minimal concrete instance of the abstract class,
        // supplying a backing ConcurrentMap to the required constructor.
        AbstractConcurrentNullSafeMap<String, String> map =
                new AbstractConcurrentNullSafeMap<String, String>(new ConcurrentHashMap<>()) {};

        // Initially the map should be empty
        assertTrue("Map should be empty right after construction", map.isEmpty());

        // Add an entry and verify that the map is no longer empty
        map.put("key", "value");
        assertFalse("Map should not be empty after adding an entry", map.isEmpty());

        // Remove the entry and verify that the map becomes empty again
        map.remove("key");
        assertTrue("Map should be empty after removing the only entry", map.isEmpty());

        // Add a null‑safe entry (the map should treat nulls safely) and verify non‑emptiness
        map.put("anotherKey", null);
        assertFalse("Map should not be empty after adding a null value", map.isEmpty());

        // Clear the map and verify emptiness
        map.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());
    }
}
