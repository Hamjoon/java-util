package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_size_1_SBDTest {

    @Test
    public void testSize() {
        // empty map
        CompactMap<String, Integer> map = new CompactMap<>();
        assertEquals("Empty map should have size 0", 0, map.size());

        // single entry
        map.put("one", 1);
        assertEquals("Map with one entry should have size 1", 1, map.size());

        // add several entries – still within the compact array representation
        map.put("two", 2);
        map.put("three", 3);
        map.put("four", 4);
        map.put("five", 5);
        map.put("six", 6);
        map.put("seven", 7);
        map.put("eight", 8);
        assertEquals("Map with eight entries should have size 8", 8, map.size());

        // add one more entry – triggers transition to the full Map representation
        map.put("nine", 9);
        assertEquals("Map with nine entries should have size 9", 9, map.size());

        // remove an entry
        map.remove("one");
        assertEquals("After removing one entry size should be 8", 8, map.size());

        // add many more entries to ensure size continues to grow correctly
        for (int i = 0; i < 100; i++) {
            map.put("key" + i, i);
        }
        // 8 existing entries + 100 new entries = 108
        assertEquals("After adding 100 more entries size should be 108", 108, map.size());
    }
}
