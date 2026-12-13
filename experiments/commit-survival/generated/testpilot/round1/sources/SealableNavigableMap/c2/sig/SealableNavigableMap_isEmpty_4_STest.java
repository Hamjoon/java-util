package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableNavigableMap_isEmpty_4_STest {

    @Test
    public void testIsEmpty() {
        // Create a fresh SealableNavigableMap – it should be empty.
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>();
        assertTrue("A newly created map must be empty", map.isEmpty());

        // Add an entry – the map must no longer be empty.
        map.put("firstKey", 100);
        assertFalse("Map with a single entry must not be empty", map.isEmpty());

        // Remove the entry – the map should become empty again.
        map.clear();
        assertTrue("Map should be empty after clearing all entries", map.isEmpty());
    }
}
