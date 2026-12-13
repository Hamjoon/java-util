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

        // Remove an entry via the iterator of the entry set and verify the cache updates accordingly
        Iterator<Map.Entry<String, Integer>> iterator = entrySet.iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Integer> entry = iterator.next();
            if ("beta".equals(entry.getKey())) {
                iterator.remove(); // should remove the mapping from the cache
            }
        }

        // After removal, the cache should no longer contain "beta"
        assertNull("Cache should no longer contain key 'beta' after removal via entrySet iterator", cache.get("beta"));
        // The entry set size should now be 2
        assertEquals("entrySet size should reflect removal", 2, cache.entrySet().size());

        // Ensure the remaining entries are still present
        assertNotNull("Entry for 'alpha' should still be present", cache.get("alpha"));
        assertNotNull("Entry for 'gamma' should still be present", cache.get("gamma"));
    }
}
