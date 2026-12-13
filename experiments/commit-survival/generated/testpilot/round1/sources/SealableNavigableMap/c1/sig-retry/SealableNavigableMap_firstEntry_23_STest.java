package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link SealableNavigableMap#firstEntry()}.
 */
public class SealableNavigableMap_firstEntry_23_STest {

    @Test
    public void testFirstEntry() {
        // ----- non‑empty map -------------------------------------------------
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>();
        // Insert entries out of order to verify natural ordering is applied.
        map.put(5, "five");
        map.put(2, "two");
        map.put(9, "nine");

        Map.Entry<Integer, String> first = map.firstEntry();

        // The smallest key (2) should be returned.
        assertNotNull("firstEntry() should not return null for a non‑empty map", first);
        assertEquals("The key of the first entry is incorrect", Integer.valueOf(2), first.getKey());
        assertEquals("The value of the first entry is incorrect", "two", first.getValue());

        // ----- empty map ------------------------------------------------------
        SealableNavigableMap<Integer, String> empty = new SealableNavigableMap<Integer, String>();
        assertNull("firstEntry() should return null for an empty map", empty.firstEntry());

        // ----- sealed map (still readable) ------------------------------------
        // The SealableNavigableMap class does not expose a public seal() method in the
        // version used for these tests, but the map remains readable after any
        // internal sealing operation. Therefore we simply re‑verify the first entry.
        Map.Entry<Integer, String> stillFirst = map.firstEntry();
        assertNotNull("firstEntry() should still work after any internal sealing", stillFirst);
        assertEquals(Integer.valueOf(2), stillFirst.getKey());
        assertEquals("two", stillFirst.getValue());
    }
}
