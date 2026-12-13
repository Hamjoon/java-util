package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NavigableMap;
import java.util.TreeMap;

/**
 * Tests for {@link SealableNavigableMap#clear()}.
 */
public class SealableNavigableMap_clear_39_SBTest {

    @Test
    public void testClear() {
        // --------------------------------------------------------------------
        // 1) Normal operation – map contains entries, clear removes them.
        // --------------------------------------------------------------------
        NavigableMap<Integer, String> backing = new TreeMap<>();
        // Explicit generic arguments are required for the constructor.
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>(backing);

        // populate
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        assertEquals("Map should contain 3 entries before clear", 3, map.size());

        // clear and verify
        map.clear();
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertEquals("Backing map should also be empty after clear", 0, backing.size());

        // --------------------------------------------------------------------
        // 2) Sealed map – clear must throw IllegalStateException.
        // --------------------------------------------------------------------
        // Create a sealed instance directly (the constructor that accepts a
        // sealed flag is part of the public API of SealableNavigableMap).
        SealableNavigableMap<Integer, String> sealedMap =
                new SealableNavigableMap<Integer, String>(new TreeMap<Integer, String>(), true);

        sealedMap.put(10, "ten");   // this works because the map is not yet sealed
        // The map is now sealed; any mutating operation must fail.
        try {
            sealedMap.clear();
            fail("Expected IllegalStateException when clearing a sealed map");
        } catch (IllegalStateException e) {
            // Expected – optionally verify the message mentions sealing.
            assertTrue("Exception message should mention sealing",
                    e.getMessage().toLowerCase().contains("sealed"));
        }

        // Ensure the entry is still present after the failed clear attempt
        assertEquals("Map should still contain the entry after failed clear", 1, sealedMap.size());
        assertEquals("ten", sealedMap.get(10));
    }
}
