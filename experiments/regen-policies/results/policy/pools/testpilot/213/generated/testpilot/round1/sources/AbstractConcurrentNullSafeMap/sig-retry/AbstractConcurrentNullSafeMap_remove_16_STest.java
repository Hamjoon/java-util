package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#remove(Object, Object)}.
 */
public class AbstractConcurrentNullSafeMap_remove_16_STest {

    @Test
    public void testRemove() {
        // Use a real instance of the map – no mocking required.
        AbstractConcurrentNullSafeMap<String, Integer> map = new AbstractConcurrentNullSafeMap<>();

        // -------------------------------------------------
        // 1. Key present and value matches – removal should succeed.
        // -------------------------------------------------
        map.put("a", 1);
        assertTrue("remove should return true when key/value match", map.remove("a", 1));
        assertFalse("key should no longer be present after successful removal", map.containsKey("a"));

        // -------------------------------------------------
        // 2. Key present but value does NOT match – removal must fail.
        // -------------------------------------------------
        map.put("b", 2);
        assertFalse("remove should return false when value does not match", map.remove("b", 3));
        assertTrue("key must remain when removal fails due to value mismatch", map.containsKey("b"));
        assertEquals("value must remain unchanged after failed removal", Integer.valueOf(2), map.get("b"));

        // -------------------------------------------------
        // 3. Key absent – removal must fail.
        // -------------------------------------------------
        assertFalse("remove should return false when key is absent", map.remove("c", 5));
        assertFalse("map must not contain the absent key", map.containsKey("c"));
    }
}
