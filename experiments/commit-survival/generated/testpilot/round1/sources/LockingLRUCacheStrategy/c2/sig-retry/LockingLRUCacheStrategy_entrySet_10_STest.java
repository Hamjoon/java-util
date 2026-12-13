package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_entrySet_10_STest {

    @Test
    public void testEntrySet() {
        // Create a cache with a modest capacity
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(10);

        // Populate the cache
        cache.put("alpha", 1);
        cache.put("beta", 2);
        cache.put("gamma", 3);

        // Retrieve the entry set
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();

        // Verify the entry set reflects the cache contents
        assertNotNull("entrySet should not be null", entrySet);
        assertEquals("entrySet size should match number of inserted entries", 3, entrySet.size());

        // Helper to check presence of a specific entry
        boolean containsAlpha = entrySet.stream()
                .anyMatch(e -> "alpha".equals(e.getKey()) && Integer.valueOf(1).equals(e.getValue()));
        boolean containsBeta = entrySet.stream()
                .anyMatch(e -> "beta".equals(e.getKey()) && Integer.valueOf(2).equals(e.getValue()));
        boolean containsGamma = entrySet.stream()
                .anyMatch(e -> "gamma".equals(e.getKey()) && Integer.valueOf(3).equals(e.getValue()));

        assertTrue("entrySet should contain entry (alpha,1)", containsAlpha);
        assertTrue("entrySet should contain entry (beta,2)", containsBeta);
        assertTrue("entrySet should contain entry (gamma,3)", containsGamma);

        // Attempt to remove an entry via the iterator of the entry set.
        // The iterator returned by LockingLRUCacheStrategy.entrySet() is expected to be unmodifiable,
        // therefore calling remove() should throw UnsupportedOperationException.
        Iterator<Map.Entry<String, Integer>> iterator = entrySet.iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Integer> entry = iterator.next();
            if ("beta".equals(entry.getKey())) {
                try {
                    iterator.remove();
                    fail("iterator.remove() should have thrown UnsupportedOperationException");
                } catch (UnsupportedOperationException expected) {
                    // expected behaviour – the entry set is read‑only
                }
            }
        }

        // After the failed removal attempt, the cache should still contain "beta"
        assertEquals("Cache should still contain key 'beta' after attempted removal via entrySet iterator",
                Integer.valueOf(2), cache.get("beta"));

        // The entry set size should remain unchanged
        assertEquals("entrySet size should remain unchanged after attempted removal", 3, cache.entrySet().size());

        // Ensure the remaining entries are still present
        assertNotNull("Entry for 'alpha' should still be present", cache.get("alpha"));
        assertNotNull("Entry for 'gamma' should still be present", cache.get("gamma"));
    }
}
