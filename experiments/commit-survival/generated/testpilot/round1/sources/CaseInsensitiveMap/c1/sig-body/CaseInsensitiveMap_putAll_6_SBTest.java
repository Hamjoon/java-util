package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class CaseInsensitiveMap_putAll_6_SBTest {

    @Test
    public void testPutAll() {
        // Target map with some initial data
        CaseInsensitiveMap<String, Integer> target = new CaseInsensitiveMap<>();
        target.put("KeyOne", 1);
        target.put("Another", 10);

        // Source map is also a CaseInsensitiveMap – its entries are CaseInsensitiveEntry objects
        CaseInsensitiveMap<String, Integer> source = new CaseInsensitiveMap<>();
        source.put("keyone", 2);   // same logical key as "KeyOne" but different case
        source.put("KEYTWO", 3);   // a brand‑new key, case should be preserved from source

        // Regular map to be merged later
        Map<String, Integer> regular = new HashMap<>();
        regular.put("newKey", 4);

        // First putAll with the case‑insensitive source map
        target.putAll(source);
        // Then putAll with a regular map
        target.putAll(regular);

        // ----- Assertions on logical content (case‑insensitive look‑ups) -----
        assertEquals(Integer.valueOf(2), target.get("KEYONE"));   // overridden value
        assertEquals(Integer.valueOf(3), target.get("keytwo"));   // newly added value
        assertEquals(Integer.valueOf(4), target.get("NEWKEY"));   // from regular map
        assertEquals(Integer.valueOf(10), target.get("another")); // untouched entry

        // ----- Verify that original key case is retained where appropriate -----
        // For the overridden entry the original key should stay as it was in the target map
        String originalKeyForReplaced = null;
        for (Map.Entry<String, Integer> e : target.entrySet()) {
            if (e.getValue().equals(2)) {
                originalKeyForReplaced = e.getKey();
                break;
            }
        }
        assertNotNull(originalKeyForReplaced);
        assertEquals("KeyOne", originalKeyForReplaced);

        // For the newly added case‑insensitive entry the case should be the one from the source map
        String originalKeyForNew = null;
        for (Map.Entry<String, Integer> e : target.entrySet()) {
            if (e.getValue().equals(3)) {
                originalKeyForNew = e.getKey();
                break;
            }
        }
        assertNotNull(originalKeyForNew);
        assertEquals("KEYTWO", originalKeyForNew);
    }
}
