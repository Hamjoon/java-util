package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link CompactMap#equals(Object)} covering the different internal
 * representations (empty, single entry, compact array, and delegated map) as
 * well as the contract requirements (reflexive, null handling, non‑map argument,
 * size mismatch, and value equality).
 */
public class CompactMap_equals_12_SBDUTest {

    @Test
    public void testEquals() {
        // 1. Reflexive – the same instance must be equal to itself
        CompactMap<String, Integer> reflexive = new CompactMap<>();
        reflexive.put("a", 1);
        assertTrue("Map should be equal to itself", reflexive.equals(reflexive));

        // 2. Non‑map argument – must return false
        assertFalse("Map should not be equal to a non‑map object",
                reflexive.equals("not a map"));

        // 3. Empty map – internal EMPTY_MAP representation
        CompactMap<String, Integer> emptyCompact = new CompactMap<>();
        Map<String, Integer> emptyHash = new HashMap<>();
        assertTrue("Two empty maps must be equal", emptyCompact.equals(emptyHash));
        assertTrue("Equality must be symmetric", emptyHash.equals(emptyCompact));

        // 4. Size‑1 representation – falls through to entrySet comparison
        CompactMap<String, String> singleCompact = new CompactMap<>();
        singleCompact.put("key", "value");
        Map<String, String> singleHash = new HashMap<>();
        singleHash.put("key", "value");
        assertTrue("Single‑entry maps with same content must be equal",
                singleCompact.equals(singleHash));
        assertTrue("Symmetry for single‑entry maps", singleHash.equals(singleCompact));

        // 5. Compact array representation (size 2‑7) – triggers the Object[] branch
        CompactMap<String, Integer> compact = new CompactMap<>();
        compact.put("one", 1);
        compact.put("two", 2);
        Map<String, Integer> matchingHash = new HashMap<>();
        matchingHash.put("one", 1);
        matchingHash.put("two", 2);
        assertTrue("CompactMap with 2 entries should equal a matching HashMap",
                compact.equals(matchingHash));

        // Mismatch on a key – should be false
        Map<String, Integer> differentHash = new HashMap<>(matchingHash);
        differentHash.put("three", 3);
        assertFalse("CompactMap must not equal a map with extra entries",
                compact.equals(differentHash));

        // 6. Large map representation – triggers the delegated Map branch
        CompactMap<Integer, String> largeCompact = new CompactMap<>();
        Map<Integer, String> largeHash = new HashMap<>();
        for (int i = 0; i < 15; i++) {          // 15 > typical compact threshold
            largeCompact.put(i, "v" + i);
            largeHash.put(i, "v" + i);
        }
        assertTrue("Large CompactMap should equal a matching large HashMap",
                largeCompact.equals(largeHash));
        assertTrue("Symmetry for large maps", largeHash.equals(largeCompact));

        // Different value for an existing key – must be false
        Map<Integer, String> alteredHash = new HashMap<>(largeHash);
        alteredHash.put(5, "different");
        assertFalse("Maps with differing values must not be equal",
                largeCompact.equals(alteredHash));

        // 7. Size mismatch – any size difference must yield false
        CompactMap<String, String> sizeOne = new CompactMap<>();
        sizeOne.put("only", "value");
        assertFalse("Maps of different sizes must not be equal",
                sizeOne.equals(emptyHash));
    }
}
