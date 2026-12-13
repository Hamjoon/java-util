package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code toString()} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_toString_27_STest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that uses a {@link ConcurrentHashMap} as the backing store.
     */
    private static final class SimpleConcurrentNullSafeMap<K, V>
            extends AbstractConcurrentNullSafeMap<K, V>
    {
        public SimpleConcurrentNullSafeMap()
        {
            super();
        }

        /**
         * {@inheritDoc}
         * <p>
         * The abstract base class requires a concrete map to delegate to.
         * Here we simply return a new {@link ConcurrentHashMap}.
         * </p>
         */
        @Override
        protected java.util.concurrent.ConcurrentMap<K, V> newMap()
        {
            return new ConcurrentHashMap<>();
        }
    }

    @Test
    public void testToString()
    {
        // Create a concrete instance of the abstract map.
        AbstractConcurrentNullSafeMap<String, String> map = new SimpleConcurrentNullSafeMap<>();

        // Populate the map with normal, null‑key and null‑value entries.
        map.put("a", "1");
        map.put(null, "nullKey");
        map.put("b", null);

        // Obtain the string representation.
        String result = map.toString();

        // Basic format checks – it should look like a normal Map string.
        assertTrue("String should start with '{' and end with '}'",
                result.startsWith("{") && result.endsWith("}"));

        // Verify that each entry appears correctly.
        assertThat(result, Matchers.containsString("a=1"));
        assertThat(result, Matchers.containsString("null=nullKey"));
        assertThat(result, Matchers.containsString("b=null"));

        // The map contains three entries, therefore exactly two commas should separate them.
        int commaCount = result.length() - result.replace(",", "").length();
        assertEquals("There should be exactly two commas separating three entries", 2, commaCount);
    }
}
