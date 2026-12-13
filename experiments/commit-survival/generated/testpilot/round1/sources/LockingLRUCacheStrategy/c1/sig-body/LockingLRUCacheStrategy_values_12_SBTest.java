package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Tests the {@code values()} method of {@link LockingLRUCacheStrategy}.
 * The test verifies that the collection returned reflects the internal LRU order
 * (most‑recently used first) after a series of puts and a get that changes the ordering.
 */
public class LockingLRUCacheStrategy_values_12_SBTest {

    @Test
    public void testValues() {
        // Create a cache with capacity 3
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);

        // Populate the cache
        cache.put("a", 1); // a is most‑recent
        cache.put("b", 2); // b becomes most‑recent, order: b, a
        cache.put("c", 3); // c becomes most‑recent, order: c, b, a

        // Access "a" to move it to the head (most‑recent)
        assertEquals(Integer.valueOf(1), cache.get("a"));

        // Expected order after the get: a (most‑recent), c, b (least‑recent)
        List<Integer> expected = new ArrayList<>();
        expected.add(1); // value for "a"
        expected.add(3); // value for "c"
        expected.add(2); // value for "b"

        // Retrieve the values collection
        Collection<Integer> values = cache.values();

        // Convert to a list to assert ordering
        List<Integer> actual = new ArrayList<>(values);

        // Verify the ordering matches the expected LRU order
        assertThat(actual, contains(expected.toArray()));
    }
}
