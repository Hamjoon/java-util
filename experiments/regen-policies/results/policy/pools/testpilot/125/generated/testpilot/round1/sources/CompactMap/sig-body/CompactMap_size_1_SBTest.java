package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;

/**
 * Tests for {@link CompactMap#size()} covering all internal representations:
 * <ul>
 *   <li>empty map (val == EMPTY_MAP)</li>
 *   <li>single entry (val is a plain key/value pair)</li>
 *   <li>compact array representation (val instanceof Object[])</li>
 *   <li>expanded map representation (val instanceof Map)</li>
 * </ul>
 */
public class CompactMap_size_1_SBTest {

    @Test
    public void testSize() {
        // 1. Empty map – should report size 0
        CompactMap<String, String> empty = new CompactMap<>();
        assertEquals("Empty map should have size 0", 0, empty.size());

        // 2. Single entry – triggers the “size == 1” branch
        CompactMap<String, String> single = new CompactMap<>();
        single.put("one", "1");
        assertEquals("Map with one entry should have size 1", 1, single.size());

        // 3. Two entries – still within the compact array range (2 … compactSize)
        CompactMap<String, String> two = new CompactMap<>();
        two.put("one", "1");
        two.put("two", "2");
        assertEquals("Map with two entries should have size 2", 2, two.size());

        // 4. Many entries – forces the internal representation to a regular Map
        CompactMap<Integer, Integer> many = new CompactMap<>();
        final int ENTRY_COUNT = 20; // well above the compactSize threshold
        for (int i = 0; i < ENTRY_COUNT; i++) {
            many.put(i, i);
        }
        assertEquals("Map with many entries should have size " + ENTRY_COUNT,
                     ENTRY_COUNT, many.size());

        // 5. Removing an entry should correctly decrement the size
        many.remove(0);
        assertEquals("After removing one entry size should be " + (ENTRY_COUNT - 1),
                     ENTRY_COUNT - 1, many.size());
    }
}
