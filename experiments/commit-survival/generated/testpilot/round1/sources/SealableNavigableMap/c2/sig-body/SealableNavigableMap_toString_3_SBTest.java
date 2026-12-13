package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.TreeMap;

/**
 * Tests the {@code toString()} implementation of {@link SealableNavigableMap}.
 * The method should delegate to the underlying {@code NavigableMap}'s {@code toString()}
 * both before and after the map is sealed.
 */
public class SealableNavigableMap_toString_3_SBTest {

    @Test
    public void testToString() {
        // Create a SealableNavigableMap and populate it.
        SealableNavigableMap<String, Integer> sealableMap = new SealableNavigableMap<>();
        sealableMap.put("a", 1);
        sealableMap.put("b", 2);
        sealableMap.put("c", 3);

        // Build an equivalent TreeMap that represents the expected string representation.
        TreeMap<String, Integer> expectedMap = new TreeMap<>();
        expectedMap.put("a", 1);
        expectedMap.put("b", 2);
        expectedMap.put("c", 3);

        // Verify that toString() matches the underlying map's toString().
        assertEquals("toString should reflect the underlying map before sealing",
                expectedMap.toString(),
                sealableMap.toString());

        // Seal the map and verify that toString() still reflects the same underlying map.
        sealableMap.seal();
        assertEquals("toString should still reflect the underlying map after sealing",
                expectedMap.toString(),
                sealableMap.toString());
    }
}
