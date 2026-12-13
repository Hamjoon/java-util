package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code hashCode()} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_hashCode_26_SDTest {

    /**
     * Verifies that the hash code of the map is the sum of the hash codes of its entries
     * and that two maps containing the same key‑value pairs (regardless of insertion order)
     * produce identical hash codes.
     */
    @Test
    public void testHashCode() {
        // Create two concrete instances of the abstract class via anonymous subclassing,
        // supplying a backing ConcurrentMap to the required constructor.
        AbstractConcurrentNullSafeMap<String, Integer> map1 =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<String, Integer>()) {};
        AbstractConcurrentNullSafeMap<String, Integer> map2 =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<String, Integer>()) {};

        // Populate both maps with the same entries but in different order.
        map1.put("alpha", 10);
        map1.put("beta", 20);
        map1.put("gamma", 30);

        map2.put("gamma", 30);
        map2.put("alpha", 10);
        map2.put("beta", 20);

        // Compute the expected hash code manually: sum of each entry's hashCode().
        int expected = 0;
        Set<Map.Entry<String, Integer>> entries = map1.entrySet();
        for (Map.Entry<String, Integer> e : entries) {
            expected += e.hashCode();
        }

        // Verify that the map's hashCode matches the manual calculation.
        assertEquals("hashCode should equal the sum of its entries' hash codes", expected, map1.hashCode());

        // Verify that two maps with identical content have identical hash codes.
        assertEquals("Two maps with the same entries must have the same hashCode", map1.hashCode(), map2.hashCode());

        // Changing the content must change the hash code.
        map2.put("delta", 40);
        assertNotEquals("Adding a new entry must change the hashCode", map1.hashCode(), map2.hashCode());
    }
}
