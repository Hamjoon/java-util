package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_isEmpty_4_STest {

    @Test
    public void testIsEmpty() {
        // The ThreadedLRUCacheStrategy constructor requires two int arguments:
        //   - the maximum number of entries the cache can hold
        //   - the number of concurrent threads allowed to access the cache
        // Use modest values for the purpose of this unit test.
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(16, 4);
        assertTrue("Cache should be empty immediately after construction", cache.isEmpty());

        // Add a single entry and verify that the cache reports it is no longer empty.
        cache.put("testKey", "testValue");
        assertFalse("Cache should not be empty after a put operation", cache.isEmpty());

        // Remove the entry and verify that the cache becomes empty again.
        cache.remove("testKey");
        assertTrue("Cache should be empty after removing the only entry", cache.isEmpty());

        // Add two entries, clear the cache, and verify emptiness once more.
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        assertFalse("Cache should not be empty after adding two entries", cache.isEmpty());

        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
    }
}
