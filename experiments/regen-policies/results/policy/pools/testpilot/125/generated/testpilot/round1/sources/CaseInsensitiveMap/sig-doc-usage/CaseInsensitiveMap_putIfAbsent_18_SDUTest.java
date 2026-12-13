package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_putIfAbsent_18_SDUTest {

    @Test
    public void testPutIfAbsent() {
        // Create a case‑insensitive map
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();

        // 1. Normal putIfAbsent – key absent
        Integer firstResult = map.putIfAbsent("Key", 1);
        assertNull("putIfAbsent should return null when the key is absent", firstResult);
        assertEquals("Value should be stored and retrievable case‑insensitively",
                Integer.valueOf(1), map.get("key"));
        assertEquals("Value should be stored and retrievable with original case",
                Integer.valueOf(1), map.get("Key"));

        // 2. putIfAbsent with a different case – key already present
        Integer secondResult = map.putIfAbsent("kEy", 2);
        assertEquals("putIfAbsent should return the existing value when the key is present",
                Integer.valueOf(1), secondResult);
        assertEquals("Existing value must not be overwritten",
                Integer.valueOf(1), map.get("KEY"));

        // 3. putIfAbsent with a null value – key absent
        Integer nullResult = map.putIfAbsent("another", null);
        assertNull("putIfAbsent should return null when inserting a null value for a new key",
                nullResult);
        assertTrue("Map must contain the key (case‑insensitive) after inserting null",
                map.containsKey("ANOTHER"));
        assertNull("Stored value should be null", map.get("another"));

        // 4. putIfAbsent when the key maps to null – should replace with new value
        Integer replaceResult = map.putIfAbsent("ANOTHER", 5);
        assertNull("When the existing mapping is null, putIfAbsent should behave as if absent and return null",
                replaceResult);
        assertEquals("Value should be replaced with the new non‑null value",
                Integer.valueOf(5), map.get("another"));
    }
}
