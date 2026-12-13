package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collection;

/**
 * Tests for {@link LRUCache#values()}.
 */
public class LRUCache_values_12_STest {

    @Test
    public void testValues() {
        // Create a cache with a capacity of 3 entries.
        LRUCache<Integer, String> cache = new LRUCache<>(3);

        // Populate the cache.
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // The most‑recently used entry is the last one inserted (key 3).
        // values() should return the values ordered from most‑recent to least‑recent.
        Collection<String> initialValues = cache.values();
        assertThat("Initial ordering of values is incorrect",
                initialValues, Matchers.contains("three", "two", "one"));

        // Access key 1 to make it the most‑recently used entry.
        cache.get(1);

        // After the access the ordering must reflect the new LRU order.
        Collection<String> afterAccessValues = cache.values();
        assertThat("Ordering after accessing key 1 is incorrect",
                afterAccessValues, Matchers.contains("one", "three", "two"));

        // The collection returned by values() must be a snapshot – attempts to modify it
        // should not affect the cache and must throw UnsupportedOperationException.
        try {
            afterAccessValues.add("four");
            fail("values() collection should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Verify the cache still contains exactly the three original entries.
        assertEquals(3, cache.size());
        assertEquals("one",   cache.get(1));
        assertEquals("three", cache.get(3));
        assertEquals("two",   cache.get(2));
    }
}
