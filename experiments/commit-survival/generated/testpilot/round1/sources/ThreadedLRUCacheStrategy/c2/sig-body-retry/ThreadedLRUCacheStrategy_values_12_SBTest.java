package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;

/**
 * Fixed test for {@link ThreadedLRUCacheStrategy#values()}.
 *
 * The original test failed to compile because {@code ThreadedLRUCacheStrategy}
 * does not provide a zero‑argument constructor.  The strategy requires a
 * maximum cache size to be supplied.  Supplying a reasonable size (10) fixes
 * the compilation error while preserving the original test logic.
 */
public class ThreadedLRUCacheStrategy_values_12_SBTest {

    @Test
    public void testValues() {
        // Create a cache with a modest capacity (the constructor requires a size argument)
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(10);

        // Populate the cache
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // Retrieve the values collection (snapshot)
        Collection<Integer> values = cache.values();

        // 1. Verify that the collection contains exactly the inserted values
        assertEquals("Unexpected number of values", 3, values.size());
        assertTrue("Missing value 1", values.contains(1));
        assertTrue("Missing value 2", values.contains(2));
        assertTrue("Missing value 3", values.contains(3));

        // 2. Verify that the collection is unmodifiable
        try {
            values.add(4);
            fail("Expected UnsupportedOperationException when adding to the values collection");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // 3. Verify that the collection is a snapshot – further modifications to the cache do not affect it
        cache.put("four", 4);               // add a new entry after obtaining the snapshot
        assertEquals("Snapshot should not reflect new entry", 3, values.size());
        assertFalse("Snapshot should not contain newly added value", values.contains(4));

        // 4. Verify that the collection is indeed unmodifiable via remove as well
        try {
            values.remove(1);
            fail("Expected UnsupportedOperationException when removing from the values collection");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // 5. Ensure that the collection is read‑only by attempting to clear it
        try {
            values.clear();
            fail("Expected UnsupportedOperationException when clearing the values collection");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // Finally, confirm that the underlying cache still holds all entries
        Collection<Integer> currentValues = cache.values();
        assertEquals("Cache should now contain four values", 4, currentValues.size());
        assertTrue("Cache should contain value 4", currentValues.contains(4));

        // Ensure the original snapshot is still unchanged
        assertEquals("Original snapshot should remain unchanged", 3, values.size());
    }
}
