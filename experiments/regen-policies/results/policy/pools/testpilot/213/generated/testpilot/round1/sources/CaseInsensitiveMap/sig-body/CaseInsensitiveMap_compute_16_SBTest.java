package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;

import java.util.function.BiFunction;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_compute_16_SBTest {

    @Test
    public void testCompute() {
        // Create a case‑insensitive map and populate it with a mixed‑case key
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("HeLLo", "World");

        // Holder to capture the key that the BiFunction receives
        final String[] capturedKey = new String[1];

        // BiFunction that records the incoming key, appends "!" to existing values,
        // and creates a new value when the current value is null.
        BiFunction<String, String, String> remapper = (k, v) -> {
            capturedKey[0] = k;               // remember the key passed by the map
            return (v == null) ? "NewValue" : v + "!";
        };

        // 1. Compute on an existing key using a different case
        String resultExisting = map.compute("hELLo", remapper);
        assertEquals("World!", resultExisting);          // value should be updated
        assertEquals("hELLo", capturedKey[0]);           // BiFunction receives original key
        assertEquals("World!", map.get("hello"));        // map reflects the new value (case‑insensitive)

        // Reset the captured key holder for the next scenario
        capturedKey[0] = null;

        // 2. Compute on a missing key (should add a new entry)
        String resultMissing = map.compute("NeWKeY", remapper);
        assertEquals("NewValue", resultMissing);       // remapper creates a value
        assertEquals("NeWKeY", capturedKey[0]);         // original key is passed unchanged
        assertEquals("NewValue", map.get("newkey"));    // entry is stored case‑insensitively
        assertTrue(map.containsKey("NEWKEY"));         // containsKey works irrespective of case
    }
}
