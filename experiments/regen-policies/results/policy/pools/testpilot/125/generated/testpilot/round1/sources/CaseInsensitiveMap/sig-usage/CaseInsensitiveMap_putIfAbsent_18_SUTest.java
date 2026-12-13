package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_putIfAbsent_18_SUTest {

    @Test
    public void testPutIfAbsent() {
        // Arrange: create a fresh case‑insensitive map
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();

        // Act & Assert: first insertion should succeed and return null
        String firstReturn = map.putIfAbsent("Key", "value1");
        assertNull("putIfAbsent should return null when the key is not present", firstReturn);
        assertEquals("value1", map.get("Key"));
        assertEquals("value1", map.get("key")); // case‑insensitive lookup
        assertEquals(1, map.size());

        // Act & Assert: second insertion with a different case should NOT replace the existing entry
        String secondReturn = map.putIfAbsent("kEy", "value2");
        assertEquals("putIfAbsent should return the existing value when the key is already present",
                     "value1", secondReturn);
        assertEquals("value1", map.get("KEY")); // original value must remain
        assertEquals(1, map.size());

        // Act & Assert: inserting a null value for a new key works and returns null
        String nullReturn = map.putIfAbsent("Another", null);
        assertNull("putIfAbsent should return null when inserting a null value for a new key", nullReturn);
        assertTrue("Map should contain the new key even if its value is null", map.containsKey("another"));
        assertNull("The stored value should be null", map.get("ANOTHER"));
        assertEquals(2, map.size());

        // Act & Assert: attempting to putIfAbsent on the same key with a non‑null value does not overwrite null
        String overwriteAttempt = map.putIfAbsent("ANOTHER", "notNull");
        assertNull("Existing value is null, so putIfAbsent should treat it as absent and store the new value",
                   overwriteAttempt);
        assertEquals("notNull", map.get("another"));
    }
}
