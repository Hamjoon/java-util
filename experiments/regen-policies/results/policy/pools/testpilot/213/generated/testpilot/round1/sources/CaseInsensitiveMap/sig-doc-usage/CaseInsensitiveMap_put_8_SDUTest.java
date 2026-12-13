package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_put_8_SDUTest {

    @Test
    public void testPut() {
        // ----- String keys are case‑insensitive -----
        CaseInsensitiveMap<String, Object> map = new CaseInsensitiveMap<>();

        // first insertion returns null
        Object previous = map.put("Key", "Value1");
        assertNull("First put should return null", previous);
        assertEquals("Value1", map.get("key"));
        assertEquals("Value1", map.get("KEY"));
        assertEquals(1, map.size());

        // second insertion with different case overwrites previous entry
        previous = map.put("key", "Value2");
        assertEquals("Previous value should be 'Value1'", "Value1", previous);
        assertEquals("Value2", map.get("KEY"));
        assertEquals(1, map.size());

        // ----- Mixed key types (String vs non‑String) -----
        CaseInsensitiveMap<Object, String> mixed = new CaseInsensitiveMap<>();

        // String key (case‑insensitive)
        String prevStr = mixed.put("Name", "John");
        assertNull("First string key put should return null", prevStr);
        assertEquals("John", mixed.get("name"));

        // Non‑String key (normal equality)
        prevStr = mixed.put(123, "Number");
        assertNull("First non‑String key put should return null", prevStr);
        assertEquals("Number", mixed.get(123));

        // Overwrite string key with different case
        prevStr = mixed.put("name", "Jane");
        assertEquals("Previous value for string key should be 'John'", "John", prevStr);
        assertEquals("Jane", mixed.get("NAME"));

        // Map should contain exactly two entries: one string key and one integer key
        assertEquals("Mixed map should have two entries", 2, mixed.size());
    }
}
