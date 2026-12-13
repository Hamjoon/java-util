package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Collections;

/**
 * Tests for {@link CompactMap#equals(Object)} covering the different internal
 * representations (empty, single entry, compact array, and delegated map) as
 * well as interaction with other {@link Map} implementations and non‑map objects.
 */
public class CompactMap_equals_11_SBDTest {

    @Test
    public void testEquals() {
        // ----- empty map -------------------------------------------------------
        CompactMap<String, Integer> emptyCompact = new CompactMap<>();
        Map<String, Integer> emptyHash = Collections.emptyMap();

        assertTrue("CompactMap should be equal to itself (empty)", emptyCompact.equals(emptyCompact));
        assertTrue("Empty CompactMap should equal empty HashMap", emptyCompact.equals(emptyHash));
        assertTrue("Empty HashMap should equal empty CompactMap", emptyHash.equals(emptyCompact));
        assertFalse("Empty CompactMap should not equal non‑map object", emptyCompact.equals("not a map"));
        assertFalse("Empty CompactMap should not equal null", emptyCompact.equals(null));

        // ----- single entry map ------------------------------------------------
        CompactMap<String, Integer> singleCompact = new CompactMap<>();
        singleCompact.put("one", 1);
        Map<String, Integer> singleHash = new HashMap<>();
        singleHash.put("one", 1);

        assertTrue("CompactMap with one entry should be equal to itself", singleCompact.equals(singleCompact));
        assertTrue("CompactMap with one entry should equal equivalent HashMap", singleCompact.equals(singleHash));
        assertTrue("HashMap with one entry should equal CompactMap", singleHash.equals(singleCompact));

        // different value
        Map<String, Integer> diffValue = new HashMap<>();
        diffValue.put("one", 2);
        assertFalse("Maps with same key but different value must not be equal", singleCompact.equals(diffValue));

        // different key
        Map<String, Integer> diffKey = new HashMap<>();
        diffKey.put("two", 1);
        assertFalse("Maps with different key must not be equal", singleCompact.equals(diffKey));

        // ----- compact array representation (size 2) ---------------------------
        CompactMap<String, Integer> compactTwo = new CompactMap<>();
        compactTwo.put("a", 10);
        compactTwo.put("b", 20);
        Map<String, Integer> hashTwo = new HashMap<>();
        hashTwo.put("a", 10);
        hashTwo.put("b", 20);

        assertTrue("CompactMap with two entries should equal equivalent HashMap", compactTwo.equals(hashTwo));
        assertTrue("HashMap should equal CompactMap with two entries", hashTwo.equals(compactTwo));

        // change order of insertion – equality must still hold
        CompactMap<String, Integer> compactTwoReordered = new CompactMap<>();
        compactTwoReordered.put("b", 20);
        compactTwoReordered.put("a", 10);
        assertTrue("Equality must be order‑independent", compactTwo.equals(compactTwoReordered));

        // ----- larger map (delegated to internal Map) -------------------------
        CompactMap<String, Integer> largeCompact = new CompactMap<>();
        for (int i = 0; i < 12; i++) {               // 12 > typical compact threshold
            largeCompact.put("k" + i, i);
        }
        Map<String, Integer> largeHash = new HashMap<>();
        for (int i = 0; i < 12; i++) {
            largeHash.put("k" + i, i);
        }

        assertTrue("Large CompactMap should equal equivalent HashMap", largeCompact.equals(largeHash));
        assertTrue("HashMap should equal large CompactMap", largeHash.equals(largeCompact));

        // modify one entry – equality must break
        largeCompact.put("k5", 999);
        assertFalse("Modified CompactMap must not equal original HashMap", largeCompact.equals(largeHash));

        // ----- comparison with another CompactMap having same content ----------
        CompactMap<String, Integer> anotherLarge = new CompactMap<>();
        for (int i = 0; i < 12; i++) {
            anotherLarge.put("k" + i, i);
        }
        // restore original value for k5 to make maps equal again
        largeCompact.put("k5", 5);
        assertTrue("Two CompactMaps with identical entries must be equal", largeCompact.equals(anotherLarge));

        // ----- ensure non‑Map objects are rejected -------------------------------
        Object dummy = new Object();
        assertFalse("CompactMap must return false when compared with a non‑Map object", largeCompact.equals(dummy));
    }
}
