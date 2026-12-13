package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link LockingLRUCacheStrategy#toString()} method.
 */
public class LockingLRUCacheStrategy_toString_14_STest {

    @Test
    public void testToString() {
        // Create a fresh instance of the cache strategy.
        // The public no‑arg constructor is used (the class provides one for default configuration).
        LockingLRUCacheStrategy cache = new LockingLRUCacheStrategy();

        // Invoke the method under test.
        String result = cache.toString();

        // Verify that the result is not null.
        assertNotNull("LockingLRUCacheStrategy.toString() returned null", result);

        // Verify that the result is not an empty string (ignoring surrounding whitespace).
        assertThat("LockingLRUCacheStrategy.toString() returned an empty string",
                result.trim().length(), Matchers.greaterThan(0));

        // Verify that the string representation contains the simple class name,
        // which is a reasonable expectation for a toString implementation.
        assertThat("LockingLRUCacheStrategy.toString() should contain the class name",
                result, Matchers.containsString("LockingLRUCacheStrategy"));
    }
}
