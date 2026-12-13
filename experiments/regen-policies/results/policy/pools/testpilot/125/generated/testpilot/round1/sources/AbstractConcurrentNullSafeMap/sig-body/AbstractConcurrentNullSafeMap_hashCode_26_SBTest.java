package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.AbstractMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@code hashCode()} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_hashCode_26_SBTest {

    @Test
    public void testHashCode() {
        // Create a mock of the abstract class that calls real methods.
        @SuppressWarnings("unchecked")
        AbstractConcurrentNullSafeMap<String, Integer> map =
                Mockito.mock(AbstractConcurrentNullSafeMap.class, Mockito.CALLS_REAL_METHODS);

        // Prepare a set of entries, including null key and null value.
        Set<Map.Entry<String, Integer>> entries = new HashSet<>();
        entries.add(new AbstractMap.SimpleEntry<>("one", 1));
        entries.add(new AbstractMap.SimpleEntry<>("two", 2));
        entries.add(new AbstractMap.SimpleEntry<>(null, 3));          // null key
        entries.add(new AbstractMap.SimpleEntry<>("four", null));   // null value
        entries.add(new AbstractMap.SimpleEntry<>(null, null));     // both null

        // Stub entrySet() to return our prepared entries.
        Mockito.when(map.entrySet()).thenReturn(entries);

        // Compute expected hash code according to the implementation:
        // h += (key == null ? 0 : key.hashCode()) ^ (value == null ? 0 : value.hashCode())
        int expected = 0;
        for (Map.Entry<String, Integer> e : entries) {
            int keyHash = (e.getKey() == null) ? 0 : e.getKey().hashCode();
            int valueHash = (e.getValue() == null) ? 0 : e.getValue().hashCode();
            expected += keyHash ^ valueHash;
        }

        // Verify that the real hashCode() method produces the same result.
        assertEquals("hashCode() should sum keyHash ^ valueHash for all entries", expected, map.hashCode());
    }
}
