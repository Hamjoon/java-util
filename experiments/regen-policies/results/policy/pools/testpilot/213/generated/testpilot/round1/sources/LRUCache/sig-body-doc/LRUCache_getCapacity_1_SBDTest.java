package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_getCapacity_1_SBDTest {

    @Test
    public void testGetCapacity() {
        // Arrange: create a cache with a known capacity
        final int expectedCapacity = 7;
        LRUCache<Integer, String> cache = new LRUCache<>(expectedCapacity);

        // Act & Assert: the capacity reported by the cache must match the value supplied at construction
        assertEquals("Cache capacity should be the value supplied to the constructor",
                     expectedCapacity, cache.getCapacity());

        // Act: add more entries than the capacity to ensure the capacity value does not change
        for (int i = 0; i < expectedCapacity * 2; i++) {
            cache.put(i, "value-" + i);
        }

        // Assert: capacity must remain unchanged after puts
        assertEquals("Cache capacity must remain constant after inserting entries",
                     expectedCapacity, cache.getCapacity());
    }
}
