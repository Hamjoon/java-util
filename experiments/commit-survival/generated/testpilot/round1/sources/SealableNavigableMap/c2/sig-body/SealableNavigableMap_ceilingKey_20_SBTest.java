package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NavigableMap;

/**
 * Tests for {@link SealableNavigableMap#ceilingKey(Object)}.
 */
public class SealableNavigableMap_ceilingKey_20_SBTest {

    @Test
    public void testCeilingKey() {
        // Create a SealableNavigableMap and populate it with a few entries.
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // 1. Normal operation – key exists.
        assertEquals(Integer.valueOf(3), map.ceilingKey(2)); // 2 < 3, so 3 is the ceiling.
        assertEquals(Integer.valueOf(3), map.ceilingKey(3)); // exact match returns the key itself.

        // 2. Key greater than any entry – should return null.
        assertNull(map.ceilingKey(6));

        // 3. After sealing the map, ceilingKey must still behave identically.
        map.seal(); // prevents further modifications but should not affect read‑only operations.
        assertEquals(Integer.valueOf(3), map.ceilingKey(2));
        assertEquals(Integer.valueOf(3), map.ceilingKey(3));
        assertNull(map.ceilingKey(6));

        // 4. Edge case – null key should throw NullPointerException (TreeMap behavior).
        try {
            map.ceilingKey(null);
            fail("Expected NullPointerException for null key");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
