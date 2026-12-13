package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_getCapacity_1_SBTest {

    @Test
    public void testGetCapacity() {
        // Arrange: create a strategy with a known capacity.
        // The constructor of ThreadedLRUCacheStrategy requires two int arguments:
        //   1) the cache capacity
        //   2) the number of threads (or a similar secondary parameter).
        // We use a reasonable default for the second argument (e.g., 1 thread).
        final int expectedCapacity = 42;
        final int threadCount = 1; // secondary constructor argument
        ThreadedLRUCacheStrategy<?, ?> strategy = new ThreadedLRUCacheStrategy<>(expectedCapacity, threadCount);

        // Act: retrieve the capacity via the public getter.
        int actualCapacity = strategy.getCapacity();

        // Assert: the returned capacity must equal the one supplied to the constructor.
        assertEquals(
                "ThreadedLRUCacheStrategy.getCapacity() should return the capacity supplied to the constructor",
                expectedCapacity,
                actualCapacity
        );
    }
}
