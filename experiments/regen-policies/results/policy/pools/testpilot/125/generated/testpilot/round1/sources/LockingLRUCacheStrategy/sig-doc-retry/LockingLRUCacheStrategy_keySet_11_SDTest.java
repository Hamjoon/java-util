package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import java.util.Arrays;
import java.util.Iterator;
import java.util.Set;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_keySet_11_SDTest {

    @Test
    public void testKeySet() {
        // create a cache with a small capacity so we can easily reason about ordering
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(3);

        // populate the cache
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // first keySet – should contain exactly the three keys in *MRU* order (newest first)
        Set<Integer> keys = cache.keySet();
        assertEquals("keySet size after initial puts", 3, keys.size());
        assertTrue("keySet should contain all inserted keys",
                keys.containsAll(Arrays.asList(1, 2, 3)));

        Iterator<Integer> it = keys.iterator();
        // The implementation returns the most‑recently‑used key first.
        assertEquals("MRU order – most recent key should be first", Integer.valueOf(3), it.next());
        assertEquals("MRU order – second most recent key should be second", Integer.valueOf(2), it.next());
        assertEquals("MRU order – least recent key should be third", Integer.valueOf(1), it.next());

        // Access key 2 to make it the most‑recently‑used entry
        cache.get(2);

        // second keySet – order must now reflect the updated LRU ordering (most recent first)
        Set<Integer> keysAfterAccess = cache.keySet();
        assertEquals("keySet size after access", 3, keysAfterAccess.size());

        Iterator<Integer> it2 = keysAfterAccess.iterator();
        // Expected order after get(2): 2 (most‑recent), 3 (middle), 1 (least‑recent)
        assertEquals("After get(2), key 2 should be most‑recent", Integer.valueOf(2), it2.next());
        assertEquals("After get(2), key 3 should be middle", Integer.valueOf(3), it2.next());
        assertEquals("After get(2), key 1 should be least‑recent", Integer.valueOf(1), it2.next());
    }
}
