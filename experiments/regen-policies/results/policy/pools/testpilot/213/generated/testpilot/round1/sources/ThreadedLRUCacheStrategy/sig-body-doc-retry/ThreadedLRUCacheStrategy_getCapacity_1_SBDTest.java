package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_getCapacity_1_SBDTest {

    @Test
    public void testGetCapacity() {
        // Verify that the capacity supplied to the constructor is returned by getCapacity()
        int expectedCapacity = 10;
        // ThreadedLRUCacheStrategy requires two int arguments: capacity and concurrency level.
        ThreadedLRUCacheStrategy<?, ?> strategy = new ThreadedLRUCacheStrategy<>(expectedCapacity, 1);
        assertEquals("getCapacity() should return the capacity passed to the constructor",
                     expectedCapacity, strategy.getCapacity());

        // Also verify that a capacity of zero is handled correctly
        ThreadedLRUCacheStrategy<?, ?> zeroStrategy = new ThreadedLRUCacheStrategy<>(0, 1);
        assertEquals("getCapacity() should correctly return zero when constructed with zero",
                     0, zeroStrategy.getCapacity());
    }
}
