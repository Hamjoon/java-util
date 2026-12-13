package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_getCapacity_1_STest {

    @Test
    public void testGetCapacity() {
        // Arrange: create a strategy with a known capacity
        int expectedCapacity = 57;
        // The current constructor for LockingLRUCacheStrategy only accepts the capacity.
        LockingLRUCacheStrategy<Object, Object> strategy = new LockingLRUCacheStrategy<>(expectedCapacity);

        // Act: retrieve the capacity from the strategy
        int actualCapacity = strategy.getCapacity();

        // Assert: the reported capacity matches the one supplied at construction
        assertEquals("LockingLRUCacheStrategy should return the capacity it was constructed with",
                     expectedCapacity, actualCapacity);
    }
}
