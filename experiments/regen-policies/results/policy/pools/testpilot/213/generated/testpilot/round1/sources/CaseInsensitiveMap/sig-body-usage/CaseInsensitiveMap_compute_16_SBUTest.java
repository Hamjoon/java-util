package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.BiFunction;

public class CaseInsensitiveMap_compute_16_SBUTest {

    @Test
    public void testCompute() {
        // Create a case‑insensitive map and put an entry with mixed case key
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 10);

        // 1. Compute on an existing key using a different case.
        //    Verify that the BiFunction receives the original key string (preserving case)
        //    and that the value is correctly updated.
        Integer updated = map.compute("keyone", (k, v) -> {
            assertEquals("keyone", k);                 // key passed to the function should be exactly what we supplied
            assertEquals(Integer.valueOf(10), v);     // original value
            return v + 5;                              // new value = 15
        });
        assertEquals(Integer.valueOf(15), updated);
        // The map should now contain the updated value and be reachable with any case.
        assertEquals(Integer.valueOf(15), map.get("KEYONE"));
        assertEquals(Integer.valueOf(15), map.get("KeyOne"));
        assertEquals(Integer.valueOf(15), map.get("keyone"));

        // 2. Compute on a missing key. The BiFunction should receive a null value.
        Integer inserted = map.compute("NewKey", (k, v) -> {
            assertEquals("NewKey", k);
            assertNull(v);                             // no previous mapping
            return 42;                                 // insert 42
        });
        assertEquals(Integer.valueOf(42), inserted);
        // Verify the new entry is present regardless of case.
        assertEquals(Integer.valueOf(42), map.get("newkey"));
        assertEquals(Integer.valueOf(42), map.get("NEWKEY"));

        // 3. Compute that returns null should remove the entry.
        Integer removed = map.compute("KeyOne", (k, v) -> {
            assertEquals("KeyOne", k);
            assertEquals(Integer.valueOf(15), v);
            return null;                               // signal removal
        });
        assertNull(removed);
        // The entry must be gone for all case variations.
        assertNull(map.get("keyone"));
        assertNull(map.get("KEYONE"));
        assertNull(map.get("KeyOne"));
    }
}
