package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_putIfAbsent_15_SUTest {

    @Test
    public void testPutIfAbsent() {
        // Concrete implementation that supports null values.
        AbstractConcurrentNullSafeMap<String, Integer> map = new ConcurrentHashMapNullSafe<>();

        // 1. When the key is absent, putIfAbsent should return null and store the value.
        assertNull("First insertion should return null", map.putIfAbsent("key1", 10));
        assertEquals("Value should be stored", Integer.valueOf(10), map.get("key1"));

        // 2. When the key is already present, putIfAbsent must return the existing value
        //    and must not replace it.
        assertEquals("Existing value should be returned", Integer.valueOf(10), map.putIfAbsent("key1", 20));
        assertEquals("Stored value must remain unchanged", Integer.valueOf(10), map.get("key1"));

        // 3. Null values are allowed: inserting a null should behave like a normal value.
        assertNull("Inserting null for a new key should return null", map.putIfAbsent("key2", null));
        assertTrue("Map must contain the key after inserting null", map.containsKey("key2"));
        assertNull("Stored value must be null", map.get("key2"));

        // 4. Subsequent putIfAbsent on a key that already maps to null must not replace it.
        assertNull("Existing null value must be returned", map.putIfAbsent("key2", 30));
        assertNull("Value must remain null after attempted replacement", map.get("key2"));
    }
}
