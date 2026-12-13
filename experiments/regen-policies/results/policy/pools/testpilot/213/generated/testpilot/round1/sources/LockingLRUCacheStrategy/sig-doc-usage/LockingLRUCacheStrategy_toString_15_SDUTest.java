package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_toString_15_SDUTest {

    @Test
    public void testToString() {
        // Create a cache with a small capacity so we can predict ordering.
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(3);

        // Populate the cache. The most recently inserted entry should appear first.
        cache.put(1, "a");
        cache.put(2, "b");
        cache.put(3, "c");

        // Verify the initial ordering (most‑recently used first).
        String first = cache.toString();
        assertTrue("String should start with '{' and end with '}'", first.startsWith("{") && first.endsWith("}"));
        String[] firstEntries = first.substring(1, first.length() - 1).split(", ");
        assertArrayEquals("Initial LRU order is wrong", new String[]{"3=c", "2=b", "1=a"}, firstEntries);

        // Access an older entry to make it most‑recently used.
        assertEquals("a", cache.get(1));

        // Verify the ordering after the access.
        String second = cache.toString();
        String[] secondEntries = second.substring(1, second.length() - 1).split(", ");
        assertArrayEquals("LRU order after get(1) is wrong", new String[]{"1=a", "3=c", "2=b"}, secondEntries);
    }
}
