package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests the {@code size()} implementation of {@link AbstractConcurrentNullSafeMap}.
 * The test uses an anonymous concrete subclass that delegates to a real
 * {@link ConcurrentHashMap}.  The test verifies that:
 * <ul>
 *   <li>Initially the map is empty.</li>
 *   <li>Adding non‑null entries updates the size correctly.</li>
 *   <li>Attempts to add {@code null} keys or values are ignored (size unchanged).</li>
 *   <li>Removing an entry decreases the size.</li>
 *   <li>Calling {@code clear()} resets the size to zero.</li>
 * </ul>
 */
public class AbstractConcurrentNullSafeMap_size_5_SUTest {

    @Test
    public void testSize() {
        // Create a concrete instance of the abstract class that delegates to a real map.
        AbstractConcurrentNullSafeMap<String, Integer> map = new AbstractConcurrentNullSafeMap<String, Integer>() {
            private final ConcurrentMap<String, Integer> delegate = new ConcurrentHashMap<>();

            @Override
            protected ConcurrentMap<String, Integer> getMap() {
                return delegate;
            }
        };

        // 1. Empty map → size 0
        assertEquals("New map should be empty", 0, map.size());

        // 2. Add two non‑null entries
        map.put("one", 1);
        map.put("two", 2);
        assertEquals("Map should contain two entries", 2, map.size());

        // 3. Adding a null key or null value must not affect the size
        map.put(null, 3);   // should be ignored
        map.put("three", null); // should be ignored
        assertEquals("Null key/value should be ignored", 2, map.size());

        // 4. Remove an existing entry
        map.remove("one");
        assertEquals("After removal size should be 1", 1, map.size());

        // 5. Clear the map
        map.clear();
        assertEquals("After clear size should be 0", 0, map.size());
    }
}
