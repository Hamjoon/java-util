package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Test that {@link AbstractConcurrentNullSafeMap#hashCode()} correctly
 * incorporates both null and non‑null keys and values.
 */
public class AbstractConcurrentNullSafeMap_hashCode_26_SBUTest {

    @Test
    public void testHashCode() {
        // The abstract class requires a backing ConcurrentMap in its constructor.
        // We supply a plain ConcurrentHashMap instance.
        AbstractConcurrentNullSafeMap<String, String> map =
                new AbstractConcurrentNullSafeMap<String, String>(new ConcurrentHashMap<Object, Object>()) {
                    // No additional behaviour needed for the test.
                };

        // Populate the map with a mixture of normal and null keys/values.
        map.put("a", "b");      // both non‑null
        map.put(null, "c");     // null key, non‑null value
        map.put("d", null);     // non‑null key, null value

        // Manually compute the expected hash code using the algorithm defined in
        // AbstractConcurrentNullSafeMap#hashCode().
        int expected = 0;
        expected += ("a".hashCode() ^ "b".hashCode()); // entry 1
        expected += (0 ^ "c".hashCode());              // entry 2 (null key)
        expected += ("d".hashCode() ^ 0);              // entry 3 (null value)

        // Verify that the map's hashCode matches the expected value.
        assertEquals("Hash code should match the manual calculation", expected, map.hashCode());

        // Verify that repeated calls are consistent.
        assertEquals("Hash code should be stable across multiple invocations", expected, map.hashCode());
    }
}
