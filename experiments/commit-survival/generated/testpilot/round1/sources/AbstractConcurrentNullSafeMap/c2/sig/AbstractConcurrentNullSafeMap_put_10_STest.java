package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_put_10_STest {

    @Test
    public void testPut() {
        // Create a concrete instance of the abstract map using an anonymous subclass
        AbstractConcurrentNullSafeMap<String, Integer> map = new AbstractConcurrentNullSafeMap<String, Integer>() {};

        // 1. Normal put – first insertion should return null and store the value
        Integer previous = map.put("key1", 10);
        assertNull("First insertion should return null", previous);
        assertEquals("Value should be stored", Integer.valueOf(10), map.get("key1"));

        // 2. Overwrite existing key – should return the old value and replace it
        previous = map.put("key1", 20);
        assertEquals("Overwrite should return previous value", Integer.valueOf(10), previous);
        assertEquals("New value should replace old one", Integer.valueOf(20), map.get("key1"));

        // 3. Null key – should throw NullPointerException
        try {
            map.put(null, 30);
            fail("Expected NullPointerException when key is null");
        } catch (NullPointerException expected) {
            // expected behavior
        }

        // 4. Null value – should also throw NullPointerException
        try {
            map.put("key2", null);
            fail("Expected NullPointerException when value is null");
        } catch (NullPointerException expected) {
            // expected behavior
        }
    }
}
