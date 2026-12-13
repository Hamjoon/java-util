package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeMap;
import java.util.NavigableMap;

/**
 * Tests for {@link SealableNavigableMap#lowerKey(Object)}.
 */
public class SealableNavigableMap_lowerKey_16_SBTest {

    @Test
    public void testLowerKey() {
        // Create a SealableNavigableMap backed by a TreeMap (natural ordering)
        NavigableMap<Integer, String> backing = new TreeMap<>();
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(backing);

        // Populate the map
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // Normal (non‑sealed) behavior
        assertEquals("lowerKey(4) should return 3", Integer.valueOf(3), map.lowerKey(4));
        assertEquals("lowerKey(5) should return 3 (strictly lower)", Integer.valueOf(3), map.lowerKey(5));
        assertNull("lowerKey(1) should return null because there is no lower key", map.lowerKey(1));
        assertNull("lowerKey(0) should return null because there is no lower key", map.lowerKey(0));

        // Verify that a null argument throws NPE (TreeMap behavior)
        try {
            map.lowerKey(null);
            fail("lowerKey(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }

        // Seal the map and ensure read‑only operations still work
        map.seal();

        // After sealing, lowerKey must still return the same results
        assertEquals("After sealing, lowerKey(4) should still return 3", Integer.valueOf(3), map.lowerKey(4));
        assertNull("After sealing, lowerKey(1) should still return null", map.lowerKey(1));
    }
}
