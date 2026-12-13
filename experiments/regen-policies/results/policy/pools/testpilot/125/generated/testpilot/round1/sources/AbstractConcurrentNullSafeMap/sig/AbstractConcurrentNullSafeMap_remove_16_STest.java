package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code remove(Object, Object)} method of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_remove_16_STest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that uses a {@link ConcurrentHashMap} as the backing store.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        @Override
        protected java.util.concurrent.ConcurrentMap<K, V> createMap() {
            return new ConcurrentHashMap<>();
        }
    }

    @Test
    public void testRemove() {
        TestMap<String, String> map = new TestMap<>();

        // Normal removal – key/value pair present
        map.put("key1", "value1");
        assertTrue("remove should succeed when key/value match", map.remove("key1", "value1"));
        assertFalse("key should no longer be present after successful removal", map.containsKey("key1"));

        // Removal fails when key is absent
        assertFalse("remove should fail when key is absent", map.remove("key1", "value1"));

        // Removal fails when value does not match
        map.put("key2", "value2");
        assertFalse("remove should fail when value does not match", map.remove("key2", "different"));
        assertTrue("key should still be present after failed removal", map.containsKey("key2"));

        // Null‑key handling – map should treat null keys safely
        map.put(null, "nullValue");
        assertTrue("remove should succeed for a null key with matching value", map.remove(null, "nullValue"));
        assertFalse("null key should no longer be present after removal", map.containsKey(null));

        // Null‑value handling – map should treat null values safely
        map.put("nullValKey", null);
        assertTrue("remove should succeed for a key with null value", map.remove("nullValKey", null));
        assertFalse("key with null value should no longer be present after removal", map.containsKey("nullValKey"));
    }
}
