package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.TreeMap;

/**
 * Tests the {@code hashCode()} implementation of {@link SealableNavigableMap}.
 * The test avoids using the sealing functionality because the current version of
 * {@code SealableNavigableMap} does not expose a {@code seal()} method.
 */
public class SealableNavigableMap_hashCode_2_STest {

    @Test
    public void testHashCode() {
        // Create a SealableNavigableMap and populate it
        SealableNavigableMap<String, Integer> sealedMap = new SealableNavigableMap<String, Integer>();
        sealedMap.put("a", 1);
        sealedMap.put("b", 2);
        sealedMap.put("c", 3);

        // Compute its hash code
        int sealedHash = sealedMap.hashCode();

        // Create a regular TreeMap with the same entries and compare hash codes
        Map<String, Integer> regularMap = new TreeMap<String, Integer>();
        regularMap.put("a", 1);
        regularMap.put("b", 2);
        regularMap.put("c", 3);
        int regularHash = regularMap.hashCode();

        // The hash codes must be equal because the underlying data is identical
        assertEquals(
                "Hash code of sealed map should match hash code of regular map with same entries",
                regularHash,
                sealedHash
        );

        // Verify that a map with different content yields a different hash code (most likely)
        SealableNavigableMap<String, Integer> differentMap = new SealableNavigableMap<String, Integer>();
        differentMap.put("x", 9);
        differentMap.put("y", 8);
        int differentHash = differentMap.hashCode();

        assertNotEquals(
                "Hash code should differ for maps with different entries",
                sealedHash,
                differentHash
        );
    }
}
