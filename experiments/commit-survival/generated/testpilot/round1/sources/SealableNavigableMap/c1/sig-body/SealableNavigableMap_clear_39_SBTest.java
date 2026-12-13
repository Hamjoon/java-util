package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeMap;
import java.util.NavigableMap;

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
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(backing);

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
        map.put(10, "ten");
        map.seal(); // make the map immutable

        try {
            map.clear();
            fail("Expected IllegalStateException when clearing a sealed map");
        } catch (IllegalStateException e) {
            // Expected path – optionally verify the message
            assertTrue("Exception message should mention sealing",
                    e.getMessage().toLowerCase().contains("sealed"));
        }

        // Ensure the entry is still present after the failed clear attempt
        assertEquals("Map should still contain the entry after failed clear", 1, map.size());
        assertEquals("ten", map.get(10));
    }
}
