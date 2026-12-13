package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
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

        // Verify that toString contains the inserted entries and the class name
        String initialString = cache.toString();
        assertThat(initialString, allOf(
                containsString("LRUCache"),
                containsString("first=1"),
                containsString("second=2")
        ));

        // Add a third entry, causing the least‑recently‑used entry ("first") to be evicted
        cache.put("third", 3);

        // The cache should now contain only "second" and "third"
        String afterEvictionString = cache.toString();
        assertThat(afterEvictionString, allOf(
                containsString("LRUCache"),
                not(containsString("first=1")),   // evicted entry must not appear
                containsString("second=2"),
                containsString("third=3")
        ));

        // Ensure the string representation reflects the correct size
        assertThat(afterEvictionString, containsString("size=2"));
    }
}
