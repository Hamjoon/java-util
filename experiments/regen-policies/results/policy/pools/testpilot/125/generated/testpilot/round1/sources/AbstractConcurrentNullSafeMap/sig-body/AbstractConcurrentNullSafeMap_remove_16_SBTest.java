package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#remove(Object, Object)}.
 */
public class AbstractConcurrentNullSafeMap_remove_16_SBTest {

    /**
     * A minimal concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that delegates to a {@link ConcurrentHashMap}.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        public TestMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    @Test
    public void testRemove() {
        TestMap<String, String> map = new TestMap<>();

        // 1. Normal removal – matching key/value
        map.put("key1", "value1");
        assertTrue("remove should succeed when key and value match", map.remove("key1", "value1"));
        assertFalse("key should no longer be present after successful removal", map.containsKey("key1"));

        // 2. Removal of a non‑existent entry – should return false
        assertFalse("remove should return false when key is absent", map.remove("key1", "value1"));

        // 3. Removal with mismatched value – should not remove
        map.put("key2", "value2");
        assertFalse("remove should return false when value does not match", map.remove("key2", "wrongValue"));
        assertTrue("entry must remain when value does not match", map.containsKey("key2"));
        assertEquals("value must remain unchanged", "value2", map.get("key2"));

        // 4. Null key and null value handling
        map.put(null, null);
        assertTrue("remove must succeed for null key and null value", map.remove(null, null));
        assertFalse("null key should be gone after removal", map.containsKey(null));

        // 5. Null key with non‑null value
        map.put(null, "notNull");
        assertFalse("remove should fail when value does not match for null key", map.remove(null, null));
        assertTrue("null key must still be present after failed removal", map.containsKey(null));
        assertEquals("value for null key must be unchanged", "notNull", map.get(null));

        // 6. Non‑null key with null value
        map.put("notNullKey", null);
        assertFalse("remove should fail when value does not match for non‑null key", map.remove("notNullKey", "something"));
        assertTrue("key must still be present after failed removal", map.containsKey("notNullKey"));
        assertNull("value for key must still be null", map.get("notNullKey"));
        assertTrue("remove must succeed when both key and null value match", map.remove("notNullKey", null));
        assertFalse("key must be gone after successful removal", map.containsKey("notNullKey"));
    }
}
