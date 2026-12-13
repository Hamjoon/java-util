package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_put_10_SUTest {

    @Test
    public void testPut() {
        // Use a concrete implementation of AbstractConcurrentNullSafeMap
        CompactMap<String, String> map = new CompactMap<>();

        // 1. First insertion – should return null (no previous value)
        assertNull("First put should return null", map.put("key1", "value1"));
        assertEquals("value1", map.get("key1"));

        // 2. Overwrite existing key – should return the old value
        assertEquals("value1", map.put("key1", "value2"));
        assertEquals("value2", map.get("key1"));

        // 3. Null key – the map does not accept null keys, it simply returns null
        //    and does not store the entry.
        assertNull("Putting a null key should return null", map.put(null, "someValue"));
        assertNull("Map should not contain a null key", map.get(null));
        assertFalse("Map should not report containing a null key", map.containsKey(null));

        // 4. Null value – the map does not accept null values, it simply returns null
        //    and does not store the entry.
        assertNull("Putting a null value should return null", map.put("someKey", null));
        assertNull("Map should not contain a null value for the key", map.get("someKey"));
        assertFalse("Map should not report containing the key after null value put", map.containsKey("someKey"));
    }
}
