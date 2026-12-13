package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.matchesPattern;

/**
 * Tests the {@code toString()} implementation of {@link ThreadedLRUCacheStrategy}.
 *
 * The original test created a pure mock of {@code ThreadedLRUCacheStrategy} which left the
 * internal {@code cache} field {@code null}.  The real {@code toString()} implementation
 * accesses that field, causing a {@code NullPointerException}.  The fix creates a real
 * instance (so all internal state is correctly initialised) and then spies on it, stubbing
 * only {@code entrySet()} to return a deterministic collection.
 */
public class ThreadedLRUCacheStrategy_toString_15_SBTest {

    @Test
    public void testToString() {
        // Create a real instance with a small capacity (the exact value is irrelevant for this test)
        ThreadedLRUCacheStrategy<String, Integer> realCache = new ThreadedLRUCacheStrategy<>(2);

        // Spy on the real instance so we can stub entrySet() while keeping the internal state intact
        ThreadedLRUCacheStrategy<String, Integer> cache =
                Mockito.spy(realCache);

        // Prepare a deterministic entry set containing two entries, one of which uses nulls.
        Set<Map.Entry<String, Integer>> entries = new HashSet<>();
        entries.add(new java.util.AbstractMap.SimpleEntry<>("a", 1));
        entries.add(new java.util.AbstractMap.SimpleEntry<>(null, null));

        // Stub the entrySet() method so the real toString() sees our prepared data.
        Mockito.doReturn(entries).when(cache).entrySet();

        // Execute the method under test.
        String result = cache.toString();

        // The order of entries in a HashSet is undefined, so accept either ordering.
        // Expected format: {a=1, null=null} or {null=null, a=1}
        assertThat(result, matchesPattern("\\{(?:a=1, null=null|null=null, a=1)\\}"));
    }
}
