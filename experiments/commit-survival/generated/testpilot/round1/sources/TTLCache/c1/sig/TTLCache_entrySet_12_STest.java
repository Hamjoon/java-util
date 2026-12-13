package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.Set;
import java.util.Iterator;

/**
 * Tests for {@link TTLCache#entrySet()}.
 */
public class TTLCache_entrySet_12_STest {

    @Test
    public void testEntrySet() {
        // Create a TTLCache with a long TTL so entries do not expire during the test
        TTLCache<String, Integer> cache = new TTLCache<>(10_000); // 10 seconds TTL

        // Populate the cache
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);

        // Obtain the entry set
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();

        // Verify the entry set reflects the current contents of the cache
        assertEquals("Entry set size should match number of entries in cache", 3, entrySet.size());

        // Verify that each expected key/value pair is present
        assertThat(entrySet, Matchers.containsInAnyOrder(
                Matchers.<Map.Entry<String, Integer>>hasProperty("key", Matchers.is("one")),
                Matchers.<Map.Entry<String, Integer>>hasProperty("key", Matchers.is("two")),
                Matchers.<Map.Entry<String, Integer>>hasProperty("key", Matchers.is("three"))
        ));

        // Remove an entry via the entry set iterator and verify the cache updates
        Iterator<Map.Entry<String, Integer>> iterator = entrySet.iterator();
        assertTrue("Iterator should have at least one element", iterator.hasNext());
        Map.Entry<String, Integer> first = iterator.next();
        iterator.remove(); // removes the entry from the cache as well

        // After removal, both the cache and the entry set should have one fewer element
        assertEquals("Cache size should decrease after removal via entrySet iterator", 2, cache.size());
        assertEquals("Entry set size should decrease after removal via iterator", 2, entrySet.size());
        assertNull("Removed key should no longer be present in cache", cache.get(first.getKey()));

        // Add a new entry directly to the cache and verify the entry set reflects it immediately
        cache.put("four", 4);
        assertEquals("Cache size should be 3 after adding a new entry", 3, cache.size());
        assertEquals("Entry set should reflect newly added entry", 3, entrySet.size());

        // Verify the newly added entry is present in the entry set
        boolean foundFour = entrySet.stream()
                .anyMatch(e -> "four".equals(e.getKey()) && Integer.valueOf(4).equals(e.getValue()));
        assertTrue("Entry set should contain the newly added entry (four,4)", foundFour);
    }
}
