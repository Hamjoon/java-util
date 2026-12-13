package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.util.AbstractMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.fail;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ThreadedLRUCacheStrategy_entrySet_10_SBTest {

    @Test
    public void testEntrySet() {
        // Create a small LRU cache and populate it
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>();
        // The strategy allows the maximum size to be configured after construction
        cache.setMaxSize(5);

        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Obtain the entry set snapshot
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();

        // Verify the snapshot contains exactly the three entries we added
        assertThat(entrySet, hasSize(3));
        assertThat(entrySet, containsInAnyOrder(
                new AbstractMap.SimpleEntry<>("a", 1),
                new AbstractMap.SimpleEntry<>("b", 2),
                new AbstractMap.SimpleEntry<>("c", 3)
        ));

        // Verify the set is unmodifiable
        try {
            entrySet.add(new AbstractMap.SimpleEntry<>("d", 4));
            fail("Expected UnsupportedOperationException when adding to entrySet");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            entrySet.remove(entrySet.iterator().next());
            fail("Expected UnsupportedOperationException when removing from entrySet");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Add a new entry to the cache after the snapshot was taken
        cache.put("d", 4);

        // The previously obtained entrySet must remain unchanged (snapshot semantics)
        assertThat(entrySet, hasSize(3));
        assertThat(entrySet, not(hasItem(new AbstractMap.SimpleEntry<>("d", 4))));
    }
}
