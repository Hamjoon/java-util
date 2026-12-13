package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code toString()} implementation of {@link LRUCache}.
 */
public class LRUCache_toString_13_STest {

    @Test
    public void testToString() {
        // Create a small LRU cache so we can trigger eviction.
        LRUCache<Integer, String> cache = new LRUCache<>(2);

        // Populate the cache.
        cache.put(1, "one");
        cache.put(2, "two");

        // Verify that the string representation contains the inserted entries.
        String representation = cache.toString();
        assertThat(representation, Matchers.allOf(
                Matchers.containsString("1=one"),
                Matchers.containsString("2=two")
        ));

        // Add a third entry, causing the least‑recently‑used entry (key 1) to be evicted.
        cache.put(3, "three");

        // The new string representation should no longer contain the evicted entry,
        // but must contain the two most recent entries.
        representation = cache.toString();
        assertFalse("Evicted entry should not appear in toString()", representation.contains("1=one"));
        assertTrue("Remaining entry should appear in toString()", representation.contains("2=two"));
        assertTrue("New entry should appear in toString()", representation.contains("3=three"));
    }
}
