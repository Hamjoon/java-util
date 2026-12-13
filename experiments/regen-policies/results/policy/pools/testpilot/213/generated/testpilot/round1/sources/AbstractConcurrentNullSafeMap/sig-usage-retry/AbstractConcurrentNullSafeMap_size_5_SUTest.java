package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Fixed test for {@link AbstractConcurrentNullSafeMap}.
 * The original test failed because {@code AbstractConcurrentNullSafeMap}
 * does not have a no‑arg constructor – it requires a {@code ConcurrentMap}
 * to delegate to.  The test now supplies a {@code ConcurrentHashMap}
 * instance to the superclass constructor.
 */
public class AbstractConcurrentNullSafeMap_size_5_SUTest {

    @Test
    public void testSize() {
        // Create a concrete instance of the abstract class using an anonymous subclass,
        // providing a backing ConcurrentHashMap to the required constructor.
        AbstractConcurrentNullSafeMap<String, Integer> map =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<>()) {};

        // Initially the map must be empty
        assertEquals("Map should be empty initially", 0, map.size());

        // Add a couple of entries and verify size increments
        map.put("one", 1);
        map.put("two", 2);
        assertEquals("Map should contain two entries", 2, map.size());

        // Adding a third entry
        map.put("three", 3);
        assertEquals("Map should contain three entries", 3, map.size());

        // Attempt to add a null key – the map is null‑safe and must reject it.
        // The exact exception type depends on the implementation (NullPointerException or IllegalArgumentException).
        int sizeBeforeNullKey = map.size();
        try {
            map.put(null, 99);
            fail("Expected an exception when inserting a null key");
        } catch (NullPointerException | IllegalArgumentException expected) {
            // expected – map must not accept null keys
        }
        assertEquals("Size must remain unchanged after null‑key attempt", sizeBeforeNullKey, map.size());

        // Attempt to add a null value – also must be rejected.
        int sizeBeforeNullValue = map.size();
        try {
            map.put("four", null);
            fail("Expected an exception when inserting a null value");
        } catch (NullPointerException | IllegalArgumentException expected) {
            // expected – map must not accept null values
        }
        assertEquals("Size must remain unchanged after null‑value attempt", sizeBeforeNullValue, map.size());

        // Remove an existing entry and verify size decrements
        Integer removed = map.remove("two");
        assertNotNull("Removed value should be returned", removed);
        assertEquals("Map should contain two entries after removal", 2, map.size());

        // Clear the map and verify size returns to zero
        map.clear();
        assertEquals("Map should be empty after clear()", 0, map.size());
    }
}
