package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code hashCode()} implementation of {@link AbstractConcurrentNullSafeMap}.
 * The contract states that the hash code of the map is the sum of the hash codes of its entries.
 */
public class AbstractConcurrentNullSafeMap_hashCode_26_SDUTest {

    @Test
    public void testHashCode() {
        // Create a concrete instance of the abstract class via an anonymous subclass,
        // supplying a backing ConcurrentMap as required by the constructor.
        AbstractConcurrentNullSafeMap<String, Integer> map =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<>()) {};

        // Populate the map with a few entries.
        map.put("alpha", 10);
        map.put("beta", 20);
        map.put("gamma", 30);

        // Compute the expected hash code: sum of each entry's hashCode().
        int expected = 0;
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            expected += e.hashCode();
        }

        // Verify that the map's hashCode matches the expected sum.
        assertEquals("Map hashCode should be the sum of its entries' hashCodes", expected, map.hashCode());

        // Create a second map with the same content and verify hash codes are equal.
        AbstractConcurrentNullSafeMap<String, Integer> map2 =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<>()) {};
        map2.put("alpha", 10);
        map2.put("beta", 20);
        map2.put("gamma", 30);
        assertEquals("Two maps with identical entries must have identical hashCodes", map.hashCode(), map2.hashCode());

        // Mutate the second map and ensure its hashCode changes.
        map2.put("delta", 40);
        assertNotEquals("HashCode must change after the map is modified", map.hashCode(), map2.hashCode());
    }
}
