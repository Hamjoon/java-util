package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_getCapacity_1_STest {

    @Test
    public void testGetCapacity() {
        // Arrange: create a strategy with a known capacity
        int expectedCapacity = 57;
        ThreadedLRUCacheStrategy<?, ?> strategy = new ThreadedLRUCacheStrategy<>(expectedCapacity);

        // Act: retrieve the capacity via the method under test
        int actualCapacity = strategy.getCapacity();

        // Assert: the reported capacity matches the one supplied at construction
        assertEquals("The capacity returned by getCapacity() should match the constructor argument",
                     expectedCapacity, actualCapacity);
    }
}
