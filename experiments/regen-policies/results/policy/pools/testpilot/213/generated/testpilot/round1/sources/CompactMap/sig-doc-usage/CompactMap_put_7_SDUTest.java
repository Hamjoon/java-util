package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_put_7_SDUTest {

    @Test
    public void testPut() {
        // Create an empty CompactMap
        CompactMap<String, Integer> map = new CompactMap<>();

        // 1. Insert a new key – should return null and store the value
        Integer previous = map.put("key1", 10);
        assertNull("First insertion must return null", previous);
        assertEquals("Value associated with 'key1' should be 10", Integer.valueOf(10), map.get("key1"));
        assertEquals("Map size should be 1 after first insertion", 1, map.size());

        // 2. Insert the same key with a different value – should return the old value
        previous = map.put("key1", 20);
        assertEquals("Replacing existing key must return previous value", Integer.valueOf(10), previous);
        assertEquals("Value associated with 'key1' should be updated to 20", Integer.valueOf(20), map.get("key1"));
        assertEquals("Map size must remain 1 after replacement", 1, map.size());

        // 3. Insert a second distinct key – should behave like a normal put
        previous = map.put("key2", 30);
        assertNull("Insertion of a new key must return null", previous);
        assertEquals("Value associated with 'key2' should be 30", Integer.valueOf(30), map.get("key2"));
        assertEquals("Map size should be 2 after adding a second key", 2, map.size());
    }
}
