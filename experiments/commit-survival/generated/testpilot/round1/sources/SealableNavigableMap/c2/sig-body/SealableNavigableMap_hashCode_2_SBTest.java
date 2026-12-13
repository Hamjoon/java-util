package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;

import java.util.NavigableMap;
import java.util.TreeMap;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code hashCode()} implementation of {@link SealableNavigableMap}.
 * The method simply delegates to the underlying {@code NavigableMap}'s {@code hashCode()},
 * so the test verifies that delegation works both before and after the map is sealed.
 */
public class SealableNavigableMap_hashCode_2_SBTest {

    @Test
    public void testHashCode() {
        // Build a regular NavigableMap with known contents.
        NavigableMap<String, Integer> reference = new TreeMap<>();
        reference.put("alpha", 1);
        reference.put("beta", 2);
        reference.put("gamma", 3);

        // Create a SealableNavigableMap and populate it with the same entries.
        SealableNavigableMap<String, Integer> sealable = new SealableNavigableMap<>();
        sealable.putAll(reference);

        // The hashCode of the sealable map should equal the hashCode of the reference map.
        int expectedHash = reference.hashCode();
        int actualHash = sealable.hashCode();
        assertEquals("Hash code should match the underlying map before sealing", expectedHash, actualHash);

        // Seal the map – this should not affect the hash code calculation.
        sealable.seal();

        int postSealHash = sealable.hashCode();
        assertEquals("Hash code should remain unchanged after sealing", expectedHash, postSealHash);
    }
}
