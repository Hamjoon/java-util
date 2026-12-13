package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link Convention#throwIfKeyExists(java.util.Map, Object, String)}.
 */
public class Convention_throwIfKeyExists_4_STest {

    @Test
    public void testThrowIfKeyExists() {
        // Arrange: a map that already contains a key "existing"
        Map<String, Integer> map = new HashMap<>();
        map.put("existing", 42);

        // Act & Assert: calling with an existing key must throw IllegalArgumentException
        try {
            Convention.throwIfKeyExists(map, "existing", "Key already present");
            fail("Expected IllegalArgumentException to be thrown when key exists");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message matches the supplied message
            assertEquals("Key already present", e.getMessage());
        }

        // Act & Assert: calling with a non‑existing key must NOT throw any exception
        try {
            Convention.throwIfKeyExists(map, "newKey", "Should not be used");
            // If we reach here, no exception was thrown – which is the expected behaviour
        } catch (Exception e) {
            fail("No exception should be thrown for a missing key, but got: " + e);
        }

        // Additionally, ensure the map content is unchanged
        assertTrue(map.containsKey("existing"));
        assertFalse(map.containsKey("newKey"));
    }
}
