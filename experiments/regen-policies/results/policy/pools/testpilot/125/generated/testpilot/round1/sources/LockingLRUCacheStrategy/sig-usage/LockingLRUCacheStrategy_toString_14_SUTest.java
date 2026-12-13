package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code toString()} implementation of {@link LockingLRUCacheStrategy}.
 * The test verifies that the returned string is non‑null, contains the simple
 * class name and reflects the configured maximum size of the cache.
 */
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
        // The string should contain the simple class name.
        assertThat("toString() should contain the class name",
                result, Matchers.containsString("LockingLRUCacheStrategy"));
        // The string should contain the configured max size (the exact format is
        // implementation‑dependent, so we only check that the numeric value appears).
        assertThat("toString() should reflect the configured max size",
                result, Matchers.containsString(String.valueOf(maxSize)));
    }
}
