package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.LinkedHashMap;

/**
 * Tests for {@link CompactMap#putAll(Map)} covering the null‑map case,
 * the “small” map path (size ≤ compactSize) and the “large” map path
 * (size > compactSize). All assertions are performed in a single @Test
 * method as required.
 */
public class CompactMap_putAll_8_SBTest {

    @Test
    public void testPutAll() {
        // -----------------------------------------------------------------
        // 1. Null map – the CompactMap must remain unchanged (empty)
        // -----------------------------------------------------------------
        CompactMap<String, Integer> cm = new CompactMap<>();
        assertTrue("CompactMap should start empty", cm.isEmpty());

        cm.putAll(null);                     // no‑op for null argument
        assertTrue("CompactMap must stay empty after putAll(null)", cm.isEmpty());

        // -----------------------------------------------------------------
        // 2. Small map – size less than or equal to the internal compactSize()
        //    The implementation should iterate over the entries and call put()
        // -----------------------------------------------------------------
        Map<String, Integer> small = new LinkedHashMap<>();
        small.put("one", 1);
        small.put("two", 2);
        // The exact compactSize is implementation‑dependent, but it is guaranteed
        // to be larger than 2 for the default CompactMap (the default is 8).
        cm.putAll(small);
        assertEquals("CompactMap should contain 2 entries after small putAll", 2, cm.size());
        assertEquals(Integer.valueOf(1), cm.get("one"));
        assertEquals(Integer.valueOf(2), cm.get("two"));

        // -----------------------------------------------------------------
        // 3. Large map – size greater than compactSize()
        //    The implementation should replace the internal storage with a Map
        //    and delegate to Map.putAll()
        // -----------------------------------------------------------------
        Map<String, Integer> large = new HashMap<>();
        for (int i = 0; i < 20; i++) {
            large.put("k" + i, i);
        }
        // Ensure the map is indeed larger than the compact threshold
        assertTrue("Large map must have more than 8 entries to trigger the fast path", large.size() > 8);

        cm.putAll(large);
        // After the second putAll the map must contain the original 2 entries
        // plus the 20 new ones (duplicates are overwritten, but there are none).
        assertEquals("CompactMap should contain 22 entries after large putAll", 22, cm.size());

        // Spot‑check a few entries from the large map
        assertEquals(Integer.valueOf(0), cm.get("k0"));
        assertEquals(Integer.valueOf(19), cm.get("k19"));
        // Verify that the original small entries are still present
        assertEquals(Integer.valueOf(1), cm.get("one"));
        assertEquals(Integer.valueOf(2), cm.get("two"));
    }
}
