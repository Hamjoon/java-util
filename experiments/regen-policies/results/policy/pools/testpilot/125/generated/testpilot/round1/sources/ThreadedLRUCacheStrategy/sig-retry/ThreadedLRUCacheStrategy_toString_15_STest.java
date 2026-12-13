package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ThreadedLRUCacheStrategy#toString()}.
 */
public class ThreadedLRUCacheStrategy_toString_15_STest {

    @Test
    public void testToString() {
        // Create a strategy with a modest capacity and a reasonable concurrency level.
        // The constructor of ThreadedLRUCacheStrategy requires two int arguments:
        //   1) the maximum number of entries the cache can hold
        //   2) the concurrency level (number of internal segments/threads)
        ThreadedLRUCacheStrategy strategy = new ThreadedLRUCacheStrategy(5, 5);

        // The toString() method should never return null.
        String result = strategy.toString();
        assertNotNull("toString() returned null", result);

        // It should contain the simple class name so that the output is identifiable.
        assertThat("toString() does not contain the class name",
                result, Matchers.containsString("ThreadedLRUCacheStrategy"));
    }
}
