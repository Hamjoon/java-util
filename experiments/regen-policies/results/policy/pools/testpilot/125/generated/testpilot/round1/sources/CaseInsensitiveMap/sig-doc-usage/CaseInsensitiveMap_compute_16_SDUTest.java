package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_compute_16_SDUTest {

    @Test
    public void testCompute() {
        // Create a case‑insensitive map and seed it with a known entry.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Foo", 1);

        // 1. Compute with a different case key – the BiFunction should receive the
        //    original key ("foo") and the current value (1). The map must treat the
        //    key case‑insensitively, updating the existing entry.
        map.compute("foo", (k, v) -> {
            // Verify that the key supplied to the function is the exact argument,
            // not the internal canonical representation.
            assertEquals("foo", k);
            // Verify the current value is the one stored under the case‑insensitive key.
            assertEquals(Integer.valueOf(1), v);
            // Increment the value.
            return v + 1;
        });

        // The value should now be 2, accessible via any case variation.
        assertEquals(Integer.valueOf(2), map.get("Foo"));
        assertEquals(Integer.valueOf(2), map.get("foo"));
        assertEquals(Integer.valueOf(2), map.get("FOO"));

        // 2. Compute on a completely absent key – the BiFunction receives null for the value.
        map.compute("Bar", (k, v) -> {
            assertEquals("Bar", k);
            assertNull(v);
            // Provide an initial value.
            return 10;
        });

        // The new entry must be present and case‑insensitive.
        assertEquals(Integer.valueOf(10), map.get("bar"));
        assertEquals(Integer.valueOf(10), map.get("BAR"));

        // 3. Compute that returns null should remove the entry.
        map.compute("Foo", (k, v) -> null);
        assertFalse(map.containsKey("foo"));
        assertFalse(map.containsKey("FOO"));
        assertNull(map.get("Foo"));
    }
}
