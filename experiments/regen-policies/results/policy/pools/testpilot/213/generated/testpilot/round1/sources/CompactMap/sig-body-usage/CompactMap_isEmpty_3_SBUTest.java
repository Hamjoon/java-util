package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_isEmpty_3_SBUTest {

    @Test
    public void testIsEmpty() {
        // 1. A newly created CompactMap must be empty
        CompactMap<String, Integer> map = new CompactMap<>();
        assertTrue("New map should be empty", map.isEmpty());

        // 2. After adding a single entry, the map must report non‑empty
        map.put("one", 1);
        assertFalse("Map with one entry should not be empty", map.isEmpty());

        // 3. Removing the entry (or clearing) must bring the map back to empty state
        map.remove("one");
        assertTrue("Map after removing its only entry should be empty", map.isEmpty());

        // 4. Adding multiple entries and then clearing must also result in empty map
        map.put("a", 10);
        map.put("b", 20);
        map.put("c", 30);
        assertFalse("Map with several entries should not be empty", map.isEmpty());

        map.clear();
        assertTrue("Map after clear() should be empty", map.isEmpty());

        // 5. Constructing a CompactMap from another empty map must also be empty
        CompactMap<String, Integer> emptyCopy = new CompactMap<>(new CompactMap<>());
        assertTrue("Copy constructed from an empty map should be empty", emptyCopy.isEmpty());
    }
}
