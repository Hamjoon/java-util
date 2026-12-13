package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_replace_21_SDUTest {

    @Test
    public void testReplace() {
        // Create a case‑insensitive map and populate it with a known entry
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Foo", 1);               // original entry, key in mixed case

        // Replace using a different case for the key – should succeed because the map is case‑insensitive
        Integer previous = map.replace("foo", 2);
        assertEquals("replace should return the previous value", Integer.valueOf(1), previous);
        assertEquals("value should be updated for the key (any case)", Integer.valueOf(2), map.get("FOO"));

        // Attempt to replace a key that is not present – should return null and leave the map unchanged
        Integer missing = map.replace("Bar", 3);
        assertNull("replace on a missing key should return null", missing);
        assertNull("missing key should still be absent", map.get("Bar"));

        // Verify that the original key is still present and unchanged aside from the value update
        assertTrue("original key should still be present (case‑insensitive)", map.containsKey("fOo"));
        assertEquals("final value for original key should be the new one", Integer.valueOf(2), map.get("Foo"));
    }
}
