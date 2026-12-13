package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.TreeMap;

/**
 * Tests for {@link SealableNavigableMap#pollFirstEntry()}.
 */
public class SealableNavigableMap_pollFirstEntry_34_SBTest {

    @Test
    public void testPollFirstEntry() {
        // Create a SealableNavigableMap backed by a TreeMap and populate it.
        SealableNavigableMap<Integer, String> map =
                new SealableNavigableMap<Integer, String>(new TreeMap<Integer, String>());
        map.put(2, "b");
        map.put(1, "a");
        map.put(3, "c");

        // Verify that pollFirstEntry returns the lowest‑key entry and removes it.
        Map.Entry<Integer, String> first = map.pollFirstEntry();
        assertNotNull("First entry should not be null", first);
        assertEquals("Key of first entry should be 1", Integer.valueOf(1), first.getKey());
        assertEquals("Value of first entry should be \"a\"", "a", first.getValue());
        assertEquals("Map size should be reduced after pollFirstEntry", 2, map.size());

        // Seal the map and ensure that further calls to pollFirstEntry throw IllegalStateException.
        // The seal operation is defined in the Sealable interface; cast to that interface to invoke it.
        ((Sealable) map).seal();

        try {
            map.pollFirstEntry();
            fail("Expected IllegalStateException when calling pollFirstEntry on a sealed map");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes.
        }
    }
}
