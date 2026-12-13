package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests the {@code putIfAbsent(K,V)} method of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_putIfAbsent_15_STest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that uses a {@link ConcurrentHashMap} as the backing store.
     */
    private static class SimpleMap extends AbstractConcurrentNullSafeMap<String, String> {
        @Override
        protected ConcurrentMap<String, String> newMap() {
            return new ConcurrentHashMap<>();
        }
    }

    @Test
    public void testPutIfAbsent() {
        SimpleMap map = new SimpleMap();

        // 1. Key is absent – should return null and store the value.
        assertNull("First putIfAbsent should return null for a missing key", map.putIfAbsent("key1", "value1"));
        assertEquals("Value should be stored after first putIfAbsent", "value1", map.get("key1"));
        assertEquals("Map size should be 1 after first insertion", 1, map.size());

        // 2. Same key present – should return the existing value and NOT replace it.
        String returned = map.putIfAbsent("key1", "newValue");
        assertEquals("Second putIfAbsent should return the existing value", "value1", returned);
        assertEquals("Existing value must remain unchanged", "value1", map.get("key1"));
        assertEquals("Map size must stay unchanged", 1, map.size());

        // 3. Different key – behaves like a normal putIfAbsent.
        assertNull("putIfAbsent with a new key should return null", map.putIfAbsent("key2", "value2"));
        assertEquals("New key should be added", "value2", map.get("key2"));
        assertEquals("Map size should now be 2", 2, map.size());
    }
}
