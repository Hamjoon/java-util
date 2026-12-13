package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_equals_13_SUTest {

    @Test
    public void testEquals() {
        // Two instances with the same configuration should be equal
        LockingLRUCacheStrategy cacheA = new LockingLRUCacheStrategy(10);
        LockingLRUCacheStrategy cacheB = new LockingLRUCacheStrategy(10);
        assertTrue("Instances with identical maxSize must be equal", cacheA.equals(cacheB));
        assertTrue("Equality must be symmetric", cacheB.equals(cacheA));

        // Reflexivity
        assertTrue("Instance must be equal to itself", cacheA.equals(cacheA));

        // Different configuration – should not be equal
        LockingLRUCacheStrategy cacheC = new LockingLRUCacheStrategy(20);
        assertFalse("Instances with different maxSize must not be equal", cacheA.equals(cacheC));

        // Comparison with null – must return false
        assertFalse("Instance must not be equal to null", cacheA.equals(null));

        // Comparison with an unrelated type – must return false
        assertFalse("Instance must not be equal to an object of another class", cacheA.equals("some string"));
    }
}
