package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_getCapacity_1_SBDTest {

    @Test
    public void testGetCapacity() {
        // Arrange: create a strategy with a known capacity
        final int expectedCapacity = 42;
        LockingLRUCacheStrategy<Object, Object> strategy = new LockingLRUCacheStrategy<>(expectedCapacity);

        // Act: retrieve the capacity via the method under test
        int actualCapacity = strategy.getCapacity();

        // Assert: the returned capacity must match the one supplied to the constructor
        assertEquals("The capacity reported by getCapacity() should match the constructor argument",
                     expectedCapacity, actualCapacity);
    }
}
