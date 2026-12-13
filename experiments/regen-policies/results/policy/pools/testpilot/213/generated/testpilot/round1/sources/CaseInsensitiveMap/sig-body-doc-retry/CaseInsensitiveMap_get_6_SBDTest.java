package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_get_6_SBDTest {

    @Test
    public void testGet() {
        // Arrange: create a case‑insensitive map and populate it with mixed‑case keys
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "value1");
        map.put("KEYTWO", "value2");
        map.put("keyThree", "value3");

        // Act & Assert: retrieving with different capitalisations should return the same values
        assertEquals("value1", map.get("keyone"));
        assertEquals("value1", map.get("KEYONE"));
        assertEquals("value2", map.get("keytwo"));
        assertEquals("value2", map.get("KEYTWO"));
        assertEquals("value3", map.get("KEYTHREE"));
        assertEquals("value3", map.get("keyThree")); // original case works as well

        // Act & Assert: null key should behave like a normal map (return null)
        assertNull(map.get(null));

        // Act & Assert: non‑String keys are not converted; since they were never added, get should return null
        assertNull(map.get(123));
        assertNull(map.get(new Object()));

        // Act & Assert: a key that was never added returns null
        assertNull(map.get("nonexistent"));
    }
}
