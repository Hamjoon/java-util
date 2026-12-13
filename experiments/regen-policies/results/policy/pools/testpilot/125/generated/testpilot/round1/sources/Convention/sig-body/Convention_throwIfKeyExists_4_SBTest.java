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
        // 1️⃣  Key exists → IllegalArgumentException with the supplied message
        Map<String, Integer> map = new HashMap<>();
        map.put("exists", 42);
        String suppliedMessage = "Key already present";

        try {
            Convention.throwIfKeyExists(map, "exists", suppliedMessage);
            fail("Expected IllegalArgumentException because the key is already in the map");
        } catch (IllegalArgumentException e) {
            assertEquals(suppliedMessage, e.getMessage());
        }

        // 2️⃣  Key does NOT exist → no exception
        Convention.throwIfKeyExists(map, "absent", "this message is ignored");

        // 3️⃣  Null map → IllegalArgumentException with “map cannot be null”
        try {
            Convention.throwIfKeyExists(null, "anyKey", "msg");
            fail("Expected IllegalArgumentException because the map argument is null");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("map cannot be null"));
        }

        // 4️⃣  Null key → IllegalArgumentException with “key cannot be null”
        try {
            Convention.throwIfKeyExists(map, null, "msg");
            fail("Expected IllegalArgumentException because the key argument is null");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("key cannot be null"));
        }
    }
}
