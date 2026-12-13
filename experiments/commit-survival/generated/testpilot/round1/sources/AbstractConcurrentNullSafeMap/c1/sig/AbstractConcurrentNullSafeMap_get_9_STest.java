package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#get(Object)}.
 */
public class AbstractConcurrentNullSafeMap_get_9_STest {

    @Test
    public void testGet() {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        AbstractConcurrentNullSafeMap<String, Integer> map = new AbstractConcurrentNullSafeMap<String, Integer>() {
            @Override
            protected ConcurrentMap<String, Integer> newMap() {
                return new ConcurrentHashMap<>();
            }
        };

        // 1. Getting a non‑existent key should return null.
        assertNull("Missing key should return null", map.get("missing"));

        // 2. Normal put / get works.
        map.put("present", 123);
        assertEquals("Existing key should return its value", Integer.valueOf(123), map.get("present"));

        // 3. Storing a null value is allowed – get should return null.
        map.put("nullValue", null);
        assertNull("Key associated with null value should return null", map.get("nullValue"));

        // 4. Accessing the map with a null key must throw NullPointerException
        // (the contract of AbstractConcurrentNullSafeMap does not permit null keys).
        try {
            map.get(null);
            fail("Expected NullPointerException when calling get(null)");
        } catch (NullPointerException expected) {
            // expected behaviour
        }

        // 5. Likewise, putting a null key should also throw NullPointerException.
        try {
            map.put(null, 1);
            fail("Expected NullPointerException when calling put(null, …)");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }
}
