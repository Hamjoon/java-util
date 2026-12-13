package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_putIfAbsent_15_SUTest {

    @Test
    public void testPutIfAbsent() {
        // Arrange – a concrete null‑safe concurrent map
        AbstractConcurrentNullSafeMap<String, Integer> map = new ConcurrentHashMapNullSafe<>();

        // Act & Assert – first insertion returns null and stores the value
        assertNull("putIfAbsent should return null when the key is absent", map.putIfAbsent("key1", 10));
        assertEquals(Integer.valueOf(10), map.get("key1"));

        // Act & Assert – subsequent insertion with a different value returns the existing value
        Integer previous = map.putIfAbsent("key1", 20);
        assertEquals("putIfAbsent should return the existing value when the key is present", Integer.valueOf(10), previous);
        assertEquals("The value associated with the key must remain unchanged", Integer.valueOf(10), map.get("key1"));

        // Act & Assert – null values are supported
        assertNull("putIfAbsent should accept null values and return null when the key is absent", map.putIfAbsent("key2", null));
        assertTrue("The map must contain the key after inserting a null value", map.containsKey("key2"));
        assertNull("The stored value for the key must be null", map.get("key2"));

        // Act & Assert – a subsequent putIfAbsent on a key that already maps to null must not replace it
        Integer previousNull = map.putIfAbsent("key2", 30);
        assertNull("When the existing value is null, putIfAbsent must return null and not replace the entry", previousNull);
        assertNull("The value must remain null after attempting to replace it with a non‑null value", map.get("key2"));
    }
}
