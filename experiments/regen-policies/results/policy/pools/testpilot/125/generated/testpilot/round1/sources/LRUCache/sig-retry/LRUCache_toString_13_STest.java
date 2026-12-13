package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class LRUCache_toString_13_STest {

    @Test
    public void testToString() {
        // Create a cache with a maximum size of 2 entries
        LRUCache<String, Integer> cache = new LRUCache<>(2);

        // Populate the cache
        cache.put("first", 1);
        cache.put("second", 2);

        // Verify that toString contains the inserted entries.
        // The actual LRUCache implementation prints only the map contents,
        // e.g. "{second=2, first=1}" – it does not include the class name or size.
        String initialString = cache.toString();
        assertThat(initialString, allOf(
                containsString("first=1"),
                containsString("second=2")
        ));

        // Add a third entry, causing the least‑recently‑used entry ("first") to be evicted
        cache.put("third", 3);

        // The cache should now contain only "second" and "third"
        String afterEvictionString = cache.toString();
        assertThat(afterEvictionString, allOf(
                not(containsString("first=1")),   // evicted entry must not appear
                containsString("second=2"),
                containsString("third=3")
        ));

        // Optionally, verify that exactly two entries are present.
        // A simple way is to count the number of '=' characters, which should be 2.
        long entryCount = afterEvictionString.chars().filter(ch -> ch == '=').count();
        assertEquals("Cache should contain exactly two entries", 2L, entryCount);
    }
}
