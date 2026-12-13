package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code toString()} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_toString_27_SBDTest {

    @Test
    public void testToString() {
        // --------------------------------------------------------------------
        // 1. Verify the representation of an empty map is exactly "{}"
        // --------------------------------------------------------------------
        AbstractConcurrentNullSafeMap<String, Integer> emptyMap = new AbstractConcurrentNullSafeMap<String, Integer>() {
            private final ConcurrentHashMap<String, Integer> delegate = new ConcurrentHashMap<>();

            @Override public int size() { return delegate.size(); }
            @Override public boolean isEmpty() { return delegate.isEmpty(); }
            @Override public boolean containsKey(Object key) { return delegate.containsKey(key); }
            @Override public boolean containsValue(Object value) { return delegate.containsValue(value); }
            @Override public Integer get(Object key) { return delegate.get(key); }
            @Override public Integer put(String key, Integer value) { return delegate.put(key, value); }
            @Override public Integer remove(Object key) { return delegate.remove(key); }
            @Override public void putAll(java.util.Map<? extends String, ? extends Integer> m) { delegate.putAll(m); }
            @Override public void clear() { delegate.clear(); }
            @Override public java.util.Set<String> keySet() { return delegate.keySet(); }
            @Override public java.util.Collection<Integer> values() { return delegate.values(); }
            @Override public java.util.Set<java.util.Map.Entry<String, Integer>> entrySet() { return delegate.entrySet(); }
        };

        assertEquals("Empty map should render as {}", "{}", emptyMap.toString());

        // --------------------------------------------------------------------
        // 2. Populate the map with several entries and verify the string format.
        //    The order of entries is not guaranteed for a ConcurrentHashMap,
        //    therefore we compare the set of "key=value" tokens.
        // --------------------------------------------------------------------
        emptyMap.put("alpha", 10);
        emptyMap.put("beta", 20);
        emptyMap.put("gamma", 30);

        String result = emptyMap.toString();

        // Basic structural checks
        assertThat(result, Matchers.startsWith("{"));
        assertThat(result, Matchers.endsWith("}"));

        // Extract the inner comma‑separated tokens
        String inner = result.substring(1, result.length() - 1).trim();
        assertFalse("Result should contain entries", inner.isEmpty());

        String[] tokensArray = inner.split(",\\s*");
        Set<String> tokens = new HashSet<>(Arrays.asList(tokensArray));

        Set<String> expected = new HashSet<>(Arrays.asList(
                "alpha=10",
                "beta=20",
                "gamma=30"
        ));

        assertEquals("Map string should contain exactly the expected key=value pairs",
                expected, tokens);
    }
}
