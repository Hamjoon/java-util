package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_put_8_STest {

    @Test
    public void testPut() {
        // Create an empty case‑insensitive map
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();

        // First insertion – should return null (no previous value)
        String previous = map.put("Key", "value1");
        assertNull("First put should return null", previous);
        assertEquals("value1", map.get("key"));
        assertEquals(1, map.size());

        // Insert with a different case – should replace the existing entry
        previous = map.put("kEy", "value2");
        assertEquals("value1", previous);
        assertEquals("value2", map.get("KEY"));
        assertEquals(1, map.size());

        // Insert a completely new key – should not affect existing entry
        previous = map.put("Another", "value3");
        assertNull(previous);
        assertEquals("value3", map.get("another"));
        assertEquals(2, map.size());
    }
}
