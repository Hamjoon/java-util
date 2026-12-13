package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_replace_21_SUTest {

    @Test
    public void testReplace() {
        // Create a case‑insensitive map and populate it with a known entry
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 1);

        // Replace using a differently‑cased key – should succeed and return the old value
        Integer oldValue = map.replace("kEy", 2);
        assertEquals("replace should return the previous value", Integer.valueOf(1), oldValue);
        assertEquals("value should be updated to the new one", Integer.valueOf(2), map.get("KEY"));

        // Replace a key that does not exist – should return null and not create a new entry
        Integer missingOld = map.replace("nonexistent", 99);
        assertNull("replace on missing key should return null", missingOld);
        assertFalse("map should not contain the missing key after replace", map.containsKey("nonexistent"));

        // Replace with a null value – should replace the existing entry with null
        Integer previous = map.replace("KEY", null);
        assertEquals("previous value before null replace should be 2", Integer.valueOf(2), previous);
        assertTrue("map should contain the key after null replace", map.containsKey("key"));
        assertNull("value should now be null", map.get("KeY"));
    }
}
