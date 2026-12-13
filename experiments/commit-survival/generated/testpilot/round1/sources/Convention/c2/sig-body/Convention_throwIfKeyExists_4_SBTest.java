package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link Convention#throwIfKeyExists(Map, Object, String)}.
 */
public class Convention_throwIfKeyExists_4_SBTest {

    @Test
    public void testThrowIfKeyExists() {
        // Prepare a map with a single entry.
        Map<String, Integer> map = new HashMap<>();
        map.put("existing", 42);

        // 1. The method must throw IllegalArgumentException when the key is present.
        try {
            Convention.throwIfKeyExists(map, "existing", "Key already present");
            fail("Expected IllegalArgumentException because the key exists");
        } catch (IllegalArgumentException e) {
            assertEquals("Key already present", e.getMessage());
        }

        // 2. The method must do nothing when the key is absent.
        // No exception should be thrown here.
        Convention.throwIfKeyExists(map, "absent", "This message should never be used");

        // 3. The method must reject a null map (delegates to throwIfNull).
        try {
            Convention.throwIfKeyExists(null, "anyKey", "msg");
            fail("Expected IllegalArgumentException because the map is null");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("map cannot be null"));
        }

        // 4. The method must reject a null key (delegates to throwIfNull).
        try {
            Convention.throwIfKeyExists(map, null, "msg");
            fail("Expected IllegalArgumentException because the key is null");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("key cannot be null"));
        }
    }
}
