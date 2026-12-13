package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code toString()} implementation of {@link LockingLRUCacheStrategy}.
 */
public class LockingLRUCacheStrategy_toString_14_STest {

    @Test
    public void testToString() {
        // Arrange – create a strategy with a known max size and an empty backing map.
        ConcurrentHashMapNullSafe map = new ConcurrentHashMapNullSafe();
        int maxSize = 3;
        LockingLRUCacheStrategy strategy = new LockingLRUCacheStrategy(maxSize, map);

        // Act – obtain the string representation.
        String result = strategy.toString();

        // Assert – the result must be non‑null, non‑empty and contain useful information.
        assertNotNull("toString() must not return null", result);
        assertThat("toString() must not be empty", result, Matchers.not(Matchers.isEmptyOrNullString()));
        assertThat("toString() should contain the class name", result, Matchers.containsString("LockingLRUCacheStrategy"));

        // If the implementation includes the configured max size, verify that it appears correctly.
        if (result.contains("maxSize")) {
            assertThat("toString() should reflect the configured max size", result, Matchers.containsString(String.valueOf(maxSize)));
        }
    }
}
