package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_put_10_SBUTest {

    @Test
    public void testPut() {
        // Use a concrete implementation of AbstractConcurrentNullSafeMap
        CompactMap<String, String> map = new CompactMap<>();

        // 1. put with a non‑null key/value – should return null (no previous entry)
        String prev = map.put("key1", "value1");
        assertNull("First insertion should return null", prev);
        assertEquals("value1", map.get("key1"));

        // 2. put with the same key – should return the previous value
        prev = map.put("key1", "value2");
        assertEquals("Previous value should be returned", "value1", prev);
        assertEquals("value2", map.get("key1"));

        // 3. put a null key – AbstractConcurrentNullSafeMap masks null keys internally
        prev = map.put(null, "nullKeyValue");
        assertNull("First insertion of null key should return null", prev);
        assertEquals("nullKeyValue", map.get(null));

        // 4. replace the null key – should return the previous value
        prev = map.put(null, "newNullKeyValue");
        assertEquals("Previous value for null key should be returned", "nullKeyValue", prev);
        assertEquals("newNullKeyValue", map.get(null));

        // 5. put a null value – should be stored and retrieved as null
        prev = map.put("keyWithNullValue", null);
        assertNull("First insertion with null value should return null", prev);
        assertNull("Value retrieved should be null", map.get("keyWithNullValue"));

        // 6. replace the null value – should return null (previous value was null)
        prev = map.put("keyWithNullValue", "nowNotNull");
        assertNull("Previous value was null, so put should return null", prev);
        assertEquals("nowNotNull", map.get("keyWithNullValue"));
    }
}
