package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.util.concurrent.ConcurrentNavigableMap;

import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_subMap_7_SBUTest {

    @Test
    public void testSubMap() {
        // Create a null‑safe concurrent navigable map and populate it
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);
        map.put("D", 4);
        map.put("E", 5);

        // subMap should be inclusive of the lower bound and exclusive of the upper bound
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("B", "D");

        // Verify the view contains the expected keys and values
        assertEquals("Sub‑map should contain exactly two entries", 2, sub.size());
        assertTrue("Sub‑map must contain key \"B\"", sub.containsKey("B"));
        assertTrue("Sub‑map must contain key \"C\"", sub.containsKey("C"));
        assertFalse("Sub‑map must not contain key \"D\"", sub.containsKey("D"));
        assertFalse("Sub‑map must not contain key \"A\"", sub.containsKey("A"));

        assertEquals(Integer.valueOf(2), sub.get("B"));
        assertEquals(Integer.valueOf(3), sub.get("C"));

        // Changes in the sub‑map must be reflected in the original map (view semantics)
        sub.remove("B");
        assertFalse("Removal from sub‑map must affect original map", map.containsKey("B"));
        assertEquals("Original map size should shrink accordingly", 4, map.size());

        // Adding a key outside the sub‑map range must not appear in the sub‑map
        map.put("F", 6);
        assertFalse("Key \"F\" is outside the sub‑map range", sub.containsKey("F"));
        assertEquals("Sub‑map size should remain unchanged after out‑of‑range addition", 1, sub.size());

        // Adding a key within the sub‑map range via the original map must appear in the sub‑map
        map.put("B", 22);
        assertTrue("Key \"B\" re‑added to original map should re‑appear in sub‑map", sub.containsKey("B"));
        assertEquals(Integer.valueOf(22), sub.get("B"));

        // Verify that passing a null key throws IllegalArgumentException
        // (ConcurrentNavigableMapNullSafe only guarantees null‑safety for values, not keys)
        try {
            map.subMap(null, "C");
            fail("Expected IllegalArgumentException when fromKey is null");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        try {
            map.subMap("A", null);
            fail("Expected IllegalArgumentException when toKey is null");
        } catch (IllegalArgumentException ignored) {
            // expected
        }
    }
}
