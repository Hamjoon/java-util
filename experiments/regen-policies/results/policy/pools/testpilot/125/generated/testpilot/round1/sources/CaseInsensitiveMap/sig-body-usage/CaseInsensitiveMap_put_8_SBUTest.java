package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class CaseInsensitiveMap_put_8_SBUTest {

    @Test
    public void testPut() {
        // ----- String keys are case‑insensitive -----
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>();
        // first insertion
        ciMap.put("Key", "Value1");
        assertEquals("Value1", ciMap.get("key"));
        assertEquals("Value1", ciMap.get("KEY"));
        assertEquals(1, ciMap.size());

        // overwrite with a different case – should replace the previous entry
        ciMap.put("kEy", "Value2");
        assertEquals("Value2", ciMap.get("Key"));
        assertEquals("Value2", ciMap.get("KEY"));
        assertEquals(1, ciMap.size());

        // ----- Mixed key types: String keys are case‑insensitive, others are not -----
        CaseInsensitiveMap<Object, String> mixedMap = new CaseInsensitiveMap<>();
        mixedMap.put("Name", "John");          // String key – case‑insensitive
        mixedMap.put(123, "Number");           // Integer key – normal comparison
        mixedMap.put("name", "Jane");          // Overwrites the previous "Name" entry

        // String key lookup is case‑insensitive
        assertEquals("Jane", mixedMap.get("NAME"));
        assertEquals("Jane", mixedMap.get("NaMe"));
        // Non‑String key is unaffected by case handling
        assertEquals("Number", mixedMap.get(123));
        // Map should contain exactly two entries (one string key, one integer key)
        assertEquals(2, mixedMap.size());

        // Verify containsKey works consistently
        assertTrue(mixedMap.containsKey("NaMe"));
        assertTrue(mixedMap.containsKey(123));
        assertFalse(mixedMap.containsKey("unknown"));
    }
}
