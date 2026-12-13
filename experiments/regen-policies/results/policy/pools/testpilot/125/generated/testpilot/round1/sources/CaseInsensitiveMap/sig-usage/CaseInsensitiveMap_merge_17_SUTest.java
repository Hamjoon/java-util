package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.BiFunction;

public class CaseInsensitiveMap_merge_17_SUTest {

    @Test
    public void testMerge() {
        // Create a case‑insensitive map and put an initial entry using lower‑case key
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("player", 5);

        // 1) Merge with a different case key that already exists – should sum the values
        BiFunction<Integer, Integer, Integer> sum = Integer::sum;
        Integer result1 = map.merge("PLAYER", 10, sum);
        assertEquals(Integer.valueOf(15), result1);
        // The map must still contain a single entry, key normalized to lower case
        assertEquals(1, map.size());
        assertTrue(map.containsKey("player"));
        assertEquals(Integer.valueOf(15), map.get("player"));

        // 2) Merge with a new key (different case) – should simply insert the value
        Integer result2 = map.merge("Opponent", 7, sum);
        assertEquals(Integer.valueOf(7), result2);
        assertEquals(2, map.size());
        assertTrue(map.containsKey("opponent"));
        assertEquals(Integer.valueOf(7), map.get("opponent"));

        // 3) Merge where the remapping function returns null – entry must be removed
        BiFunction<Integer, Integer, Integer> returnNull = (oldVal, newVal) -> null;
        Integer result3 = map.merge("PLAYER", 0, returnNull);
        assertNull(result3);
        // The "player" entry should have been removed
        assertFalse(map.containsKey("player"));
        assertEquals(1, map.size());

        // 4) Verify that a NullPointerException is thrown when the remapping function is null
        try {
            map.merge("newKey", 1, null);
            fail("Expected NullPointerException when remappingFunction is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
