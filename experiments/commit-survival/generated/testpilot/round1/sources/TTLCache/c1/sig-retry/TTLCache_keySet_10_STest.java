package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Iterator;

/**
 * Tests for {@link TTLCache#keySet()}.
 */
public class TTLCache_keySet_10_STest {

    @Test
    public void testKeySet() {
        // Create a cache with a generous TTL so entries do not expire during the test
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>(10, 5_000L);

        // Populate the cache
        cache.put("one", 1);
        cache.put("two", 2);

        // Obtain the live key set view
        Set<String> keySet = cache.keySet();

        // Verify that the key set reflects the current contents of the cache
        assertEquals("Key set should contain exactly two entries", 2, keySet.size());
        assertTrue("Key set should contain 'one'", keySet.contains("one"));
        assertTrue("Key set should contain 'two'", keySet.contains("two"));

        // Verify that the key set is a live view: adding a new entry updates the set
        cache.put("three", 3);
        assertEquals("Key set should reflect newly added entry", 3, keySet.size());
        assertTrue("Key set should contain newly added key 'three'", keySet.contains("three"));

        // Verify that removing via the key set removes the entry from the cache
        Iterator<String> iterator = keySet.iterator();
        // Remove the first key we encounter
        if (iterator.hasNext()) {
            iterator.next();
            iterator.remove();
        }

        // After removal, both the cache and the key set should have one fewer element
        assertEquals("Cache size should be reduced after removal via keySet", 2, cache.size());
        assertEquals("Key set size should match cache size after removal", cache.size(), keySet.size());

        // Ensure the removed key is no longer present in either the cache or the key set
        // (We don't know which key was removed, so we just verify consistency)
        for (String key : keySet) {
            assertNotNull("Remaining keys must still map to a value", cache.get(key));
        }
    }
}
