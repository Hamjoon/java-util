package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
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
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>();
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
        SealableNavigableMap<Integer, String> empty = new SealableNavigableMap<>();
        assertNull("firstEntry() should return null for an empty map", empty.firstEntry());

        // ----- sealed map (still readable) ------------------------------------
        map.seal(); // make the map immutable; reading should still work
        Map.Entry<Integer, String> sealedFirst = map.firstEntry();
        assertNotNull("firstEntry() should still work after sealing", sealedFirst);
        assertEquals(Integer.valueOf(2), sealedFirst.getKey());
        assertEquals("two", sealedFirst.getValue());
    }
}
