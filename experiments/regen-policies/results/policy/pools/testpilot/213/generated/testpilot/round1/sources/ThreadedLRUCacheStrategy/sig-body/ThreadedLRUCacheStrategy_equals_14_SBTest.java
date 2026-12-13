package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ThreadedLRUCacheStrategy#equals(Object)}.
 */
public class ThreadedLRUCacheStrategy_equals_14_SBTest {

    @Test
    public void testEquals() {
        // Create a ThreadedLRUCacheStrategy and populate it
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>();
        cache.put("a", 1);
        cache.put("b", 2);

        // 1. Equality with itself (reflexive)
        assertTrue("Cache should be equal to itself", cache.equals(cache));

        // 2. Equality with another Map that has the same entries
        Map<String, Integer> sameEntries = new HashMap<>();
        sameEntries.put("a", 1);
        sameEntries.put("b", 2);
        assertTrue("Cache should be equal to a Map with identical entry set", cache.equals(sameEntries));

        // 3. Inequality with a Map that differs in at least one entry
        Map<String, Integer> differentEntries = new HashMap<>();
        differentEntries.put("a", 1);
        differentEntries.put("b", 3); // different value
        assertFalse("Cache should not be equal to a Map with a different entry set", cache.equals(differentEntries));

        // 4. Inequality with an object that is not a Map
        assertFalse("Cache should not be equal to a non‑Map object", cache.equals("not a map"));

        // 5. Inequality with null
        assertFalse("Cache should not be equal to null", cache.equals(null));
    }
}
