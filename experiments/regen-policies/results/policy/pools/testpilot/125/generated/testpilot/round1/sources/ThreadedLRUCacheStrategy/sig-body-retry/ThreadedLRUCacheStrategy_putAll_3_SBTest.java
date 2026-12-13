package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_putAll_3_SBTest {

    @Test
    public void testPutAll() {
        // Create a cache with a small capacity so we can easily verify contents.
        ThreadedLRUCacheStrategy<Integer, String> realCache = new ThreadedLRUCacheStrategy<Integer, String>(3);
        // Spy on the real instance to verify that put(...) is invoked for each entry.
        ThreadedLRUCacheStrategy<Integer, String> cache = Mockito.spy(realCache);

        // Prepare a map with two entries.
        Map<Integer, String> source = new HashMap<>();
        source.put(1, "one");
        source.put(2, "two");

        // Call the method under test.
        cache.putAll(source);

        // Verify that put(...) was called exactly once for each key/value pair.
        Mockito.verify(cache, Mockito.times(1)).put(1, "one");
        Mockito.verify(cache, Mockito.times(1)).put(2, "two");

        // The cache should now contain both entries.
        assertEquals("one", cache.get(1));
        assertEquals("two", cache.get(2));
        assertEquals(2, cache.size());

        // Adding a third entry via putAll should also work and respect LRU ordering.
        Map<Integer, String> extra = new HashMap<>();
        extra.put(3, "three");
        cache.putAll(extra);
        assertEquals("three", cache.get(3));
        assertEquals(3, cache.size());

        // Adding a fourth entry should evict the least‑recently‑used (key 1).
        Map<Integer, String> overflow = new HashMap<>();
        overflow.put(4, "four");
        cache.putAll(overflow);
        assertNull("Entry 1 should have been evicted", cache.get(1));
        assertEquals("four", cache.get(4));
        assertEquals(3, cache.size());
    }
}
