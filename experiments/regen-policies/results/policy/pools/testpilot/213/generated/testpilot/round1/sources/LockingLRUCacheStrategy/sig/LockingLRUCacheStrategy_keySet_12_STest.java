package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import java.util.Set;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_keySet_12_STest {

    @Test
    public void testKeySet() {
        // Create a cache strategy with a generous max size
        LockingLRUCacheStrategy<String, Integer> strategy = new LockingLRUCacheStrategy<>(10);

        // Populate the cache
        strategy.put("alpha", 1);
        strategy.put("beta", 2);
        strategy.put("gamma", 3);

        // Obtain the key set view
        Set<String> keys = strategy.keySet();

        // The key set must contain exactly the keys we inserted
        assertEquals("Key set size should be 3", 3, keys.size());
        assertTrue("Key set should contain 'alpha'", keys.contains("alpha"));
        assertTrue("Key set should contain 'beta'", keys.contains("beta"));
        assertTrue("Key set should contain 'gamma'", keys.contains("gamma"));

        // Removing a key via the set view must remove it from the cache as well
        boolean removed = keys.remove("beta");
        assertTrue("Removing 'beta' via keySet should succeed", removed);
        assertFalse("Key set should no longer contain 'beta'", keys.contains("beta"));
        assertNull("Cache should no longer contain value for 'beta'", strategy.get("beta"));
        assertEquals("Key set size should now be 2", 2, keys.size());

        // Adding a new entry after the key set was obtained must be reflected in the set
        strategy.put("delta", 4);
        assertTrue("Key set should reflect newly added key 'delta'", keys.contains("delta"));
        assertEquals("Key set size should be 3 after adding 'delta'", 3, keys.size());

        // Verify that the iterator of the key set works and can remove entries
        int count = 0;
        for (String k : keys) {
            count++;
            if ("alpha".equals(k)) {
                // remove via iterator
                keys.remove(k);
                break;
            }
        }
        assertEquals("Iterator should have visited at least one element", 1, count);
        assertFalse("Key set should no longer contain 'alpha' after iterator removal", keys.contains("alpha"));
        assertNull("Cache should no longer contain value for 'alpha'", strategy.get("alpha"));
    }
}
