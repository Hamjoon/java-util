package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_get_9_SUTest {

    @Test
    public void testGet() {
        // Arrange: create a map that extends AbstractConcurrentNullSafeMap
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();

        // Act & Assert: retrieving a non‑existent key should return null
        assertNull("Getting a missing key should return null", map.get("absent"));

        // Act: put a value and retrieve it with different key casings
        map.put("Key", "Value");

        // Assert: original case works
        assertEquals("Value", map.get("Key"));

        // Assert: different case works (CaseInsensitiveMap overrides get, but the
        // underlying AbstractConcurrentNullSafeMap#get must still return the correct value)
        assertEquals("Value", map.get("key"));
        assertEquals("Value", map.get("KEY"));

        // Act & Assert: passing a null key should safely return null (no NPE)
        assertNull("Getting with a null key should return null", map.get(null));
    }
}
