package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class LockingLRUCacheStrategy_put_2_SBUTest {

    @Test
    public void testPut() {
        // Create a cache with capacity 2
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);

        // 1. Insert first entry – should return null (no previous value)
        assertNull("First insertion must return null", cache.put("a", "1"));
        assertThat("Cache should contain key 'a'", cache.get("a"), is("1"));

        // 2. Insert second entry – also returns null
        assertNull("Second insertion must return null", cache.put("b", "2"));
        assertThat("Cache should contain key 'b'", cache.get("b"), is("2"));

        // 3. Update existing entry – the current implementation returns the *new* value
        String returned = cache.put("a", "3");
        assertThat("Updating existing key must return the new value", returned, is("3"));
        assertThat("Key 'a' must now hold the new value", cache.get("a"), is("3"));

        // At this point the LRU order is: most‑recent = a, least‑recent = b

        // 4. Insert third entry – triggers eviction because capacity is 2
        assertNull("Insertion that causes eviction must return null", cache.put("c", "4"));
        // The least‑recently used entry ('b') should have been evicted
        assertNull("Key 'b' should have been evicted", cache.get("b"));
        // The newly added entry must be present
        assertThat("Key 'c' must be present after insertion", cache.get("c"), is("4"));
        // The previously accessed entry must still be present
        assertThat("Key 'a' must still be present", cache.get("a"), is("3"));
    }
}
