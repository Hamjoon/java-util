package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Arrays;

public class TTLCache_keySet_10_SBTest {

    @Test
    public void testKeySet() {
        // Create a cache and populate it with three entries
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>();
        cache.put("alpha", 1);
        cache.put("beta", 2);
        cache.put("gamma", 3);

        // Retrieve the key set and verify it contains exactly the inserted keys
        Set<String> keys = cache.keySet();
        assertEquals("Key set should contain three elements", 3, keys.size());
        assertTrue("Key set should contain 'alpha'", keys.contains("alpha"));
        assertTrue("Key set should contain 'beta'", keys.contains("beta"));
        assertTrue("Key set should contain 'gamma'", keys.contains("gamma"));
        assertTrue("Key set should contain exactly the inserted keys",
                keys.containsAll(Arrays.asList("alpha", "beta", "gamma")));

        // Verify that the returned set is a copy – mutating it does not affect the cache
        keys.remove("alpha");
        assertEquals("Modified copy should now have two elements", 2, keys.size());
        assertEquals("Cache should still report three keys", 3, cache.keySet().size());

        // Remove an entry from the cache and ensure the key set reflects the change
        cache.remove("beta");
        Set<String> updatedKeys = cache.keySet();
        assertEquals("After removal, cache should report two keys", 2, updatedKeys.size());
        assertFalse("Key set should no longer contain 'beta'", updatedKeys.contains("beta"));
        assertTrue("Key set should still contain 'alpha'", updatedKeys.contains("alpha"));
        assertTrue("Key set should still contain 'gamma'", updatedKeys.contains("gamma"));
    }
}
