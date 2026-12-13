package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_put_8_SUTest {

    @Test
    public void testPut() {
        // ----- String‑key, case‑insensitive behavior -----
        CaseInsensitiveMap<String, Object> map = new CaseInsensitiveMap<>();

        // first insertion returns null
        Object firstPrev = map.put("Key", "Value1");
        assertNull("First put should return null", firstPrev);
        assertEquals("Value1", map.get("key"));
        assertEquals("Value1", map.get("KEY"));
        assertEquals(1, map.size());

        // second insertion with different case overwrites previous entry
        Object secondPrev = map.put("kEy", "Value2");
        assertEquals("Previous value should be 'Value1'", "Value1", secondPrev);
        assertEquals("Value2", map.get("KEY"));
        assertEquals(1, map.size()); // size unchanged because of overwrite

        // ----- Mixed key types: String keys are case‑insensitive, others are normal -----
        CaseInsensitiveMap<Object, String> mixed = new CaseInsensitiveMap<>();

        // String key
        String prevString = mixed.put("Name", "John");
        assertNull(prevString);
        assertEquals("John", mixed.get("name"));
        assertEquals("John", mixed.get("NAME"));

        // Non‑String key (Integer) – normal equality
        String prevInt = mixed.put(123, "Number");
        assertNull(prevInt);
        assertEquals("Number", mixed.get(123));

        // Overwrite string key with different case
        String prevOverwrite = mixed.put("NAME", "Jane");
        assertEquals("John", prevOverwrite);
        assertEquals("Jane", mixed.get("name"));
        assertEquals("Number", mixed.get(123));

        // Verify size: two distinct logical keys (String and Integer)
        assertEquals(2, mixed.size());
    }
}
