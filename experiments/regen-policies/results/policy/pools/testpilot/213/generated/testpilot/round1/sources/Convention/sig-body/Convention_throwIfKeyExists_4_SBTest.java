package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;
import java.util.HashMap;

public class Convention_throwIfKeyExists_4_SBTest {

    @Test
    public void testThrowIfKeyExists() {
        // Prepare a map with a known key
        Map<String, Integer> map = new HashMap<>();
        map.put("existing", 42);

        // 1. The method must throw IllegalArgumentException when the key is already present
        try {
            Convention.throwIfKeyExists(map, "existing", "duplicate key");
            fail("Expected IllegalArgumentException because the key already exists");
        } catch (IllegalArgumentException e) {
            assertEquals("duplicate key", e.getMessage());
        }

        // 2. The method must do nothing when the key is absent
        // (no exception should be thrown)
        Convention.throwIfKeyExists(map, "newKey", "should not be thrown");

        // 3. The method must reject a null map (delegates to throwIfNull)
        try {
            Convention.throwIfKeyExists(null, "anyKey", "msg");
            fail("Expected IllegalArgumentException because the map is null");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("map cannot be null"));
        }

        // 4. The method must reject a null key (delegates to throwIfNull)
        try {
            Convention.throwIfKeyExists(map, null, "msg");
            fail("Expected IllegalArgumentException because the key is null");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("key cannot be null"));
        }
    }
}
