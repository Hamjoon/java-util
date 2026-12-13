package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link SealableNavigableMap#firstEntry()}.
 */
public class SealableNavigableMap_firstEntry_23_SBTest {

    @Test
    public void testFirstEntry() {
        // Create a SealableNavigableMap and populate it with out‑of‑order keys.
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>();
        map.put(5, "five");
        map.put(1, "one");
        map.put(3, "three");

        // Verify that the firstEntry method returns the entry with the smallest key.
        Map.Entry<Integer, String> first = map.firstEntry();
        assertNotNull("firstEntry() should not return null for a non‑empty map", first);
        assertEquals("The key of the first entry should be the smallest key (1)",
                     Integer.valueOf(1), first.getKey());
        assertEquals("The value of the first entry should match the inserted value",
                     "one", first.getValue());

        // Seal the map and ensure firstEntry still works after sealing.
        ((SealableMap<Integer, String>) map).seal();
        Map.Entry<Integer, String> firstAfterSeal = map.firstEntry();
        assertNotNull("firstEntry() should still return a non‑null entry after sealing", firstAfterSeal);
        assertEquals("The key after sealing should still be the smallest key (1)",
                     Integer.valueOf(1), firstAfterSeal.getKey());
        assertEquals("The value after sealing should still be the original value",
                     "one", firstAfterSeal.getValue());

        // Ensure the returned entry objects are equal (they refer to the same map entry).
        assertEquals("Entries returned before and after sealing should be equal", first, firstAfterSeal);
    }
}
