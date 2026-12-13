package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_putIfAbsent_18_SBTest {

    @Test
    public void testPutIfAbsent() {
        // Create a case‑insensitive map and put an initial entry
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 1);

        // Attempt to putIfAbsent with a different case – should not replace existing entry
        Integer returned = map.putIfAbsent("kEy", 2);
        assertEquals("putIfAbsent should return the existing value when the key is already present", 
                     Integer.valueOf(1), returned);
        assertEquals("Existing value should remain unchanged", Integer.valueOf(1), map.get("KEY"));

        // Now use a key that is not present – should insert and return null
        Integer absentReturn = map.putIfAbsent("NewKey", 3);
        assertNull("putIfAbsent should return null when the key was absent", absentReturn);
        assertEquals("New entry should be added with the provided value", 
                     Integer.valueOf(3), map.get("newkey"));
    }
}
