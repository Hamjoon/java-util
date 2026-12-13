package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Set;
import java.util.HashSet;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@link AbstractConcurrentNullSafeMap#toString()} implementation.
 */
public class AbstractConcurrentNullSafeMap_toString_27_SBDUTest {

    /**
     * A minimal concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that uses a {@link ConcurrentHashMap} as the backing store.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        public TestMap() {
            super();
        }

        @Override
        protected java.util.concurrent.ConcurrentMap<K, V> newMap() {
            return new ConcurrentHashMap<>();
        }
    }

    @Test
    public void testToString() {
        // Arrange – create a map and populate it with a few entries
        AbstractConcurrentNullSafeMap<String, Integer> map = new TestMap<>();
        map.put("a", 1);
        map.put("b", 2);

        // Act – obtain the string representation
        String result = map.toString();

        // Assert – basic format checks
        assertThat(result, Matchers.startsWith("{"));
        assertThat(result, Matchers.endsWith("}"));

        // Remove the surrounding braces and split the remaining content
        String inner = result.substring(1, result.length() - 1).trim();
        String[] parts = inner.isEmpty() ? new String[0] : inner.split(",\\s*");

        // Build a set of the key=value strings we actually observed
        Set<String> actualPairs = new HashSet<>();
        for (String part : parts) {
            actualPairs.add(part.trim());
        }

        // Expected key=value pairs (order is not guaranteed for a concurrent map)
        Set<String> expectedPairs = new HashSet<>();
        expectedPairs.add("a=1");
        expectedPairs.add("b=2");

        assertEquals("The toString representation should contain exactly the map entries",
                     expectedPairs, actualPairs);
    }
}
