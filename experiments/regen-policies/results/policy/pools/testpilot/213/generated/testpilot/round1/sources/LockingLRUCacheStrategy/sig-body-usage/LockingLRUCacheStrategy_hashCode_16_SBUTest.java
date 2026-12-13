package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_hashCode_16_SBUTest {

    @Test
    public void testHashCode() {
        // Create a cache (default constructor – most implementations provide one)
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>();

        // Populate the cache with a mixture of non‑null and null values
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", null);

        // Manually compute the expected hash code using the algorithm described in the Javadoc
        int expected = 1;
        expected = 31 * expected + "a".hashCode();
        expected = 31 * expected + Integer.valueOf(1).hashCode();
        expected = 31 * expected + "b".hashCode();
        expected = 31 * expected + Integer.valueOf(2).hashCode();
        expected = 31 * expected + "c".hashCode();
        expected = 31 * expected + 0; // null value contributes 0

        // Verify that the cache's hashCode matches the manually computed value
        assertEquals("Hash code should reflect the current contents of the cache", expected, cache.hashCode());

        // Remove an entry and recompute the expected hash code
        cache.remove("b");
        int expectedAfterRemoval = 1;
        expectedAfterRemoval = 31 * expectedAfterRemoval + "a".hashCode();
        expectedAfterRemoval = 31 * expectedAfterRemoval + Integer.valueOf(1).hashCode();
        expectedAfterRemoval = 31 * expectedAfterRemoval + "c".hashCode();
        expectedAfterRemoval = 31 * expectedAfterRemoval + 0; // null value

        // Verify that the hash code changes accordingly after mutation
        assertEquals("Hash code should change after an entry is removed", expectedAfterRemoval, cache.hashCode());
    }
}
