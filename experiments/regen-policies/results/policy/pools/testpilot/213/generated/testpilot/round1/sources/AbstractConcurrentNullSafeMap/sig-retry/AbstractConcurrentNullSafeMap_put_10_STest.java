package com.cedarsoftware.util;

import org.junit.Test;

import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_put_10_STest {

    @Test
    public void testPut() {
        // Create a concrete instance of the abstract map using a real ConcurrentMap as the backing store
        AbstractConcurrentNullSafeMap<String, Integer> map =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<String, Integer>()) {};

        // 1. Normal put – first insertion should return null and store the value
        Integer previous = map.put("key1", 10);
        assertNull("First insertion should return null", previous);
        assertEquals("Map should contain the inserted value", Integer.valueOf(10), map.get("key1"));

        // 2. Replace existing entry – should return the old value and update the mapping
        previous = map.put("key1", 20);
        assertEquals("Replacing should return the previous value", Integer.valueOf(10), previous);
        assertEquals("Map should contain the new value after replacement", Integer.valueOf(20), map.get("key1"));

        // 3. Null key – should throw NullPointerException
        try {
            map.put(null, 30);
            fail("Expected NullPointerException when key is null");
        } catch (NullPointerException expected) {
            // expected exception
        }

        // 4. Null value – should also throw NullPointerException
        try {
            map.put("key2", null);
            fail("Expected NullPointerException when value is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
