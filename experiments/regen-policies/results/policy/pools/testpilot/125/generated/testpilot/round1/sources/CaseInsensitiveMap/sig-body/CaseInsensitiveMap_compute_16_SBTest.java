package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.BiFunction;

public class CaseInsensitiveMap_compute_16_SBTest {

    @Test
    public void testCompute() {
        // Create a case‑insensitive map and add an initial entry
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Foo", 1);

        // 1️⃣ Compute with a different case for an existing key.
        // The BiFunction should receive the original key ("foo") and the current value (1).
        BiFunction<String, Integer, Integer> remapExisting = (k, v) -> {
            assertEquals("foo", k);               // original key is preserved
            assertNotNull(v);
            return v + 10;                        // transform the value
        };
        Integer resultExisting = map.compute("foo", remapExisting);
        assertEquals(Integer.valueOf(11), resultExisting);
        // The map must now contain the updated value, accessible with any case.
        assertEquals(Integer.valueOf(11), map.get("FOO"));
        assertEquals(Integer.valueOf(11), map.get("foo"));
        assertEquals(Integer.valueOf(11), map.get("FoO"));

        // 2️⃣ Compute with a key that is not yet present.
        // The BiFunction should receive the original key ("Bar") and a null value.
        BiFunction<String, Integer, Integer> remapNew = (k, v) -> {
            assertEquals("Bar", k);               // original key is preserved
            assertNull(v);                        // no previous mapping
            return 5;                             // create a new mapping
        };
        Integer resultNew = map.compute("Bar", remapNew);
        assertEquals(Integer.valueOf(5), resultNew);
        // The new entry must be stored case‑insensitively.
        assertEquals(Integer.valueOf(5), map.get("bar"));
        assertEquals(Integer.valueOf(5), map.get("BAR"));

        // 3️⃣ Verify the overall size of the map (two distinct logical keys).
        assertEquals(2, map.size());
    }
}
