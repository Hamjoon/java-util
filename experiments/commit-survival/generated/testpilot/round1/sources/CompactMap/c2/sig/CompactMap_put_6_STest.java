package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_put_6_STest {

    @Test
    public void testPut() {
        // Create an empty CompactMap
        CompactMap<String, Integer> map = new CompactMap<>();

        // Verify initial state
        assertEquals("Map should be empty initially", 0, map.size());

        // 1️⃣ First insertion – no previous value should be returned
        Integer previous = map.put("key1", 10);
        assertNull("First put should return null (no previous value)", previous);
        assertEquals("Value for 'key1' should be 10", Integer.valueOf(10), map.get("key1"));
        assertEquals("Map size should be 1 after first insertion", 1, map.size());

        // 2️⃣ Replace existing entry – should return the old value
        previous = map.put("key1", 20);
        assertEquals("Replacing existing key should return old value 10", Integer.valueOf(10), previous);
        assertEquals("Value for 'key1' should be updated to 20", Integer.valueOf(20), map.get("key1"));
        assertEquals("Map size should remain 1 after replacement", 1, map.size());

        // 3️⃣ Insert a second key with a null value – null is a valid value
        previous = map.put("key2", null);
        assertNull("Putting a new key with null value should return null", previous);
        assertTrue("Map should contain the new key 'key2'", map.containsKey("key2"));
        assertNull("Value for 'key2' should be null", map.get("key2"));
        assertEquals("Map size should be 2 after adding second key", 2, map.size());
    }
}
