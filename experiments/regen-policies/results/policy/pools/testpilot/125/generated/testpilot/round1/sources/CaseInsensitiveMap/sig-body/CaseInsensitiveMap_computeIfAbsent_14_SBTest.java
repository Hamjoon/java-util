package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Function;

public class CaseInsensitiveMap_computeIfAbsent_14_SBTest {

    @Test
    public void testComputeIfAbsent() {
        // Create a fresh map
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();

        // First call – key is absent, mapping function should be invoked
        final String[] capturedKey = new String[1];
        Integer firstResult = map.computeIfAbsent("TeSt", k -> {
            capturedKey[0] = k;          // capture the key the function receives
            return 42;                   // produce a value
        });

        // Verify the returned value and that the mapping function saw the original key
        assertEquals(Integer.valueOf(42), firstResult);
        assertEquals("TeSt", capturedKey[0]);

        // The map must now contain the entry, accessible with any case variation
        assertEquals(Integer.valueOf(42), map.get("test"));
        assertEquals(Integer.valueOf(42), map.get("TEST"));
        assertEquals(Integer.valueOf(42), map.get("tEsT"));

        // Second call – same logical key but different case, mapping function must NOT be invoked
        capturedKey[0] = null; // reset
        Integer secondResult = map.computeIfAbsent("test", k -> {
            capturedKey[0] = k;          // should never be executed
            return 99;
        });

        // Verify that the existing value is returned and the function was not called
        assertEquals(Integer.valueOf(42), secondResult);
        assertNull("Mapping function should not be invoked for an existing key", capturedKey[0]);

        // The map size must remain 1
        assertEquals(1, map.size());
    }
}
