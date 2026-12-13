package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_putIfAbsent_18_SDTest {

    @Test
    public void testPutIfAbsent() {
        // Create a case‑insensitive map and add an entry with mixed case key
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Key", "value1");

        // Attempt to put a new value with a key that differs only by case
        String returned = map.putIfAbsent("kEy", "value2");

        // putIfAbsent should return the existing value and NOT replace it
        assertEquals("value1", returned);
        assertEquals("value1", map.get("KEY")); // any case should retrieve original value
        assertEquals(1, map.size());

        // Now try a key that is truly absent
        String absentReturn = map.putIfAbsent("anotherKey", "value3");

        // For a missing key, putIfAbsent returns null and inserts the new entry
        assertNull(absentReturn);
        assertEquals("value3", map.get("anotherkey"));
        assertEquals(2, map.size());
    }
}
