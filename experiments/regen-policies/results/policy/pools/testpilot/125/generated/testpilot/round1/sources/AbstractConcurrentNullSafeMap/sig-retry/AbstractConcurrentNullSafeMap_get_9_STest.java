package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#get(Object)}.
 */
public class AbstractConcurrentNullSafeMap_get_9_STest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that delegates to a {@link ConcurrentHashMap}. This allows us to test
     * the behaviour of the abstract class without needing the full library
     * implementation.
     */
    private static class SimpleMap extends AbstractConcurrentNullSafeMap<String, Integer> {
        private final ConcurrentMap<String, Integer> delegate = new ConcurrentHashMap<>();

        public SimpleMap() {
            super(delegate);
        }

        @Override
        protected ConcurrentMap<String, Integer> getDelegate() {
            return delegate;
        }
    }

    @Test
    public void testGet() {
        SimpleMap map = new SimpleMap();

        // 1. Getting a missing key should return null.
        assertNull("Missing key should return null", map.get("missing"));

        // 2. Getting a null key should also return null (null‑safe behaviour).
        assertNull("Null key should return null", map.get(null));

        // 3. After putting a value, get should return the stored value.
        map.put("key", 42);
        assertEquals("Stored value should be returned", Integer.valueOf(42), map.get("key"));

        // 4. Ensure the map size reflects only the inserted entry.
        assertEquals("Map should contain exactly one entry", 1, map.size());
    }
}
