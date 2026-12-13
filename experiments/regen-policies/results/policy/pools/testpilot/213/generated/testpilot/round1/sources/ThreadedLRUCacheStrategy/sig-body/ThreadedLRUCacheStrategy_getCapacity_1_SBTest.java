package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_getCapacity_1_SBTest {

    @Test
    public void testGetCapacity() {
        // Arrange: create a strategy with a known capacity
        final int expectedCapacity = 42;
        ThreadedLRUCacheStrategy strategy = new ThreadedLRUCacheStrategy(expectedCapacity);

        // Act: retrieve the capacity via the public getter
        int actualCapacity = strategy.getCapacity();

        // Assert: the returned capacity must equal the one supplied to the constructor
        assertEquals("ThreadedLRUCacheStrategy.getCapacity() should return the capacity supplied to the constructor",
                     expectedCapacity, actualCapacity);
    }
}
