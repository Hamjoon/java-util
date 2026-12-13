package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

/**
 * Tests for {@link CaseInsensitiveMap#replaceAll(java.util.function.BiFunction)}.
 */
public class CaseInsensitiveMap_replaceAll_23_SBTest {

    @Test
    public void testReplaceAll() {
        // Arrange: create a case‑insensitive map with mixed‑case keys
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "alpha");
        map.put("keytwo", "bravo");
        map.put("KEYTHREE", "charlie");

        // Capture the keys that the BiFunction receives
        List<String> receivedKeys = new ArrayList<>();

        BiFunction<String, String, String> upperCaseValues = (k, v) -> {
            // Record the key as seen by the function
            receivedKeys.add(k);
            // Transform the value to upper case
            return v.toUpperCase();
        };

        // Act: replace all values using the BiFunction
        map.replaceAll(upperCaseValues);

        // Assert: all values have been transformed to upper case
        assertEquals("ALPHA", map.get("keyone"));
        assertEquals("BRAVO", map.get("KEYTWO"));
        assertEquals("CHARLIE", map.get("keythree"));

        // Assert: the function received the original (unwrapped) keys,
        // regardless of the case used when inserting them.
        assertThat(receivedKeys, Matchers.containsInAnyOrder("KeyOne", "keytwo", "KEYTHREE"));

        // Assert: map remains case‑insensitive after replaceAll
        assertEquals("ALPHA", map.get("KEYONE"));
        assertEquals("BRAVO", map.get("KeyTwo"));
        assertEquals("CHARLIE", map.get("keYtHrEe"));
    }
}
