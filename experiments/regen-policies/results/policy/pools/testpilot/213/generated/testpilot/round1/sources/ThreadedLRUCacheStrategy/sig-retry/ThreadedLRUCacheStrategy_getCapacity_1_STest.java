package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_getCapacity_1_STest {

    @Test
    public void testGetCapacity() {
        // Arrange: create a strategy with a known capacity.
        // The ThreadedLRUCacheStrategy constructor expects two arguments:
        // the desired capacity and a concurrency level (the exact second
        // argument is not important for this test, so we use a simple value).
        int expectedCapacity = 57;
        int concurrencyLevel = 1;               // any valid int works here
        @SuppressWarnings("rawtypes")           // raw type to avoid generic inference issues
        ThreadedLRUCacheStrategy strategy = new ThreadedLRUCacheStrategy(expectedCapacity, concurrencyLevel);

        // Act: retrieve the capacity via the method under test.
        int actualCapacity = strategy.getCapacity();

        // Assert: the reported capacity matches the one supplied at construction.
        assertEquals("The capacity returned by getCapacity() should match the constructor argument",
                     expectedCapacity, actualCapacity);
    }
}
