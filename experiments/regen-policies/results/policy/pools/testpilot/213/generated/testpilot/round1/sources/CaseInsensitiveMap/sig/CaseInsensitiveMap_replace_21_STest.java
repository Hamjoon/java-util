package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_replace_21_STest {

    @Test
    public void testReplace() {
        // Create a case‑insensitive map and populate it with a single entry.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 1);

        // Replace using a different case for the key – should succeed.
        Integer previous = map.replace("kEy", 2);
        assertEquals("replace should return the previous value", Integer.valueOf(1), previous);
        assertEquals("value should be updated to the new one", Integer.valueOf(2), map.get("KEY"));

        // Attempt to replace a key that does not exist – should return null and not add the entry.
        Integer missingPrev = map.replace("NonExisting", 99);
        assertNull("replace on a missing key should return null", missingPrev);
        assertFalse("map should not contain the missing key after replace", map.containsKey("NonExisting"));
        assertEquals("size should remain unchanged after failed replace", 1, map.size());
    }
}
