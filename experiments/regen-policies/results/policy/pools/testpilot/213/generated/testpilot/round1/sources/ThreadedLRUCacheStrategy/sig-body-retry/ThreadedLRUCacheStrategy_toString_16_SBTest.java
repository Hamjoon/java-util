package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_toString_16_SBTest {

    @Test
    public void testToString() {
        // Create a fresh cache instance with reasonable defaults (capacity 16, concurrency 4)
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(16, 4);

        // Verify that the string representation of an empty cache matches MapUtilities.mapToString
        String emptyExpected = MapUtilities.mapToString(cache);
        assertEquals("Empty cache toString should match MapUtilities.mapToString", emptyExpected, cache.toString());

        // Populate the cache with a couple of entries
        cache.put("firstKey", 1);
        cache.put("secondKey", 2);

        // The expected string is produced by MapUtilities.mapToString directly
        String populatedExpected = MapUtilities.mapToString(cache);
        assertEquals("Populated cache toString should match MapUtilities.mapToString", populatedExpected, cache.toString());
    }
}
