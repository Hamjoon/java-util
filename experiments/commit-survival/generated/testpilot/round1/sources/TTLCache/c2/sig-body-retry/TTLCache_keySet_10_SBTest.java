package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;

/**
 * Tests the {@code keySet()} method of {@link TTLCache}.
 */
public class TTLCache_keySet_10_SBTest {

    @Test
    public void testKeySet() {
        // Create a cache and populate it with a few entries.
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>();
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // Verify that keySet returns exactly the keys we inserted.
        Set<String> keys = cache.keySet();
        assertThat(keys, Matchers.containsInAnyOrder("one", "two", "three"));
        assertEquals(3, keys.size());

        // The returned set is a view of the cache – mutating it must affect the cache.
        keys.remove("one");
        assertFalse("Cache should no longer contain 'one' after the set is modified",
                    cache.containsKey("one"));
        assertEquals(2, cache.keySet().size());

        // Remove an entry from the cache and ensure keySet reflects the change.
        cache.remove("two");
        Set<String> keysAfterRemoval = cache.keySet();
        assertThat(keysAfterRemoval, Matchers.containsInAnyOrder("three"));
        assertEquals(1, keysAfterRemoval.size());

        // Ensure that calling keySet again after no further changes yields the same view.
        Set<String> secondCall = cache.keySet();
        assertEquals(keysAfterRemoval, secondCall);
    }
}
