package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_getCapacity_1_SDTest {

    @Test
    public void testGetCapacity() {
        // Arrange: create a cache with a known capacity
        int expectedCapacity = 7;
        LRUCache<Integer, String> cache = new LRUCache<>(expectedCapacity);

        // Act: retrieve the capacity from the cache
        int actualCapacity = cache.getCapacity();

        // Assert: the reported capacity matches the one supplied at construction
        assertEquals("LRUCache.getCapacity() should return the capacity set in the constructor",
                     expectedCapacity, actualCapacity);
    }
}
