package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_replace_21_SBDUTest {

    @Test
    public void testReplace() {
        // Create a CaseInsensitiveMap and populate it with a mixed‑case key
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("TeStKey", 10);

        // Verify the original mapping is present (case‑insensitive get)
        assertEquals(Integer.valueOf(10), map.get("testkey"));
        assertEquals(Integer.valueOf(10), map.get("TESTKEY"));

        // Replace using a different case for the key
        Integer oldValue = map.replace("tEsTkEy", 20);

        // The replace method should return the previous value
        assertEquals(Integer.valueOf(10), oldValue);

        // The new value must be stored and retrievable with any case
        assertEquals(Integer.valueOf(20), map.get("TESTKEY"));
        assertEquals(Integer.valueOf(20), map.get("testkey"));
        assertEquals(Integer.valueOf(20), map.get("TeStKeY"));

        // Replacing a key that does not exist should return null and not add a new entry
        Integer missingOld = map.replace("nonexistent", 99);
        assertNull(missingOld);
        assertFalse(map.containsKey("nonexistent"));

        // Replace with a null value (allowed by the map) and verify behavior
        Integer previous = map.replace("TESTKEY", null);
        assertEquals(Integer.valueOf(20), previous);
        assertTrue(map.containsKey("testkey"));
        assertNull(map.get("testkey"));
    }
}
