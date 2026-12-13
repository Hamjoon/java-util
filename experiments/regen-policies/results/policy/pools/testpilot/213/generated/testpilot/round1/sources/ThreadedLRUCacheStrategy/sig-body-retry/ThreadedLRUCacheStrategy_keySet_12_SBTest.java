package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ThreadedLRUCacheStrategy_keySet_12_SBTest {

    @Test
    public void testKeySet() {
        // Arrange – create a cache strategy and populate it with a few entries
        // The ThreadedLRUCacheStrategy constructor requires two arguments:
        //   maxSize – the maximum number of entries the cache can hold
        //   concurrencyLevel – the number of segments used for thread‑safety
        ThreadedLRUCacheStrategy<String, Integer> strategy = new ThreadedLRUCacheStrategy<>(10, 4);
        strategy.put("alpha", 1);
        strategy.put("beta", 2);
        strategy.put("gamma", 3);

        // Act – obtain the key set
        Set<String> keySet = strategy.keySet();

        // Assert – the set contains exactly the keys we inserted
        assertThat(keySet, hasSize(3));
        assertThat(keySet, containsInAnyOrder("alpha", "beta", "gamma"));

        // Assert – the returned set is unmodifiable
        try {
            keySet.add("delta");
            fail("Expected UnsupportedOperationException when adding to the key set");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            keySet.remove("alpha");
            fail("Expected UnsupportedOperationException when removing from the key set");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Assert – the set is a snapshot; further modifications to the cache do not affect it
        strategy.put("delta", 4);
        assertThat(keySet, not(hasItem("delta")));
        assertThat(strategy.keySet(), hasItem("delta"));
    }
}
