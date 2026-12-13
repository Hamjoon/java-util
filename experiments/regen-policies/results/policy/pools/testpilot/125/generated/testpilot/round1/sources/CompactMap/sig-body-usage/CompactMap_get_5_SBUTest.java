package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;

/**
 * Tests the {@link CompactMap#get(Object)} method across its different internal storage
 * representations (empty, single entry, compact array, and full map).
 */
public class CompactMap_get_5_SBUTest {

    @Test
    public void testGet() {
        // ----- Empty map -------------------------------------------------------
        CompactMap<String, Integer> empty = new CompactMap<>();
        assertNull("Empty map should return null for any key", empty.get("anyKey"));

        // ----- Single entry (size == 1) ----------------------------------------
        CompactMap<String, Integer> single = new CompactMap<>();
        single.put("one", 1);
        assertEquals("Single entry map should return the stored value",
                Integer.valueOf(1), single.get("one"));
        assertNull("Single entry map should return null for missing key",
                single.get("two"));

        // ----- Compact array representation (2 <= size <= compactSize) -------
        // The exact compactSize is internal; using a small number (2) guarantees we stay in the array path.
        CompactMap<String, Integer> small = new CompactMap<>();
        small.put("a", 10);
        small.put("b", 20);
        // Different String instance but equal content – should still match.
        assertEquals("Compact array map should return correct value for key 'a'",
                Integer.valueOf(10), small.get(new String("a")));
        assertEquals("Compact array map should return correct value for key 'b'",
                Integer.valueOf(20), small.get("b"));
        assertNull("Compact array map should return null for absent key",
                small.get("c"));

        // ----- Full map representation (size > compactSize) --------------------
        CompactMap<Integer, String> large = new CompactMap<>();
        int largeSize = 20; // well above any reasonable compactSize threshold
        for (int i = 0; i < largeSize; i++) {
            large.put(i, "val" + i);
        }
        // Verify all inserted entries are retrievable.
        for (int i = 0; i < largeSize; i++) {
            assertEquals("Large map should return correct value for key " + i,
                    "val" + i, large.get(i));
        }
        // Verify a missing key returns null.
        assertNull("Large map should return null for a key that was never added",
                large.get(100));
    }
}
