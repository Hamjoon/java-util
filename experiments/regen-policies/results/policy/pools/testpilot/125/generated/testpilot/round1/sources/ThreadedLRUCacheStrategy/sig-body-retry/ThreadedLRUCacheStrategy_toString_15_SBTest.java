package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code toString()} implementation of {@link ThreadedLRUCacheStrategy}.
 * The method should delegate to {@link MapUtilities#mapToString(java.util.Map)} and
 * therefore produce a string representation that contains all current entries.
 */
public class ThreadedLRUCacheStrategy_toString_15_SBTest {

    @Test
    public void testToString() {
        // The constructor of ThreadedLRUCacheStrategy expects two arguments:
        // the maximum size of the cache and the concurrency level (or a similar
        // secondary parameter).  Supplying a small concurrency level (1) keeps
        // the test deterministic.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(3, 1);
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // Expected string is produced by the same utility the implementation uses.
        String expected = MapUtilities.mapToString(cache);
        String actual   = cache.toString();

        // Verify that toString() returns exactly the utility‑generated string.
        assertEquals("toString() should delegate to MapUtilities.mapToString()", expected, actual);

        // Additionally, ensure that each key‑value pair appears in the result.
        assertThat(actual, Matchers.containsString("one=1"));
        assertThat(actual, Matchers.containsString("two=2"));
        assertThat(actual, Matchers.containsString("three=3"));
    }
}
