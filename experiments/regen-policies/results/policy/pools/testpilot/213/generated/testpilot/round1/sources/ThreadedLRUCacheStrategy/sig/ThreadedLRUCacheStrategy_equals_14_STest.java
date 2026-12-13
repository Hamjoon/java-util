package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_equals_14_STest {

    @Test
    public void testEquals() {
        // Create two instances using the default constructor.
        ThreadedLRUCacheStrategy strategy1 = new ThreadedLRUCacheStrategy();
        ThreadedLRUCacheStrategy strategy2 = new ThreadedLRUCacheStrategy();

        // Reflexive: an object must be equal to itself.
        assertTrue("Object should be equal to itself", strategy1.equals(strategy1));

        // Symmetric & consistent for two default‑constructed instances.
        assertTrue("Two default instances should be equal", strategy1.equals(strategy2));
        assertTrue("Equality should be symmetric", strategy2.equals(strategy1));

        // Comparison with null must return false.
        assertFalse("Object should not be equal to null", strategy1.equals(null));

        // Comparison with an object of a different type must return false.
        assertFalse("Object should not be equal to an instance of a different class",
                strategy1.equals("some string"));
    }
}
