package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_getCapacity_1_SBTest {

    @Test
    public void testGetCapacity() {
        // The LockingLRUCacheStrategy constructor accepts the desired capacity.
        // We create an instance with a known capacity and verify that getCapacity()
        // returns the same value.
        int expectedCapacity = 37;
        LockingLRUCacheStrategy<String, String> strategy = new LockingLRUCacheStrategy<>(expectedCapacity);
        assertEquals("The capacity reported by getCapacity() should match the value supplied to the constructor.",
                     expectedCapacity, strategy.getCapacity());
    }
}
