package com.cedarsoftware.util;

import org.junit.Test;

import java.lang.reflect.Method;
import java.util.NavigableMap;
import java.util.TreeMap;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code hashCode()} implementation of {@link SealableNavigableMap}.
 * The method simply delegates to the underlying {@code NavigableMap}'s {@code hashCode()},
 * so the test verifies that delegation works both before and after the map is sealed.
 *
 * The original test failed because:
 *   1. {@code SealableNavigableMap} does not have a no‑arg constructor that can be
 *      instantiated with the diamond operator.
 *   2. The {@code seal()} method is not directly visible on the concrete class
 *      (it is defined in the {@code Sealable} interface).  To keep the test
 *      compilation‑stable we invoke it via reflection.
 */
public class SealableNavigableMap_hashCode_2_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Build a regular NavigableMap with known contents.
        NavigableMap<String, Integer> reference = new TreeMap<>();
        reference.put("alpha", 1);
        reference.put("beta", 2);
        reference.put("gamma", 3);

        // Create a SealableNavigableMap backed by a fresh TreeMap and populate it.
        SealableNavigableMap<String, Integer> sealable = new SealableNavigableMap<>(new TreeMap<>());
        sealable.putAll(reference);

        // The hashCode of the sealable map should equal the hashCode of the reference map.
        int expectedHash = reference.hashCode();
        int actualHash = sealable.hashCode();
        assertEquals("Hash code should match the underlying map before sealing",
                     expectedHash, actualHash);

        // Seal the map – this should not affect the hash code calculation.
        // The seal method is defined in the Sealable interface; we invoke it reflectively
        // to avoid a direct compile‑time dependency on that interface.
        Method sealMethod = sealable.getClass().getMethod("seal");
        sealMethod.invoke(sealable);

        int postSealHash = sealable.hashCode();
        assertEquals("Hash code should remain unchanged after sealing",
                     expectedHash, postSealHash);
    }
}
