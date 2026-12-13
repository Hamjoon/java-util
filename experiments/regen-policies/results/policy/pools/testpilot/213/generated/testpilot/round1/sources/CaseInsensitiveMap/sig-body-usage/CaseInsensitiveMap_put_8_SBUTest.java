package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_put_8_SBUTest {

    @Test
    public void testPut() {
        // ----- Test case‑insensitive behavior for String keys -----
        CaseInsensitiveMap<String, Object> map = new CaseInsensitiveMap<>();

        // first insertion returns null (no previous value)
        Object previous = map.put("Key", "Value1");
        assertNull("First put should return null", previous);
        assertEquals("Value1", map.get("key"));
        assertEquals("Value1", map.get("KEY"));

        // inserting the same logical key with different case overwrites the value
        previous = map.put("kEy", "Value2");
        assertEquals("Previous value should be 'Value1'", "Value1", previous);
        assertEquals("Value2", map.get("KEY"));
        assertEquals(1, map.size());

        // ----- Test mixed key types (String vs non‑String) -----
        CaseInsensitiveMap<Object, String> mixed = new CaseInsensitiveMap<>();

        // String key is case‑insensitive
        String prevStr = mixed.put("Name", "John");
        assertNull("First put for 'Name' should return null", prevStr);
        // Non‑String key (Integer) uses normal equality
        String prevInt = mixed.put(123, "Number");
        assertNull("First put for integer key should return null", prevInt);

        // Overwrite the String key using a different case
        prevStr = mixed.put("name", "Jane");
        assertEquals("Previous value for 'Name' should be 'John'", "John", prevStr);
        assertEquals("Jane", mixed.get("NAME"));
        // Integer key remains unchanged
        assertEquals("Number", mixed.get(123));

        // Verify total number of distinct logical keys
        assertEquals("Map should contain exactly two logical entries", 2, mixed.size());
    }
}
