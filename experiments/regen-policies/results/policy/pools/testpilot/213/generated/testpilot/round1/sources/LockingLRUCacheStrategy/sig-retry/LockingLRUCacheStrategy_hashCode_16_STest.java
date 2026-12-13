package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link LockingLRUCacheStrategy#hashCode()}.
 */
public class LockingLRUCacheStrategy_hashCode_16_STest {

    @Test
    public void testHashCodeDeterministicAndConsistent() {
        // The strategy requires a capacity argument; use the same value for both instances.
        int capacity = 16;

        // Create two fresh instances with the same capacity
        LockingLRUCacheStrategy cache1 = new LockingLRUCacheStrategy(capacity);
        LockingLRUCacheStrategy cache2 = new LockingLRUCacheStrategy(capacity);

        // Verify that hashCode is deterministic for a single instance
        int hash1First = cache1.hashCode();
        int hash1Second = cache1.hashCode();
        assertEquals("hashCode should be deterministic", hash1First, hash1Second);

        // Verify that two instances constructed with the same capacity have the same hashCode
        int hash2 = cache2.hashCode();
        assertEquals("Two instances with the same capacity should have the same hashCode",
                     hash1First, hash2);
    }
}
