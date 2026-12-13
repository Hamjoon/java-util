package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import java.util.AbstractMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

/**
 * Tests the {@code hashCode()} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_hashCode_26_SBDTest {

    @Test
    public void testHashCode() {
        // Create a mock of the abstract class that calls real methods where possible
        @SuppressWarnings("unchecked")
        AbstractConcurrentNullSafeMap<String, String> map =
                Mockito.mock(AbstractConcurrentNullSafeMap.class, Mockito.CALLS_REAL_METHODS);

        // Prepare a set of entries with various null / non‑null keys and values
        Set<Map.Entry<String, String>> entries = new HashSet<>();
        entries.add(new AbstractMap.SimpleEntry<>("key1", "value1"));
        entries.add(new AbstractMap.SimpleEntry<>(null, "value2"));
        entries.add(new AbstractMap.SimpleEntry<>("key3", null));
        entries.add(new AbstractMap.SimpleEntry<>(null, null));

        // Stub entrySet() to return our prepared entries
        Mockito.when(map.entrySet()).thenReturn(entries);

        // Compute the expected hash code according to the contract:
        // sum of (keyHash ^ valueHash) for each entry, where null contributes 0
        int expected = 0;
        for (Map.Entry<String, String> e : entries) {
            int keyHash = (e.getKey() == null) ? 0 : e.getKey().hashCode();
            int valueHash = (e.getValue() == null) ? 0 : e.getValue().hashCode();
            expected += keyHash ^ valueHash;
        }

        // Verify that the real hashCode implementation produces the same result
        int actual = map.hashCode();
        assertThat(actual, is(expected));
    }
}
