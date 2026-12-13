package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code toString()} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_toString_27_SDUTest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that delegates to a {@link java.util.concurrent.ConcurrentHashMap}.
     * This is only needed for the test when the library's concrete class
     * (e.g., {@code ConcurrentNullSafeHashMap}) is not available on the
     * compilation class‑path.
     *
     * @param <K> key type
     * @param <V> value type
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        private final Map<K, V> delegate = new java.util.concurrent.ConcurrentHashMap<>();

        public TestMap() {
            super();
        }

        @Override
        protected Map<K, V> getDelegate() {
            return delegate;
        }
    }

    @Test
    public void testToString() {
        // Use the concrete implementation provided by the test helper.
        AbstractConcurrentNullSafeMap<String, Integer> map = new TestMap<>();

        // 1. Empty map should produce "{}"
        assertEquals("{}", map.toString());

        // 2. Populate the map with a few entries.
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // 3. Verify the string representation format.
        String result = map.toString();

        // It must start with '{' and end with '}'
        assertTrue("String should start with '{' and end with '}'",
                result.startsWith("{") && result.endsWith("}"));

        // Strip the surrounding braces.
        String inner = result.substring(1, result.length() - 1);

        // Split the inner part on ", " to obtain the individual key=value fragments.
        List<String> fragments = inner.isEmpty()
                ? Collections.emptyList()
                : Arrays.asList(inner.split(", "));

        // Expect exactly three fragments.
        assertEquals("There should be three key=value fragments", 3, fragments.size());

        // The fragments may appear in any order (hash‑map order is not guaranteed),
        // but each must match the expected "key=value" string.
        assertThat(fragments, Matchers.containsInAnyOrder("a=1", "b=2", "c=3"));
    }
}
