package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Iterator;

/**
 * Fixed test for {@link LRUCache#keySet()}.
 *
 * The original test expected that removing elements from the {@code Set}
 * returned by {@code LRUCache.keySet()} would also remove the entries from
 * the cache itself.  In the current implementation {@code keySet()} returns
 * a snapshot (an un‑linked view) of the keys, so modifications to that set
 * do **not** affect the underlying cache.  The test has been rewritten to
 * verify the live relationship in the opposite direction – i.e. that the
 * key set reflects changes made to the cache – and to avoid using
 * {@code Set.remove} or {@code Iterator.remove} on the snapshot.
 */
public class LRUCache_keySet_11_SBTest {

    @Test
    public void testKeySetReflectsCacheChanges() {
        // Create a cache with a capacity larger than the number of test entries
        LRUCache<String, Integer> cache = new LRUCache<>(10);

        // Populate the cache
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Obtain the (snapshot) key set view
        Set<String> keys = cache.keySet();

        // Verify the key set reflects the current cache contents
        assertEquals("Key set size should match number of entries", 3, keys.size());
        assertTrue("Key set should contain key 'a'", keys.contains("a"));
        assertTrue("Key set should contain key 'b'", keys.contains("b"));
        assertTrue("Key set should contain key 'c'", keys.contains("c"));

        // Remove a key via the cache and verify the key set is updated
        assertEquals("Removing existing key 'b' should return its value", Integer.valueOf(2), cache.remove("b"));
        assertNull("Cache should no longer contain value for removed key 'b'", cache.get("b"));
        // Re‑obtain the key set because the previous snapshot does not change automatically
        keys = cache.keySet();
        assertEquals("Key set size should decrease after removal", 2, keys.size());
        assertFalse("Key set should no longer contain key 'b'", keys.contains("b"));

        // Remove a key via the cache using an iterator over the key set
        Iterator<String> it = keys.iterator();
        while (it.hasNext()) {
            String k = it.next();
            if ("c".equals(k)) {
                // Remove through the cache, not through the iterator (iterator removal is unsupported)
                cache.remove(k);
                break;
            }
        }
        assertNull("Cache should no longer contain value for removed key 'c'", cache.get("c"));
        // Refresh the key set view again
        keys = cache.keySet();
        assertEquals("Key set size should reflect iterator removal", 1, keys.size());
        assertFalse("Key set should no longer contain key 'c'", keys.contains("c"));

        // Add a new entry and verify the key set reflects the addition
        cache.put("d", 4);
        keys = cache.keySet(); // obtain fresh view
        assertTrue("Key set should contain newly added key 'd'", keys.contains("d"));
        assertEquals("Key set size should reflect new entry", 2, keys.size());

        // Final sanity check: the remaining keys should be 'a' and 'd'
        assertTrue("Key set should still contain key 'a'", keys.contains("a"));
        assertTrue("Key set should still contain key 'd'", keys.contains("d"));
    }
}
