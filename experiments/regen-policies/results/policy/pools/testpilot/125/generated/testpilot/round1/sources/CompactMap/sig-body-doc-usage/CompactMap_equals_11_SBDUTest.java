package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code CompactMap#equals(Object)} implementation.
 * Covers the different internal storage paths (empty, size‑1, compact array,
 * and delegated {@code Map}) as well as basic contract checks.
 */
public class CompactMap_equals_11_SBDUTest {

    @Test
    public void testEquals() {
        // 1. Same instance – should be true
        CompactMap<String, Integer> same = new CompactMap<>();
        same.put("k", 1);
        assertTrue("CompactMap must be equal to itself", same.equals(same));

        // 2. Comparison with a non‑Map – should be false
        assertFalse("CompactMap must not be equal to a non‑Map object",
                same.equals("not a map"));

        // 3. Empty map comparison – both empty
        CompactMap<String, Integer> emptyCompact = new CompactMap<>();
        Map<String, Integer> emptyHash = new HashMap<>();
        assertTrue("Two empty maps must be equal", emptyCompact.equals(emptyHash));

        // 4. Empty vs non‑empty – should be false
        emptyCompact.put("a", 1);
        assertFalse("Empty CompactMap must not equal a non‑empty map",
                new CompactMap<String, Integer>().equals(emptyCompact));

        // 5. Size‑1 map (entrySet().equals path)
        CompactMap<String, Integer> singleCompact = new CompactMap<>();
        singleCompact.put("x", 10);
        Map<String, Integer> singleHash = new HashMap<>();
        singleHash.put("x", 10);
        assertTrue("Single‑entry maps with same content must be equal",
                singleCompact.equals(singleHash));

        // 6. Different value for same key – should be false
        Map<String, Integer> diffValue = new HashMap<>(singleHash);
        diffValue.put("x", 99);
        assertFalse("Maps with same key but different value must not be equal",
                singleCompact.equals(diffValue));

        // 7. Compact array representation (size 2‑8, typical compactSize)
        CompactMap<String, Integer> compact = new CompactMap<>();
        compact.put("a", 1);
        compact.put("b", 2);
        Map<String, Integer> compactHash = new HashMap<>();
        compactHash.put("a", 1);
        compactHash.put("b", 2);
        assertTrue("CompactMap using internal array must equal an equivalent HashMap",
                compact.equals(compactHash));

        // 8. Missing key in the other map – should be false
        Map<String, Integer> missingKey = new HashMap<>(compactHash);
        missingKey.remove("a");
        assertFalse("CompactMap must not be equal when the other map lacks a key",
                compact.equals(missingKey));

        // 9. Delegated Map representation (size > compactSize, forces internal Map)
        // The exact compactSize is implementation‑specific; using 9 entries is safe for the library's default.
        CompactMap<String, Integer> largeCompact = new CompactMap<>();
        Map<String, Integer> largeHash = new HashMap<>();
        for (int i = 0; i < 9; i++) {
            String key = "k" + i;
            largeCompact.put(key, i);
            largeHash.put(key, i);
        }
        assertTrue("CompactMap delegating to an internal Map must equal an equivalent HashMap",
                largeCompact.equals(largeHash));

        // 10. Same size but different key set – should be false
        Map<String, Integer> differentKeys = new HashMap<>(largeHash);
        differentKeys.remove("k0");
        differentKeys.put("different", 0);
        assertFalse("CompactMap must not be equal when key sets differ",
                largeCompact.equals(differentKeys));
    }
}
