package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.TreeMap;

/**
 * Tests the {@code toString()} implementation of {@link SealableNavigableMap}.
 */
public class SealableNavigableMap_toString_3_SBTest {

    @Test
    public void testToString() {
        // Create a SealableNavigableMap and populate it with a few entries.
        SealableNavigableMap<String, Integer> sealableMap = new SealableNavigableMap<>();
        sealableMap.put("b", 2);
        sealableMap.put("a", 1);
        sealableMap.put("c", 3);

        // Build a regular TreeMap with the same entries – its toString() is the reference.
        TreeMap<String, Integer> referenceMap = new TreeMap<>();
        referenceMap.put("b", 2);
        referenceMap.put("a", 1);
        referenceMap.put("c", 3);

        // Verify that SealableNavigableMap delegates to the underlying map's toString().
        assertEquals("SealabeNavigableMap.toString() should match the underlying map's string representation",
                     referenceMap.toString(),
                     sealableMap.toString());
    }
}
