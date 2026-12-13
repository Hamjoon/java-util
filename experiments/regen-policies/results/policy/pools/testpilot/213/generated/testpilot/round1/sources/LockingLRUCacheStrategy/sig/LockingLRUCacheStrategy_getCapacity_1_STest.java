package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_getCapacity_1_STest {

    @Test
    public void testGetCapacity() {
        // Arrange: create a map and a strategy with a known capacity
        int expectedCapacity = 57;
        ConcurrentHashMapNullSafe map = new ConcurrentHashMapNullSafe();
        LockingLRUCacheStrategy strategy = new LockingLRUCacheStrategy(expectedCapacity, map);

        // Act: retrieve the capacity from the strategy
        int actualCapacity = strategy.getCapacity();

        // Assert: the reported capacity matches the one supplied at construction
        assertEquals("LockingLRUCacheStrategy should return the capacity it was constructed with",
                     expectedCapacity, actualCapacity);
    }
}
