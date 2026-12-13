package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentNullSafeHashMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code equals(Object)} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_equals_25_SBDTest {

    @Test
    public void testEquals() {
        // Create a concrete instance of the abstract map.
        AbstractConcurrentNullSafeMap<String, Integer> map = new ConcurrentNullSafeHashMap<>();
        map.put("x", 10);
        map.put("y", 20);

        // 1. Reflexivity – a map must be equal to itself.
        assertTrue("Map should be equal to itself", map.equals(map));

        // 2. Equality with another map that has the same key‑value pairs.
        Map<String, Integer> same = new HashMap<>();
        same.put("x", 10);
        same.put("y", 20);
        assertTrue("Map should be equal to another map with identical entries", map.equals(same));

        // 3. Inequality when the other map contains an extra entry.
        same.put("z", 30);
        assertFalse("Map should not be equal to a map with a different size", map.equals(same));

        // 4. Inequality with an object that is not a Map.
        assertFalse("Map should not be equal to a non‑map object", map.equals("some string"));

        // 5. Proper handling of null values.
        map.put("z", null);
        same.remove("z");
        same.put("z", null);
        assertTrue("Map should correctly handle null values during equality check", map.equals(same));
    }
}
