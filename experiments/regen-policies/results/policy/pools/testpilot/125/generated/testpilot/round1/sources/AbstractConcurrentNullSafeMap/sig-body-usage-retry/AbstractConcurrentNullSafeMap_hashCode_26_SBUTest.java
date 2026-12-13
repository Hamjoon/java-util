package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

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
        // The constructor of AbstractConcurrentNullSafeMap expects a raw ConcurrentMap,
        // so we cast the generic ConcurrentHashMap accordingly.
        AbstractConcurrentNullSafeMap<String, Integer> map =
                new AbstractConcurrentNullSafeMap<String, Integer>((ConcurrentMap) new ConcurrentHashMap<String, Integer>()) {
                    // No additional behaviour required for the test.
                };

        // Populate the map with a variety of entries, including null keys and values.
        map.put("a", 1);          // both non‑null
        map.put(null, 2);         // null key (will be overwritten)
        map.put("b", null);       // null value
        map.put(null, null);      // both null (overwrites previous null key entry)

        // Manually compute the expected hash code using the same algorithm as the class.
        // After the last put, the map contains three entries:
        //   "a" -> 1
        //   "b" -> null
        //   null -> null
        int expected = 0;
        expected += ("a".hashCode() ^ Integer.valueOf(1).hashCode()); // "a" -> 1
        expected += ("b".hashCode() ^ 0);                           // "b" -> null
        expected += (0 ^ 0);                                         // null -> null

        // Verify that the map's hashCode matches the manually calculated value.
        assertEquals("Hash code does not match expected calculation", expected, map.hashCode());
    }
}
