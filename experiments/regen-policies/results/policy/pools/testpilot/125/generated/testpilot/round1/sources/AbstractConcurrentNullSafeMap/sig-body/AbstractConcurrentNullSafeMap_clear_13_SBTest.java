package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code clear()} method of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_clear_13_SBTest {

    @Test
    public void testClear() {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        AbstractConcurrentNullSafeMap<String, String> map = new AbstractConcurrentNullSafeMap<String, String>() {
            @Override
            protected java.util.concurrent.ConcurrentMap<String, String> createInternalMap() {
                return new ConcurrentHashMap<>();
            }
        };

        // Populate the map with a few entries.
        map.put("one", "1");
        map.put("two", "2");
        map.put("three", "3");

        // Verify the map contains the expected number of entries.
        assertEquals("Map should contain 3 entries before clear", 3, map.size());
        assertTrue("Map should not be empty before clear", map.containsKey("one"));
        assertTrue("Map should not be empty before clear", map.containsKey("two"));
        assertTrue("Map should not be empty before clear", map.containsKey("three"));

        // Invoke clear().
        map.clear();

        // After clear, the map must be empty.
        assertEquals("Map should contain 0 entries after clear", 0, map.size());
        assertTrue("Map should be empty after clear", map.isEmpty());

        // Ensure the map still functions after being cleared.
        map.put("four", "4");
        assertEquals("Map should accept new entries after clear", "4", map.get("four"));
        assertEquals("Map should contain exactly 1 entry after adding post‑clear", 1, map.size());
    }
}
