package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_hashCode_14_SBDTest {

    @Test
    public void testHashCode() {
        // Create a TTLCache with a generous capacity and TTL so that entries stay alive during the test
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>(5, 60_000L);

        // Populate the cache – insertion order is the order used by hashCode()
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // Manually compute the expected hash code using the same algorithm as TTLCache.hashCode()
        int expected = 1;
        expected = 31 * expected + "one".hashCode();
        expected = 31 * expected + Integer.valueOf(1).hashCode();
        expected = 31 * expected + "two".hashCode();
        expected = 31 * expected + Integer.valueOf(2).hashCode();
        expected = 31 * expected + "three".hashCode();
        expected = 31 * expected + Integer.valueOf(3).hashCode();

        // Verify that the cache's hashCode matches the manually computed value
        assertEquals("Hash code should reflect inserted entries in order", expected, cache.hashCode());

        // Change the cache state and ensure the hash code changes accordingly
        cache.remove("two");

        // Re‑compute the expected hash after removal of the "two" entry
        int expectedAfterRemoval = 1;
        expectedAfterRemoval = 31 * expectedAfterRemoval + "one".hashCode();
        expectedAfterRemoval = 31 * expectedAfterRemoval + Integer.valueOf(1).hashCode();
        expectedAfterRemoval = 31 * expectedAfterRemoval + "three".hashCode();
        expectedAfterRemoval = 31 * expectedAfterRemoval + Integer.valueOf(3).hashCode();

        int actualAfterRemoval = cache.hashCode();

        assertNotEquals("Hash code should change after an entry is removed", expected, actualAfterRemoval);
        assertEquals("Hash code after removal should match the recomputed value", expectedAfterRemoval, actualAfterRemoval);
    }
}
