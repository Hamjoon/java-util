package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code toString()} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_toString_27_SBDUTest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that uses a {@link ConcurrentHashMap} as the backing store.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        @Override
        protected ConcurrentHashMap<K, V> newMap() {
            return new ConcurrentHashMap<>();
        }
    }

    @Test
    public void testToString() {
        // Empty map should be represented as "{}"
        TestMap<String, Integer> map = new TestMap<>();
        assertEquals("{}", map.toString());

        // Populate the map with a few entries
        map.put("alpha", 10);
        map.put("beta", 20);
        map.put("gamma", 30);

        // Obtain the string representation
        String result = map.toString();

        // Basic format checks
        assertTrue("String should start with '{'", result.startsWith("{"));
        assertTrue("String should end with '}'", result.endsWith("}"));

        // Strip the surrounding braces and split the entries
        String inner = result.substring(1, result.length() - 1);
        String[] entries = inner.split(", ");

        // Expected key‑value pairs (order is not guaranteed for a concurrent map)
        Set<String> expected = new HashSet<>(Arrays.asList(
                "alpha=10",
                "beta=20",
                "gamma=30"
        ));

        // Convert the actual entries to a Set for order‑independent comparison
        Set<String> actual = new HashSet<>(Arrays.asList(entries));

        assertEquals("All map entries must be present in the string representation", expected, actual);
    }
}
