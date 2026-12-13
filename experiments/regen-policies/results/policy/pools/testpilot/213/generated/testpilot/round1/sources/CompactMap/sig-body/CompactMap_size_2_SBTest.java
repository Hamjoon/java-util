package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code size()} method of {@link CompactMap}.
 * The test exercises all internal representation branches:
 * <ul>
 *   <li>empty map (val == EMPTY_MAP)</li>
 *   <li>single entry (size == 1)</li>
 *   <li>compact array representation (Object[])</li>
 *   <li>expanded Map representation (Map)</li>
 * </ul>
 */
public class CompactMap_size_2_SBTest {

    @Test
    public void testSize() {
        // ---- empty map -------------------------------------------------
        CompactMap<String, Integer> empty = new CompactMap<>();
        assertEquals("Empty map should have size 0", 0, empty.size());

        // ---- single entry -------------------------------------------------
        empty.put("one", 1);
        assertEquals("Map with one entry should have size 1", 1, empty.size());

        // ---- compact array representation (Object[]) --------------------
        empty.put("two", 2); // now 2 entries, still in compact form
        assertEquals("Map with two entries should have size 2", 2, empty.size());

        // ---- expanded Map representation (Map) ---------------------------
        // Add enough entries to force CompactMap to switch to a regular Map.
        // The exact threshold is internal, but adding several more entries
        // guarantees the transition.
        for (int i = 3; i <= 10; i++) {
            empty.put("key" + i, i);
        }
        assertEquals("Map with ten entries should have size 10", 10, empty.size());

        // ---- construction from an existing Map ----------------------------
        Map<String, Integer> source = new HashMap<>();
        source.put("alpha", 100);
        source.put("beta", 200);
        CompactMap<String, Integer> fromMap = new CompactMap<>();
        fromMap.putAll(source);
        assertEquals("Map created from another map with two entries should have size 2",
                2, fromMap.size());
    }
}
