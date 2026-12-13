package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_compute_16_STest {

    @Test
    public void testCompute() {
        // Create a case‑insensitive map and put an entry with mixed case key
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Key", "value1");

        // Compute on an existing key using a different case – the remapping function should receive the current value
        String resultExisting = map.compute("kEy", (k, v) -> v + "-mod");
        assertEquals("value1-mod", resultExisting);
        // The map must store the new value and be reachable with any case variation
        assertEquals("value1-mod", map.get("KEY"));
        assertEquals("value1-mod", map.get("key"));

        // Compute on a missing key – the remapping function receives null as the current value
        String resultMissing = map.compute("NewKey", (k, v) -> "newValue");
        assertEquals("newValue", resultMissing);
        // The new entry must be present and case‑insensitive
        assertEquals("newValue", map.get("newkey"));
        assertEquals("newValue", map.get("NEWKEY"));

        // Verify that a null remapping function results in a NullPointerException, as per Map.compute contract
        try {
            map.compute("anyKey", null);
            fail("Expected NullPointerException when remappingFunction is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
