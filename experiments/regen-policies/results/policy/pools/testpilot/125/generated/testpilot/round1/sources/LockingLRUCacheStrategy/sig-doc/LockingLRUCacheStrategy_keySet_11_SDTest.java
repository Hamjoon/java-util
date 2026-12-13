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

        // first keySet – should contain exactly the three keys in LRU order (oldest first)
        Set<Integer> keys = cache.keySet();
        assertEquals("keySet size after initial puts", 3, keys.size());
        assertTrue("keySet should contain all inserted keys",
                keys.containsAll(Arrays.asList(1, 2, 3)));

        Iterator<Integer> it = keys.iterator();
        assertEquals("LRU order – first inserted key should be first", Integer.valueOf(1), it.next());
        assertEquals("LRU order – second inserted key should be second", Integer.valueOf(2), it.next());
        assertEquals("LRU order – third inserted key should be third", Integer.valueOf(3), it.next());

        // Access key 2 to make it the most‑recently‑used entry
        cache.get(2);

        // second keySet – order must now reflect the updated LRU ordering
        Set<Integer> keysAfterAccess = cache.keySet();
        assertEquals("keySet size after access", 3, keysAfterAccess.size());

        Iterator<Integer> it2 = keysAfterAccess.iterator();
        // Expected order: 1 (still least‑recently‑used), 3 (middle), 2 (most‑recently‑used)
        assertEquals("After get(2), key 1 should be LRU", Integer.valueOf(1), it2.next());
        assertEquals("After get(2), key 3 should be middle", Integer.valueOf(3), it2.next());
        assertEquals("After get(2), key 2 should be MRU", Integer.valueOf(2), it2.next());
    }
}
