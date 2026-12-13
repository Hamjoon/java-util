package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import org.mockito.Mockito;
import java.util.HashSet;
import java.util.Set;
import java.util.Map;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.matchesPattern;

/**
 * Tests the {@code toString()} implementation of {@link ThreadedLRUCacheStrategy}.
 */
public class ThreadedLRUCacheStrategy_toString_15_SBTest {

    @Test
    public void testToString() {
        // Create a mock that calls real methods for everything except what we stub.
        @SuppressWarnings("unchecked")
        ThreadedLRUCacheStrategy<String, Integer> cache =
                Mockito.mock(ThreadedLRUCacheStrategy.class, Mockito.CALLS_REAL_METHODS);

        // Prepare a deterministic entry set containing two entries, one of which uses nulls.
        Set<Map.Entry<String, Integer>> entries = new HashSet<>();
        entries.add(new java.util.AbstractMap.SimpleEntry<>("a", 1));
        entries.add(new java.util.AbstractMap.SimpleEntry<>(null, null));

        // Stub the entrySet() method so the real toString() sees our prepared data.
        Mockito.when(cache.entrySet()).thenReturn(entries);

        // Execute the method under test.
        String result = cache.toString();

        // The order of entries in a HashSet is undefined, so accept either ordering.
        // Expected format: {a=1, null=null} or {null=null, a=1}
        assertThat(result, matchesPattern("\\{(?:a=1, null=null|null=null, a=1)\\}"));
    }
}
