package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_size_2_SBDUTest {

    @Test
    public void testSize() {
        // 1️⃣ Empty map – should report size 0
        CompactMap<String, Integer> empty = new CompactMap<>();
        assertEquals("Empty map should have size 0", 0, empty.size());

        // 2️⃣ Single entry – internal representation stays as a single key/value pair
        CompactMap<String, Integer> single = new CompactMap<>();
        single.put("one", 1);
        assertEquals("Map with one entry should have size 1", 1, single.size());

        // 3️⃣ Two entries – CompactMap switches to the compact array representation
        CompactMap<String, Integer> two = new CompactMap<>();
        two.put("one", 1);
        two.put("two", 2);
        assertEquals("Map with two entries should have size 2", 2, two.size());

        // 4️⃣ Many entries – CompactMap upgrades to a regular Map implementation
        CompactMap<Integer, String> many = new CompactMap<>();
        int expected = 20;
        for (int i = 0; i < expected; i++) {
            many.put(i, "value" + i);
        }
        assertEquals("Map with many entries should report the exact number of entries",
                     expected, many.size());
    }
}
