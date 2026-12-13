package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Set;
import java.util.Map;
import java.util.Iterator;

/**
 * Tests for {@link TTLCache#entrySet()}.
 */
public class TTLCache_entrySet_12_SBTest {

    @Test
    public void testEntrySet() {
        // Create a cache (default TTL – the exact value is irrelevant for this test)
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>();

        // Populate the cache
        cache.put("alpha", 10);
        cache.put("beta", 20);

        // Obtain the entry set
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();

        // The set should contain exactly the two entries we added
        assertEquals("Entry set size should be 2 after two puts", 2, entrySet.size());

        // Verify that both expected entries are present
        assertThat(entrySet, Matchers.hasItem(Matchers.<Map.Entry<String, Integer>>hasProperty("key", Matchers.is("alpha"))));
        assertThat(entrySet, Matchers.hasItem(Matchers.<Map.Entry<String, Integer>>hasProperty("key", Matchers.is("beta"))));
        assertThat(entrySet, Matchers.hasItem(Matchers.<Map.Entry<String, Integer>>hasProperty("value", Matchers.is(10))));
        assertThat(entrySet, Matchers.hasItem(Matchers.<Map.Entry<String, Integer>>hasProperty("value", Matchers.is(20))));

        // Remove one entry via the iterator and verify the cache reflects the change
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        Map.Entry<String, Integer> first = it.next();
        String removedKey = first.getKey();
        it.remove(); // should remove the entry from the cache as well

        assertFalse("Cache should no longer contain the removed key", cache.containsKey(removedKey));
        assertEquals("Entry set size should be 1 after removal", 1, entrySet.size());

        // Add a new entry directly to the cache and verify the entry set view updates automatically
        cache.put("gamma", 30);
        assertEquals("Entry set size should reflect the newly added entry", 2, entrySet.size());

        // Ensure the newly added entry appears in the entry set
        boolean foundGamma = entrySet.stream()
                .anyMatch(e -> "gamma".equals(e.getKey()) && Integer.valueOf(30).equals(e.getValue()));
        assertTrue("Entry set should contain the newly added entry (gamma,30)", foundGamma);
    }
}
