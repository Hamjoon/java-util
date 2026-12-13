package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_remove_16_STest {

    @Test
    public void testRemove() {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        // The abstract class supplies a default constructor that creates an internal
        // ConcurrentHashMap, so we can use it directly.
        AbstractConcurrentNullSafeMap<String, String> map = new AbstractConcurrentNullSafeMap<String, String>() {
            // No additional behaviour required – the abstract class already supplies
            // the necessary map implementation.
        };

        // 1. Normal removal when key/value match.
        map.put("key1", "value1");
        assertTrue("remove should succeed when key and value match", map.remove("key1", "value1"));
        assertFalse("key should no longer be present after successful removal", map.containsKey("key1"));

        // 2. Removal should fail when the value does not match.
        map.put("key2", "value2");
        assertFalse("remove must fail when the supplied value does not match the stored value",
                map.remove("key2", "different"));
        assertTrue("key must still be present after a failed remove", map.containsKey("key2"));
        assertEquals("value must be unchanged after a failed remove", "value2", map.get("key2"));

        // 3. Removal of a non‑existent key must return false.
        assertFalse("remove must return false for a key that is not present", map.remove("absent", "any"));

        // 4. Null‑key handling – the map is null‑safe, so null keys are allowed.
        map.put(null, "nullKeyValue");
        assertTrue("remove should succeed for a null key with matching value", map.remove(null, "nullKeyValue"));
        assertFalse("null key must be gone after successful removal", map.containsKey(null));

        // 5. Null‑value handling – null values are also allowed.
        map.put("nullValueKey", null);
        assertTrue("remove should succeed for a key with a null value", map.remove("nullValueKey", null));
        assertFalse("key with null value must be gone after successful removal", map.containsKey("nullValueKey"));
    }
}
