package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code hashCode()} implementation of {@link AbstractConcurrentNullSafeMap}.
 * The contract of {@code AbstractConcurrentNullSafeMap#hashCode()} is that it returns
 * the sum of the hash codes of its entries (as defined by {@link Map.Entry#hashCode()}).
 */
public class AbstractConcurrentNullSafeMap_hashCode_26_SDUTest {

    /**
     * A minimal concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * used solely for testing purposes.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        /**
         * Constructs a TestMap using an empty {@link ConcurrentHashMap} as the backing map.
         */
        public TestMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    @Test
    public void testHashCode() {
        // Create two maps with identical content and verify that their hash codes are equal
        // and that the hash code equals the sum of the entry hash codes.
        TestMap<String, Integer> map1 = new TestMap<>();
        map1.put("alpha", 10);
        map1.put("beta", 20);
        map1.put(null, 30);          // null key is allowed by the null‑safe map
        map1.put("gamma", null);     // null value is allowed as well

        // Compute the expected hash code manually: sum of each entry's hashCode()
        int expectedSum = 0;
        for (Map.Entry<String, Integer> e : map1.entrySet()) {
            expectedSum += e.hashCode();
        }

        // Verify that the map's hashCode matches the expected sum
        assertEquals("hashCode should be the sum of entry hash codes", expectedSum, map1.hashCode());

        // Create a second map with the same entries (order may differ) and verify equality of hash codes
        TestMap<String, Integer> map2 = new TestMap<>();
        map2.put("beta", 20);
        map2.put(null, 30);
        map2.put("gamma", null);
        map2.put("alpha", 10);

        assertEquals("Two maps with identical entries must have identical hashCode",
                map1.hashCode(), map2.hashCode());

        // Mutate map2 and ensure the hash code changes accordingly
        map2.put("delta", 40);
        assertNotEquals("Hash code must change after the map is mutated",
                map1.hashCode(), map2.hashCode());
    }
}
