package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_toString_15_SBUTest {

    @Test
    public void testToString() {
        // Create a ThreadedLRUCacheStrategy instance with a modest max size and concurrency level.
        // The generic types are not important for this test, so we use raw types.
        ThreadedLRUCacheStrategy strategy = new ThreadedLRUCacheStrategy(5, 5);

        // Compute the expected string using the same utility that the implementation delegates to.
        String expected = MapUtilities.mapToString(strategy);

        // The toString implementation should return exactly the same string.
        String actual = strategy.toString();

        assertEquals(
                "ThreadedLRUCacheStrategy.toString() should delegate to MapUtilities.mapToString(this)",
                expected,
                actual
        );
    }
}
