package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Map;

public class LockingLRUCacheStrategy_putAll_4_SBDTest {

    @Test
    public void testPutAll() {
        // ----- Normal operation -------------------------------------------------
        // Create a cache with a reasonable capacity (the exact constructor signature
        // may differ; adjust if necessary).
        LockingLRUCacheStrategy<String, Integer> realCache = new LockingLRUCacheStrategy<>(10);
        // Spy on the cache so we can verify that put(...) is invoked for each entry.
        LockingLRUCacheStrategy<String, Integer> cache = Mockito.spy(realCache);

        // Prepare a source map with a few entries.
        Map<String, Integer> source = new ConcurrentHashMapNullSafe<>();
        source.put("one", 1);
        source.put("two", 2);
        source.put("three", 3);

        // Execute the method under test.
        cache.putAll(source);

        // Verify that all entries are now present in the cache.
        assertEquals("Cache should contain exactly the entries from the source map",
                source.size(), cache.size());
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(2), cache.get("two"));
        assertEquals(Integer.valueOf(3), cache.get("three"));

        // Verify that the internal put(...) method was called once per entry.
        Mockito.verify(cache, Mockito.times(1)).put("one", 1);
        Mockito.verify(cache, Mockito.times(1)).put("two", 2);
        Mockito.verify(cache, Mockito.times(1)).put("three", 3);

        // ----- Null argument handling -------------------------------------------
        try {
            cache.putAll(null);
            fail("Expected NullPointerException when putAll is called with null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes.
        }
    }
}
