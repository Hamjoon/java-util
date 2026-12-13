package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.function.Supplier;

public class SealableNavigableMap_subMap_29_SBTest {

    @Test
    public void testSubMap() {
        // ----- set up a mutable underlying map -----
        TreeMap<Integer, String> base = new TreeMap<>();
        base.put(1, "one");
        base.put(2, "two");
        base.put(3, "three");
        base.put(4, "four");

        // Supplier that reports the map is NOT sealed
        Supplier<Boolean> notSealed = () -> false;

        // Create the SealableNavigableMap wrapper
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(base, notSealed);

        // ----- test subMap with inclusive/exclusive flags -----
        NavigableMap<Integer, String> sub = map.subMap(2, true, 4, false);
        // The sub‑map should contain keys 2 and 3 only
        assertEquals("Sub‑map size should be 2", 2, sub.size());
        assertTrue("Sub‑map should contain key 2", sub.containsKey(2));
        assertTrue("Sub‑map should contain key 3", sub.containsKey(3));
        assertFalse("Sub‑map should not contain key 4", sub.containsKey(4));

        // The returned sub‑map must also be a SealableNavigableMap
        assertTrue("subMap should be a SealableNavigableMap",
                sub instanceof SealableNavigableMap);

        // Modifications through the sub‑map must affect the underlying map
        sub.remove(2);
        assertFalse("Base map should no longer contain key 2 after removal via subMap",
                base.containsKey(2));
        assertFalse("Sub‑map should no longer contain key 2 after removal",
                sub.containsKey(2));

        // Adding a key outside the sub‑map range should not appear in the sub‑map
        base.put(5, "five");
        assertFalse("Sub‑map should not contain newly added out‑of‑range key 5",
                sub.containsKey(5));

        // ----- test sealed behaviour on a sub‑map -----
        Supplier<Boolean> sealed = () -> true;
        SealableNavigableMap<Integer, String> sealedMap = new SealableNavigableMap<>(base, sealed);
        NavigableMap<Integer, String> sealedSub = sealedMap.subMap(1, true, 3, true);

        // The sealed sub‑map must also be a SealableNavigableMap
        assertTrue("sealed subMap should be a SealableNavigableMap",
                sealedSub instanceof SealableNavigableMap);

        // Any mutating operation on a sealed sub‑map must throw UnsupportedOperationException
        try {
            sealedSub.put(6, "six");
            fail("Expected UnsupportedOperationException when putting into a sealed subMap");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        try {
            sealedSub.remove(1);
            fail("Expected UnsupportedOperationException when removing from a sealed subMap");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }
}
