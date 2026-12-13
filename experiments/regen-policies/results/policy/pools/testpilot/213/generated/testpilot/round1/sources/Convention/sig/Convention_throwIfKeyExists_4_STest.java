package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class Convention_throwIfKeyExists_4_STest {

    @Test
    public void testThrowIfKeyExists() {
        // Arrange: a map containing a single entry
        Map<String, Integer> map = new HashMap<>();
        map.put("existingKey", 42);
        String message = "Key already exists";

        // Act & Assert: calling with an existing key must throw IllegalArgumentException
        try {
            Convention.throwIfKeyExists(map, "existingKey", message);
            fail("Expected IllegalArgumentException to be thrown when key already exists");
        } catch (IllegalArgumentException e) {
            assertEquals("Exception message should match the supplied message",
                         message, e.getMessage());
        }

        // Act & Assert: calling with a non‑existing key must NOT throw
        try {
            Convention.throwIfKeyExists(map, "missingKey", message);
        } catch (Exception e) {
            fail("No exception should be thrown for a missing key, but got: " + e);
        }

        // Verify that the map remains unchanged
        assertEquals("Map should still contain only the original entry",
                     1, map.size());
        assertTrue("Map should still contain the original key",
                   map.containsKey("existingKey"));
    }
}
