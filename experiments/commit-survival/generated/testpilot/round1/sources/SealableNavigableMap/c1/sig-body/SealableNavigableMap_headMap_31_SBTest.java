package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.function.Supplier;

public class SealableNavigableMap_headMap_31_SBTest {

    @Test
    public void testHeadMap() {
        // Prepare a backing TreeMap with known ordering
        TreeMap<Integer, String> backing = new TreeMap<>();
        backing.put(1, "a");
        backing.put(2, "b");
        backing.put(3, "c");

        // Supplier that always reports the map as NOT sealed
        Supplier<Boolean> notSealed = () -> Boolean.FALSE;

        // Wrap the backing map with SealableNavigableMap
        SealableNavigableMap<Integer, String> sealableMap = new SealableNavigableMap<>(backing, notSealed);

        // ----- inclusive = true -----
        NavigableMap<Integer, String> headInclusive = sealableMap.headMap(2, true);
        // Should contain keys 1 and 2
        assertEquals("Inclusive headMap should contain 2 entries", 2, headInclusive.size());
        assertTrue("Inclusive headMap should contain key 1", headInclusive.containsKey(1));
        assertTrue("Inclusive headMap should contain key 2", headInclusive.containsKey(2));
        assertFalse("Inclusive headMap should not contain key 3", headInclusive.containsKey(3));

        // Mutate the headMap and verify the change propagates to the original map
        headInclusive.remove(1);
        assertFalse("After removal, original map should no longer contain key 1", sealableMap.containsKey(1));
        assertEquals("Original map size should now be 2", 2, sealableMap.size());

        // ----- inclusive = false -----
        NavigableMap<Integer, String> headExclusive = sealableMap.headMap(2, false);
        // Should contain only key 1 (since key 2 was removed above, only key 3 remains in original)
        assertEquals("Exclusive headMap should contain 1 entry", 1, headExclusive.size());
        assertTrue("Exclusive headMap should contain key 1", headExclusive.containsKey(1));
        assertFalse("Exclusive headMap should not contain key 2", headExclusive.containsKey(2));
        assertFalse("Exclusive headMap should not contain key 3", headExclusive.containsKey(3));

        // Verify that modifications on the exclusive headMap affect the original map
        headExclusive.put(0, "zero");
        assertTrue("Original map should now contain key 0", sealableMap.containsKey(0));
        assertEquals("Value for key 0 should be 'zero'", "zero", sealableMap.get(0));
    }
}
