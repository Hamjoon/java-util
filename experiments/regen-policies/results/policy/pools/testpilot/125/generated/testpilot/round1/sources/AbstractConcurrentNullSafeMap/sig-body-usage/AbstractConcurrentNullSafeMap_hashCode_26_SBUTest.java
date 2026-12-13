package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code hashCode()} implementation of {@link AbstractConcurrentNullSafeMap}.
 * The implementation sums the XOR of each entry's key and value hash codes, treating
 * {@code null} as a hash of {@code 0}. This test verifies that behaviour with a mix
 * of null and non‑null keys/values.
 */
public class AbstractConcurrentNullSafeMap_hashCode_26_SBUTest {

    @Test
    public void testHashCode() {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        AbstractConcurrentNullSafeMap<String, Integer> map =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<String, Integer>()) {
                    // No additional behaviour required for the test.
                };

        // Populate the map with a variety of entries, including null keys and values.
        map.put("a", 1);          // both non‑null
        map.put(null, 2);         // null key
        map.put("b", null);       // null value
        map.put(null, null);      // both null (overwrites previous null key entry)

        // Manually compute the expected hash code using the same algorithm as the class.
        int expected = 0;
        // Entry: "a" -> 1
        expected += ("a".hashCode() ^ Integer.valueOf(1).hashCode());
        // Entry: null -> 2
        expected += (0 ^ Integer.valueOf(2).hashCode());
        // Entry: "b" -> null
        expected += ("b".hashCode() ^ 0);
        // Entry: null -> null (the last put overwrote the previous null key entry)
        expected += (0 ^ 0);

        // Verify that the map's hashCode matches the manually calculated value.
        assertEquals("Hash code does not match expected calculation", expected, map.hashCode());
    }
}
