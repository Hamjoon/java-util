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
        // Create a strategy with a modest capacity.
        ThreadedLRUCacheStrategy strategy = new ThreadedLRUCacheStrategy(5);

        // The toString() method should never return null.
        String result = strategy.toString();
        assertNotNull("toString() returned null", result);

        // It should contain the simple class name so that the output is identifiable.
        assertThat("toString() does not contain the class name",
                result, Matchers.containsString("ThreadedLRUCacheStrategy"));
    }
}
