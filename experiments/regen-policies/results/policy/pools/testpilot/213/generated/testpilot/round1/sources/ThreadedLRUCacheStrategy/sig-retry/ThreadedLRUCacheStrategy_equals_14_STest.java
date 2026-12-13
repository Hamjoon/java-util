package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_equals_14_STest {

    @Test
    public void testEquals() {
        // The ThreadedLRUCacheStrategy constructor requires two int arguments:
        //   maxSize – the maximum number of entries the cache may hold
        //   concurrencyLevel – the number of segments used for locking
        // Use the same arguments for both instances so that they are logically equal.
        ThreadedLRUCacheStrategy<Object, Object> strategy1 = new ThreadedLRUCacheStrategy<>(10, 2);
        ThreadedLRUCacheStrategy<Object, Object> strategy2 = new ThreadedLRUCacheStrategy<>(10, 2);

        // Reflexive: an object must be equal to itself.
        assertTrue("Object should be equal to itself", strategy1.equals(strategy1));

        // Symmetric & consistent for two instances constructed with identical parameters.
        assertTrue("Two instances with identical constructor arguments should be equal", strategy1.equals(strategy2));
        assertTrue("Equality should be symmetric", strategy2.equals(strategy1));

        // Comparison with null must return false.
        assertFalse("Object should not be equal to null", strategy1.equals(null));

        // Comparison with an object of a different type must return false.
        assertFalse("Object should not be equal to an instance of a different class",
                strategy1.equals("some string"));
    }
}
