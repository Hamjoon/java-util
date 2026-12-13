package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.TreeMap;

/**
 * Tests for {@link SealableNavigableMap#clear()}.
 */
public class SealableNavigableMap_clear_39_SBTest {

    @Test
    public void testClear() {
        // -----------------------------------------------------------------
        // 1) Verify that clear() empties the map when it is NOT sealed.
        // -----------------------------------------------------------------
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(new TreeMap<>());
        map.put(1, "one");
        map.put(2, "two");
        assertEquals("Map should contain two entries before clear()", 2, map.size());

        map.clear();

        assertEquals("Map should be empty after clear()", 0, map.size());

        // -----------------------------------------------------------------
        // 2) Verify that clear() throws IllegalStateException when the map is sealed.
        // -----------------------------------------------------------------
        map.put(3, "three");
        map.seal(); // seal the map – further modifications should be prohibited

        try {
            map.clear();
            fail("Expected IllegalStateException when calling clear() on a sealed map");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes.
        }
    }
}
