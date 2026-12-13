package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.TreeMap;

/**
 * Tests for {@link SealableNavigableMap#lowerKey(Object)}.
 */
public class SealableNavigableMap_lowerKey_16_SBTest {

    @Test
    public void testLowerKey() {
        // Create a SealableNavigableMap backed by a TreeMap and populate it.
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(new TreeMap<>());
        map.put(10, "ten");
        map.put(20, "twenty");
        map.put(30, "thirty");

        // Normal operation: key is greater than some entries.
        assertEquals(Integer.valueOf(20), map.lowerKey(25));
        assertEquals(Integer.valueOf(10), map.lowerKey(15));

        // lowerKey returns null when there is no smaller key.
        assertNull(map.lowerKey(10));

        // When the exact key exists, lowerKey still returns the next lower entry.
        assertEquals(Integer.valueOf(20), map.lowerKey(21));

        // Seal the map and verify that read‑only operations still work.
        map.seal();
        assertEquals(Integer.valueOf(20), map.lowerKey(25));

        // lowerKey should throw NPE for a null argument (consistent with NavigableMap contract).
        try {
            map.lowerKey(null);
            fail("Expected NullPointerException when key is null");
        } catch (NullPointerException expected) {
            // expected behavior
        }
    }
}
