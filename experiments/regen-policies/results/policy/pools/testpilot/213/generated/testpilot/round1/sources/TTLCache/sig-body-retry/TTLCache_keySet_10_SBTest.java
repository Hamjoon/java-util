package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Arrays;

public class TTLCache_keySet_10_SBTest {

    @Test
    public void testKeySet() {
        // Create a cache (default constructor – TTL is not relevant for this test)
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>();

        // Populate the cache with three entries
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Verify that keySet contains exactly the three keys we added
        Set<String> keys = cache.keySet();
        assertEquals("keySet should contain three elements", 3, keys.size());
        assertTrue("keySet should contain key 'a'", keys.contains("a"));
        assertTrue("keySet should contain key 'b'", keys.contains("b"));
        assertTrue("keySet should contain key 'c'", keys.contains("c"));
        assertTrue("keySet should contain exactly the expected keys",
                keys.containsAll(Arrays.asList("a", "b", "c")));

        // Remove one entry from the cache and verify that keySet reflects the change
        cache.remove("b");
        Set<String> keysAfterRemoval = cache.keySet();
        assertEquals("keySet should contain two elements after removal", 2, keysAfterRemoval.size());
        assertTrue("keySet should still contain key 'a'", keysAfterRemoval.contains("a"));
        assertTrue("keySet should still contain key 'c'", keysAfterRemoval.contains("c"));
        assertFalse("keySet should no longer contain removed key 'b'", keysAfterRemoval.contains("b"));

        // Ensure that the Set returned by keySet is a copy – mutating it does not affect the cache
        keysAfterRemoval.remove("a");
        assertTrue("Cache should still contain key 'a' after external Set modification",
                cache.keySet().contains("a"));
    }
}
