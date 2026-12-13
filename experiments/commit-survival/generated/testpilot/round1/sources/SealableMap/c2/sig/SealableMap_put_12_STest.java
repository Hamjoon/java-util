package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SealableMap_put_12_STest {

    @Test
    public void testPut() {
        // Create a fresh SealableMap and verify normal put behavior
        SealableMap<String, Integer> map = new SealableMap<>();

        // First insertion should return null (no previous value)
        assertNull("First put should return null", map.put("key1", 10));
        assertEquals("Value should be stored", Integer.valueOf(10), map.get("key1"));

        // Inserting a second key
        assertNull("Second distinct key put should return null", map.put("key2", 20));
        assertEquals("Second value should be stored", Integer.valueOf(20), map.get("key2"));

        // Updating an existing key should return the old value
        Integer old = map.put("key1", 30);
        assertEquals("Updating existing key should return previous value", Integer.valueOf(10), old);
        assertEquals("Value should be updated", Integer.valueOf(30), map.get("key1"));

        // Seal the map and verify that further modifications are prohibited
        map.seal();

        try {
            map.put("key3", 40);
            fail("Expected IllegalStateException when putting into a sealed map");
        } catch (IllegalStateException e) {
            // Expected exception – verify the message contains indication of sealing (optional)
            assertThat(e.getMessage(), Matchers.containsString("sealed"));
        }

        // Ensure the map content remains unchanged after the failed put
        assertFalse("Sealed map should not contain the new key", map.containsKey("key3"));
        assertEquals("Existing key should retain its value", Integer.valueOf(30), map.get("key1"));
    }
}
