package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests the {@code remove(Object key, Object value)} method of
 * {@link AbstractConcurrentNullSafeMap}. The test uses a minimal concrete
 * subclass that delegates to a {@link ConcurrentHashMap}. The assertions
 * verify the contract:
 * <ul>
 *   <li>removes the entry only when the current value matches the supplied value</li>
 *   <li>returns {@code true} on a successful removal and {@code false} otherwise</li>
 *   <li>handles {@code null} arguments safely (no NPE, returns {@code false})</li>
 * </ul>
 */
public class AbstractConcurrentNullSafeMap_remove_16_STest {

    /** Minimal concrete implementation of the abstract class for testing. */
    private static final class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        private final ConcurrentMap<K, V> delegate = new ConcurrentHashMap<>();

        @Override
        protected ConcurrentMap<K, V> getDelegate() {
            return delegate;
        }
    }

    @Test
    public void testRemove() {
        TestMap<String, String> map = new TestMap<>();

        // 1. Normal removal when key/value match
        map.put("key1", "value1");
        assertTrue("remove should succeed when key/value match", map.remove("key1", "value1"));
        assertFalse("map should no longer contain the removed key", map.containsKey("key1"));

        // 2. Removal fails when key is absent
        assertFalse("remove should return false when key is absent", map.remove("key1", "value1"));

        // 3. Removal fails when value does not match
        map.put("key2", "value2");
        assertFalse("remove should return false when supplied value does not match", map.remove("key2", "different"));
        assertTrue("key should still be present after failed removal", map.containsKey("key2"));
        assertEquals("value should be unchanged after failed removal", "value2", map.get("key2"));

        // 4. Null arguments are handled safely (no exception, returns false)
        assertFalse("remove with null key should return false", map.remove(null, "value2"));
        assertFalse("remove with null value should return false", map.remove("key2", null));
        assertFalse("remove with both arguments null should return false", map.remove(null, null));
        // map state unchanged
        assertTrue("key2 should still be present after null‑argument attempts", map.containsKey("key2"));
        assertEquals("value2 should still be associated with key2", "value2", map.get("key2"));
    }
}
