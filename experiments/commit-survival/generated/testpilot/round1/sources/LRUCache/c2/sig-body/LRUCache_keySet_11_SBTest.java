package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Iterator;

public class LRUCache_keySet_11_SBTest {

    @Test
    public void testKeySet() {
        // Create a cache with a capacity larger than the number of test entries
        LRUCache<String, Integer> cache = new LRUCache<>(10);

        // Populate the cache
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Obtain the live key set view
        Set<String> keys = cache.keySet();

        // Verify the key set reflects the current cache contents
        assertEquals("Key set size should match number of entries", 3, keys.size());
        assertTrue("Key set should contain key 'a'", keys.contains("a"));
        assertTrue("Key set should contain key 'b'", keys.contains("b"));
        assertTrue("Key set should contain key 'c'", keys.contains("c"));

        // Remove a key via the set and verify the cache is updated
        assertTrue("Removing existing key 'b' should succeed", keys.remove("b"));
        assertNull("Cache should no longer contain value for removed key 'b'", cache.get("b"));
        assertEquals("Key set size should decrease after removal", 2, keys.size());

        // Remove a key via the iterator and verify the cache is updated
        Iterator<String> it = keys.iterator();
        while (it.hasNext()) {
            String k = it.next();
            if ("c".equals(k)) {
                it.remove();
            }
        }
        assertNull("Cache should no longer contain value for removed key 'c'", cache.get("c"));
        assertEquals("Key set size should reflect iterator removal", 1, keys.size());

        // Add a new entry and verify the key set reflects the addition
        cache.put("d", 4);
        assertTrue("Key set should contain newly added key 'd'", keys.contains("d"));
        assertEquals("Key set size should reflect new entry", 2, keys.size());

        // Final sanity check: the remaining keys should be 'a' and 'd'
        assertTrue("Key set should still contain key 'a'", keys.contains("a"));
        assertTrue("Key set should still contain key 'd'", keys.contains("d"));
    }
}
