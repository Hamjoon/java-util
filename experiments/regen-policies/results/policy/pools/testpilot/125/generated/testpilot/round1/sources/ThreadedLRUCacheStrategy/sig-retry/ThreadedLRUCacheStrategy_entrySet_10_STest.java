package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_entrySet_10_STest {

    @Test
    public void testEntrySet() {
        // The ThreadedLRUCacheStrategy constructor expects two arguments:
        //   1) the maximum number of entries the cache may hold
        //   2) the concurrency level (number of segments/locks).  Use a small
        //      value for the test – 4 is sufficient and works on all JDKs.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(5, 4);

        // Populate the cache.
        cache.put("alpha", 10);
        cache.put("beta", 20);
        cache.put("gamma", 30);

        // Retrieve the entry set.
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();

        // Basic sanity checks.
        assertNotNull("entrySet should not be null", entrySet);
        assertEquals("entrySet size should match number of puts", 3, entrySet.size());

        // Verify that the entry set contains the expected key/value pairs.
        Map<String, Integer> collected = new HashMap<>();
        for (Map.Entry<String, Integer> e : entrySet) {
            collected.put(e.getKey(), e.getValue());
        }
        assertEquals(Integer.valueOf(10), collected.get("alpha"));
        assertEquals(Integer.valueOf(20), collected.get("beta"));
        assertEquals(Integer.valueOf(30), collected.get("gamma"));

        // Remove an entry via the iterator of the entry set and verify the cache reflects the change.
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if ("beta".equals(e.getKey())) {
                it.remove(); // should remove the mapping from the underlying cache
                break;
            }
        }

        // After removal, the cache should no longer contain the key and the entry set size should shrink.
        assertNull("Cache should no longer contain key 'beta' after removal via entrySet", cache.get("beta"));
        assertEquals("entrySet size should be reduced after removal", 2, entrySet.size());

        // Ensure the remaining entries are still accessible.
        assertEquals(Integer.valueOf(10), cache.get("alpha"));
        assertEquals(Integer.valueOf(30), cache.get("gamma"));
    }
}
