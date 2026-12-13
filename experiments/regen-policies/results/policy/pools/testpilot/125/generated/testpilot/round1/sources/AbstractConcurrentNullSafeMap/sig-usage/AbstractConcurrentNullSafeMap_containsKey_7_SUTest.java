package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_containsKey_7_SUTest {

    @Test
    public void testContainsKey() {
        // Use the concrete implementation of the abstract class.
        AbstractConcurrentNullSafeMap<String, Integer> map = new ConcurrentNullSafeMap<>();

        // Initially the map is empty – containsKey must return false for any key.
        assertFalse("Empty map should not contain any key", map.containsKey("anyKey"));
        assertFalse("Empty map should not contain null key", map.containsKey(null));

        // Populate the map with a couple of entries.
        map.put("one", 1);
        map.put("two", 2);

        // Positive cases – the keys we added must be reported as present.
        assertTrue("Map should contain key \"one\"", map.containsKey("one"));
        assertTrue("Map should contain key \"two\"", map.containsKey("two"));

        // Negative case – a key that was never added must not be reported as present.
        assertFalse("Map should not contain key \"three\"", map.containsKey("three"));

        // Null‑key handling – AbstractConcurrentNullSafeMap is null‑safe, so a null key is never considered present.
        assertFalse("Null key must never be reported as present", map.containsKey(null));
    }
}
