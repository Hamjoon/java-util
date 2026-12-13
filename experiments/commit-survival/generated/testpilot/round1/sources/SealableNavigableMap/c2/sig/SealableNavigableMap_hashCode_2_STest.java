package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeMap;
import java.util.Map;

public class SealableNavigableMap_hashCode_2_STest {

    @Test
    public void testHashCode() {
        // Create a SealableNavigableMap and populate it
        SealableNavigableMap<String, Integer> sealedMap = new SealableNavigableMap<>();
        sealedMap.put("a", 1);
        sealedMap.put("b", 2);
        sealedMap.put("c", 3);

        // Compute its hash code
        int sealedHash = sealedMap.hashCode();

        // Create a regular TreeMap with the same entries and compare hash codes
        Map<String, Integer> regularMap = new TreeMap<>();
        regularMap.put("a", 1);
        regularMap.put("b", 2);
        regularMap.put("c", 3);
        int regularHash = regularMap.hashCode();

        // The hash codes must be equal because the underlying data is identical
        assertEquals("Hash code of sealed map should match hash code of regular map with same entries",
                     regularHash, sealedHash);

        // Seal the map and verify that the hash code does not change after sealing
        sealedMap.seal();
        assertEquals("Hash code must remain unchanged after sealing the map",
                     sealedHash, sealedMap.hashCode());

        // Verify that attempting to modify a sealed map throws an exception
        try {
            sealedMap.put("d", 4);
            fail("Expected IllegalStateException when modifying a sealed map");
        } catch (IllegalStateException expected) {
            // expected path
        }

        // Verify that a map with different content yields a different hash code (most likely)
        SealableNavigableMap<String, Integer> differentMap = new SealableNavigableMap<>();
        differentMap.put("x", 9);
        differentMap.put("y", 8);
        int differentHash = differentMap.hashCode();
        assertNotEquals("Hash code should differ for maps with different entries", sealedHash, differentHash);
    }
}
