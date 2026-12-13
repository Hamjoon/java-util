package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_put_6_SBTest {

    @Test
    public void testPut() {
        // Create an empty CompactMap
        CompactMap<String, String> map = new CompactMap<>();

        // 1. Put first entry – should return null (empty map case)
        assertNull("First put should return null", map.put("a", "1"));
        assertEquals("Value for key 'a' should be '1'", "1", map.get("a"));
        assertEquals("Map size should be 1 after first put", 1, map.size());

        // 2. Overwrite existing key – should return the previous value
        assertEquals("Overwriting key 'a' should return old value '1'",
                "1", map.put("a", "2"));
        assertEquals("Value for key 'a' should now be '2'", "2", map.get("a"));
        assertEquals("Map size should remain 1 after overwrite", 1, map.size());

        // 3. Add a second entry – triggers the Object[] (compact) representation
        assertNull("Putting a second distinct key should return null", map.put("b", "3"));
        assertEquals("Value for key 'b' should be '3'", "3", map.get("b"));
        assertEquals("Map size should be 2 after adding second key", 2, map.size());

        // 4. Overwrite a key that is stored in the compact array – should return old value
        assertEquals("Overwriting key 'a' in compact array should return old value '2'",
                "2", map.put("a", "4"));
        assertEquals("Value for key 'a' should now be '4'", "4", map.get("a"));
        assertEquals("Map size should stay 2 after overwrite in compact array", 2, map.size());
    }
}
