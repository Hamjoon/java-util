package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#containsKey(Object)}.
 */
public class AbstractConcurrentNullSafeMap_containsKey_7_SUTest {

    /**
     * Verifies that {@code containsKey} correctly reports presence,
     * absence and null‑safety of keys.
     */
    @Test
    public void testContainsKey() {
        // Create a concrete instance of the abstract class using the constructor
        // that accepts the backing map.
        AbstractConcurrentNullSafeMap<String, Integer> map =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<>()) {
                    // No additional implementation required for this test.
                };

        // Initially the map is empty – containsKey must be false for any key.
        assertFalse("Empty map should not contain any key", map.containsKey("foo"));
        assertFalse("Empty map should not contain null key", map.containsKey(null));

        // Populate the map.
        map.put("one", 1);
        map.put("two", 2);
        map.put(null, 0); // AbstractConcurrentNullSafeMap is supposed to be null‑safe.

        // Positive cases.
        assertTrue("Map should contain key \"one\"", map.containsKey("one"));
        assertTrue("Map should contain key \"two\"", map.containsKey("two"));
        assertTrue("Map should contain null key (null‑safe behavior)", map.containsKey(null));

        // Negative case.
        assertFalse("Map should not contain unknown key \"three\"", map.containsKey("three"));

        // Remove a key and verify the change.
        map.remove("one");
        assertFalse("After removal, map should not contain key \"one\"", map.containsKey("one"));

        // Use Hamcrest for an additional style check.
        assertThat("containsKey should return true for existing key \"two\"",
                map.containsKey("two"), Matchers.is(true));
    }
}
