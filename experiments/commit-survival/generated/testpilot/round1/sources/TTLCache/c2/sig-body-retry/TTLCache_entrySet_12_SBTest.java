package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;
import java.util.Map.Entry;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link TTLCache#entrySet()}.
 */
public class TTLCache_entrySet_12_SBTest {

    @Test
    public void testEntrySet() {
        // Create a TTLCache with a generous TTL so entries do not expire during the test.
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>(/* maxSize */ 10, /* ttlMillis */ 60_000L);

        // Populate the cache.
        cache.put("alpha", 1);
        cache.put("beta", 2);
        cache.put("gamma", 3);

        // Retrieve the entry set.
        Set<Entry<String, Integer>> entrySet = cache.entrySet();

        // Basic non‑null and size checks.
        assertNotNull("entrySet should not be null", entrySet);
        assertEquals("entrySet should contain three entries", 3, entrySet.size());

        // Verify that the entry set contains exactly the expected key/value pairs.
        List<String> keys = new ArrayList<>();
        List<Integer> values = new ArrayList<>();
        for (Entry<String, Integer> e : entrySet) {
            keys.add(e.getKey());
            values.add(e.getValue());
        }
        assertThat("keys should match inserted keys", keys, Matchers.containsInAnyOrder("alpha", "beta", "gamma"));
        assertThat("values should match inserted values", values, Matchers.containsInAnyOrder(1, 2, 3));

        // Remove an entry via the iterator and verify the cache reflects the removal.
        Entry<String, Integer> toRemove = null;
        for (Entry<String, Integer> e : entrySet) {
            if ("beta".equals(e.getKey())) {
                toRemove = e;
                break;
            }
        }
        assertNotNull("Entry with key 'beta' must be present", toRemove);
        // The Set returned by entrySet() is a view; removing the entry should affect the cache.
        boolean removed = entrySet.remove(toRemove);
        assertTrue("Removing the entry via entrySet should succeed", removed);
        assertNull("Cache should no longer contain the removed key", cache.get("beta"));
        assertEquals("Cache size should now be 2", 2, cache.size());

        // Ensure the remaining entries are still accessible through the cache.
        assertEquals(Integer.valueOf(1), cache.get("alpha"));
        assertEquals(Integer.valueOf(3), cache.get("gamma"));
    }
}
