package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_getCapacity_1_SDTest {

    @Test
    public void testGetCapacity() {
        // Arrange – create a strategy with a known capacity
        final int expectedCapacity = 42;
        LockingLRUCacheStrategy strategy = new LockingLRUCacheStrategy(expectedCapacity);

        // Act – retrieve the capacity from the strategy
        int actualCapacity = strategy.getCapacity();

        // Assert – the reported capacity must equal the one supplied at construction
        assertEquals("LockingLRUCacheStrategy#getCapacity() should return the capacity supplied to the constructor",
                     expectedCapacity, actualCapacity);
    }
}
