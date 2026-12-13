package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.function.BiFunction;

public class CaseInsensitiveMap_compute_16_SBDTest {

    @Test
    public void testCompute() {
        // Create a case‑insensitive map and populate it with a mixed‑case key
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("TeSt", 5);

        // 1️⃣ Compute on an existing key using a different case.
        // The remapping function should receive the *original* key ("test") and the current value (5).
        Integer resultExisting = map.compute("test", (k, v) -> {
            // Verify that the key received is exactly the one supplied to compute (case preserved)
            assertEquals("test", k);
            // Verify that the current value is the one stored for the normalized key
            assertEquals(Integer.valueOf(5), v);
            // Return a new value
            return v + 1;
        });

        // The compute call should return the new value
        assertEquals(Integer.valueOf(6), resultExisting);
        // The map must now contain the updated value, accessible with any case variation
        assertEquals(Integer.valueOf(6), map.get("TEST"));
        assertEquals(Integer.valueOf(6), map.get("tEsT"));

        // 2️⃣ Compute on a previously absent key (different case again)
        Integer resultAbsent = map.compute("NEWKEY", (k, v) -> {
            // Key should be exactly as supplied
            assertEquals("NEWKEY", k);
            // Since the key was absent, the current value must be null
            assertNull(v);
            // Provide an initial value
            return 10;
        });

        // The compute call should return the newly created value
        assertEquals(Integer.valueOf(10), resultAbsent);
        // The map must now contain the new entry, case‑insensitively
        assertEquals(Integer.valueOf(10), map.get("newkey"));
        assertEquals(Integer.valueOf(10), map.get("NeWkEy"));
    }
}
