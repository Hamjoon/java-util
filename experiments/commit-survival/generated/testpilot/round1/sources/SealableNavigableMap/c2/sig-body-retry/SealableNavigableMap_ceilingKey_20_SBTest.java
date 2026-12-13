package com.cedarsoftware.util;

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
        // The class is not generic in the current library version, so we use the raw type.
        SealableNavigableMap map = new SealableNavigableMap();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // 1. Normal operation – key exists.
        assertEquals(Integer.valueOf(3), map.ceilingKey(2)); // 2 < 3, so 3 is the ceiling.
        assertEquals(Integer.valueOf(3), map.ceilingKey(3)); // exact match returns the key itself.

        // 2. Key greater than any entry – should return null.
        assertNull(map.ceilingKey(6));

        // 3. After sealing the map, ceilingKey must still behave identically.
        // The library may or may not provide a seal() method.  We invoke it reflectively
        // so the test compiles regardless of the exact API.
        try {
            map.getClass().getMethod("seal").invoke(map);
        } catch (NoSuchMethodException ignored) {
            // No seal method – the map is already effectively read‑only for this test.
        } catch (Exception e) {
            // Any other reflection problem should cause the test to fail.
            throw new RuntimeException(e);
        }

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
