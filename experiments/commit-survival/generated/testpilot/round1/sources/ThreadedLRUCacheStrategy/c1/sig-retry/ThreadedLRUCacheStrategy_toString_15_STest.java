package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ThreadedLRUCacheStrategy_toString_15_STest {

    @Test
    public void testToString() {
        // Create a cache strategy with a small max size so we can predict the output.
        // The ThreadedLRUCacheStrategy class provides a no‑arg constructor; the
        // maximum size is configured via the setMaxSize method.
        ThreadedLRUCacheStrategy<String, Integer> strategy = new ThreadedLRUCacheStrategy<>();
        strategy.setMaxSize(3);

        // Populate the cache with a couple of entries.
        strategy.put("one", 1);
        strategy.put("two", 2);

        // Obtain the string representation.
        String description = strategy.toString();

        // Basic sanity checks – the string must be non‑null and non‑empty.
        assertNotNull("toString() returned null", description);
        assertFalse("toString() returned an empty string", description.isEmpty());

        // The description should contain the simple class name.
        assertThat(description, startsWith("ThreadedLRUCacheStrategy"));

        // It should report the configured maximum size.
        assertThat(description, containsString("maxSize=3"));

        // It should report the current number of cached entries.
        assertThat(description, containsString("size=2"));

        // The cached keys (or their values) should appear in the output.
        // This is implementation‑dependent but typical; we check for at least one key.
        assertThat(description, anyOf(containsString("one"), containsString("two")));
    }
}
