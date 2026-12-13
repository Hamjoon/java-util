package com.cedarsoftware.util;

// Use this package and copy the imports your test needs.
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Test the {@code isEmpty()} implementation of {@link AbstractConcurrentNullSafeMap}
 * using a simple concrete subclass defined inside the test.
 */
public class AbstractConcurrentNullSafeMap_isEmpty_6_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that supplies an underlying {@link ConcurrentHashMap}.
     */
    private static class SimpleConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        public SimpleConcurrentNullSafeMap() {
            super();
        }

        /**
         * Provides the backing map used by the abstract class.
         * The exact return type required by the abstract class is {@code Map},
         * but returning a {@code ConcurrentHashMap} (which implements {@code Map})
         * satisfies the contract.
         */
        @Override
        protected Map<K, V> newMap() {
            return new ConcurrentHashMap<>();
        }
    }

    @Test
    public void testIsEmpty() {
        // Use the concrete subclass defined above.
        SimpleConcurrentNullSafeMap<String, Integer> map = new SimpleConcurrentNullSafeMap<>();

        // freshly created map must be empty
        assertTrue("A newly created map should be empty", map.isEmpty());

        // after adding an entry the map must report non‑empty
        map.put("one", 1);
        assertFalse("Map with one entry should not be empty", map.isEmpty());

        // removing the entry restores the empty state
        map.remove("one");
        assertTrue("Map should be empty after removing the only entry", map.isEmpty());
    }
}
