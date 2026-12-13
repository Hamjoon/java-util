package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.Set;
import java.util.Iterator;

/**
 * Tests for {@link ThreadedLRUCacheStrategy#entrySet()}.
 */
public class ThreadedLRUCacheStrategy_entrySet_11_STest {

    @Test
    public void testEntrySet() {
        // Create a cache with a capacity larger than the number of test entries.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<String, Integer>(10);

        // Populate the cache.
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Obtain the entry set view.
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();

        // The entry set should contain exactly three entries.
        assertThat(entrySet, Matchers.hasSize(3));

        // Verify that each expected key/value pair is present.
        assertTrue(entrySet.stream().anyMatch(e -> e.getKey().equals("a") && e.getValue().equals(1)));
        assertTrue(entrySet.stream().anyMatch(e -> e.getKey().equals("b") && e.getValue().equals(2)));
        assertTrue(entrySet.stream().anyMatch(e -> e.getKey().equals("c") && e.getValue().equals(3)));

        // Modify the value of an existing entry via the entry set.
        for (Map.Entry<String, Integer> e : entrySet) {
            if (e.getKey().equals("b")) {
                e.setValue(20);
                break;
            }
        }
        // The underlying cache must reflect the updated value.
        assertEquals(Integer.valueOf(20), cache.get("b"));

        // Remove an entry using the iterator's remove method.
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if (e.getKey().equals("c")) {
                it.remove();
                break;
            }
        }
        // The cache should no longer contain the removed key.
        assertFalse(cache.containsKey("c"));
        // The entry set size must now be two.
        assertThat(entrySet, Matchers.hasSize(2));
    }
}
