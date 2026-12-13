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

        // -------------------------------------------------
        // 1) Test exclusive headMap BEFORE any mutations
        // -------------------------------------------------
        NavigableMap<Integer, String> headExclusive = sealableMap.headMap(2, false);
        // Should contain only key 1
        assertEquals("Exclusive headMap should contain 1 entry", 1, headExclusive.size());
        assertTrue("Exclusive headMap should contain key 1", headExclusive.containsKey(1));
        assertFalse("Exclusive headMap should not contain key 2", headExclusive.containsKey(2));
        assertFalse("Exclusive headMap should not contain key 3", headExclusive.containsKey(3));

        // Mutate the exclusive headMap and verify the change propagates
        headExclusive.remove(1);
        assertFalse("After removal, original map should no longer contain key 1", sealableMap.containsKey(1));
        assertEquals("Original map size should now be 2", 2, sealableMap.size());

        headExclusive.put(0, "zero");
        assertTrue("Original map should now contain key 0", sealableMap.containsKey(0));
        assertEquals("Value for key 0 should be 'zero'", "zero", sealableMap.get(0));

        // -------------------------------------------------
        // 2) Test inclusive headMap AFTER the above mutations
        // -------------------------------------------------
        NavigableMap<Integer, String> headInclusive = sealableMap.headMap(2, true);
        // Current keys in the underlying map are 0,2,3
        // Inclusive headMap up to 2 should contain 0 and 2
        assertEquals("Inclusive headMap should contain 2 entries", 2, headInclusive.size());
        assertTrue("Inclusive headMap should contain key 0", headInclusive.containsKey(0));
        assertTrue("Inclusive headMap should contain key 2", headInclusive.containsKey(2));
        assertFalse("Inclusive headMap should not contain key 3", headInclusive.containsKey(3));

        // Mutate the inclusive headMap and verify propagation
        headInclusive.remove(0);
        assertFalse("After removal, original map should no longer contain key 0", sealableMap.containsKey(0));
        assertEquals("Original map size should now be 2 (keys 2 and 3)", 2, sealableMap.size());
    }
}
