package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;

public class Convention_throwIfKeyExists_4_SBTest {

    @Test
    public void testThrowIfKeyExists() {
        // Prepare a map with a known key
        Map<String, Integer> map = new HashMap<>();
        map.put("exists", 1);

        // 1. When the key is present the method must throw IllegalArgumentException with the supplied message
        try {
            Convention.throwIfKeyExists(map, "exists", "key already present");
            fail("Expected IllegalArgumentException because the key already exists");
        } catch (IllegalArgumentException e) {
            assertEquals("key already present", e.getMessage());
        }

        // 2. When the key is absent the method must return normally (no exception)
        Convention.throwIfKeyExists(map, "absent", "this message is ignored");

        // 3. Null map should be rejected by the internal throwIfNull call
        try {
            Convention.throwIfKeyExists(null, "anyKey", "msg");
            fail("Expected IllegalArgumentException because the map is null");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("map cannot be null"));
        }

        // 4. Null key should also be rejected by the internal throwIfNull call
        try {
            Convention.throwIfKeyExists(map, null, "msg");
            fail("Expected IllegalArgumentException because the key is null");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("key cannot be null"));
        }
    }
}
