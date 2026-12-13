package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_size_2_SBUTest {

    @Test
    public void testSize() {
        // 1. Empty map – should report size 0
        CompactMap<String, Integer> map = new CompactMap<>();
        assertEquals("Empty map should have size 0", 0, map.size());

        // 2. Single entry – triggers the “size == 1” branch
        map.put("one", 1);
        assertEquals("Map with one entry should have size 1", 1, map.size());

        // 3. Two entries – should use the compact Object[] representation
        map.put("two", 2);
        assertEquals("Map with two entries should have size 2", 2, map.size());

        // 4. Add several more entries to force the internal Map representation
        for (int i = 3; i <= 10; i++) {
            map.put("key" + i, i);
        }
        assertEquals("Map with ten entries should have size 10", 10, map.size());

        // 5. Clear the map – should revert to the EMPTY_MAP branch
        map.clear();
        assertEquals("Cleared map should have size 0", 0, map.size());
    }
}
