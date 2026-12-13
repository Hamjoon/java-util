package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_toString_14_SUTest {

    @Test
    public void testToString() {
        // Arrange – create a cache strategy with a known max size.
        int maxSize = 7;
        LockingLRUCacheStrategy<String, String> strategy = new LockingLRUCacheStrategy<>(maxSize);

        // Act – obtain the string representation.
        String result = strategy.toString();

        // Assert – basic sanity checks.
        assertNotNull("toString() must not return null", result);
        // The current implementation returns an empty map representation.
        assertEquals("toString() should return the default empty representation", "{}", result);
    }
}
