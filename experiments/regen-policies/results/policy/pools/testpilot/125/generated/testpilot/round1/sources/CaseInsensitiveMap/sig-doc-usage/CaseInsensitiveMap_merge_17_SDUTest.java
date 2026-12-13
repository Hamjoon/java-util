package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_merge_17_SDUTest {

    @Test
    public void testMerge() {
        // Create an empty case‑insensitive map
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();

        // 1️⃣  When the key is absent, merge should behave like a simple put
        map.merge("Player", 5, Integer::sum);
        assertEquals("Value should be stored for the key (case‑insensitive)", Integer.valueOf(5), map.get("player"));
        assertEquals("Map should contain exactly one entry", 1, map.size());

        // 2️⃣  When the same logical key (different case) is merged, the remapping function must be applied
        map.merge("PLAYER", 10, Integer::sum);
        assertEquals("Values should be summed", Integer.valueOf(15), map.get("player"));
        assertEquals("Map size must stay unchanged after merging existing key", 1, map.size());

        // 3️⃣  If the remapping function returns null, the entry must be removed (per Map.merge contract)
        map.merge("PlAyEr", 0, (oldVal, newVal) -> null);
        assertFalse("Entry should be removed when remapping function returns null", map.containsKey("player"));
        assertEquals("Map should be empty after removal", 0, map.size());

        // 4️⃣  Passing a null remapping function must result in a NullPointerException
        try {
            map.merge("newKey", 1, null);
            fail("Expected NullPointerException when remappingFunction is null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
