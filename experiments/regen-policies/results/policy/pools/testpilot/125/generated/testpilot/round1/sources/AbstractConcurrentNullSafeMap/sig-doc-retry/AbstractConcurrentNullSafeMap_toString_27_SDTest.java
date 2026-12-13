package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code toString()} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_toString_27_SDTest {

    /**
     * A minimal concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that delegates to a standard {@link java.util.concurrent.ConcurrentHashMap}.
     * This class exists solely for the purpose of exercising the {@code toString()}
     * implementation defined in the abstract base class.
     */
    private static class TestConcurrentNullSafeMap<K, V>
            extends AbstractConcurrentNullSafeMap<K, V>
    {
        private final java.util.concurrent.ConcurrentMap<K, V> delegate;

        TestConcurrentNullSafeMap()
        {
            // Initialise the underlying map that the abstract class will use.
            this.delegate = new java.util.concurrent.ConcurrentHashMap<>();
        }

        @Override
        protected java.util.concurrent.ConcurrentMap<K, V> getDelegate()
        {
            return delegate;
        }
    }

    @Test
    public void testToString()
    {
        // Arrange – create a concrete null‑safe concurrent map and populate it.
        TestConcurrentNullSafeMap<String, Integer> map = new TestConcurrentNullSafeMap<>();
        map.put("alpha", 1);
        map.put("beta", 2);

        // Act – obtain the string representation.
        String result = map.toString();

        // Assert – the representation must be enclosed in braces,
        // contain each key‑value pair, and separate entries with ", ".
        assertThat(result, Matchers.allOf(
                Matchers.startsWith("{"),
                Matchers.endsWith("}"),
                Matchers.containsString("alpha=1"),
                Matchers.containsString("beta=2"),
                Matchers.containsString(", ")
        ));
    }
}
