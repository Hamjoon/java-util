package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_putIfAbsent_18_STest {

    @Test
    public void testPutIfAbsent() {
        // Create a case‑insensitive map
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();

        // 1. The map is empty – putIfAbsent should store the value and return null
        String firstResult = map.putIfAbsent("Key", "value1");
        assertNull("First putIfAbsent on an empty map should return null", firstResult);
        assertEquals("value1", map.get("key"));          // lower‑case lookup works
        assertEquals("value1", map.get("KEY"));          // upper‑case lookup works
        assertEquals(1, map.size());

        // 2. The key already exists (different case) – putIfAbsent must NOT replace it
        String secondResult = map.putIfAbsent("KEY", "value2");
        assertEquals("Existing value should be returned when key is present (case‑insensitive)",
                     "value1", secondResult);
        assertEquals("Map value must remain unchanged after putIfAbsent with existing key",
                     "value1", map.get("key"));
        assertEquals(1, map.size());

        // 3. Adding a different key should succeed
        String thirdResult = map.putIfAbsent("Another", "value3");
        assertNull("putIfAbsent for a new key should return null", thirdResult);
        assertEquals("value3", map.get("another"));
        assertEquals(2, map.size());

        // 4. Verify that the original key is still accessible via any case variation
        assertEquals("value1", map.get("kEy"));
        assertEquals("value1", map.get("KeY"));
    }
}
