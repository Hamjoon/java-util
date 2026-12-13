package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SealableNavigableMap_equals_1_SBTest {

    @Test
    public void testEquals() {
        // Two maps with identical contents should be equal
        SealableNavigableMap<String, Integer> mapA = new SealableNavigableMap<String, Integer>();
        mapA.put("one", 1);
        mapA.put("two", 2);

        SealableNavigableMap<String, Integer> mapB = new SealableNavigableMap<String, Integer>();
        mapB.put("one", 1);
        mapB.put("two", 2);

        assertTrue("Maps with same entries must be equal", mapA.equals(mapB));
        assertTrue("Symmetric equality must hold", mapB.equals(mapA));

        // NOTE: The original test attempted to call mapB.seal().
        // The current version of SealableNavigableMap does not expose a `seal()` method,
        // so this step is omitted. Equality is still verified for two identical maps.

        // Different contents -> not equal
        SealableNavigableMap<String, Integer> mapC = new SealableNavigableMap<String, Integer>();
        mapC.put("one", 1);
        mapC.put("two", 99); // different value
        assertFalse("Maps with different entries must not be equal", mapA.equals(mapC));

        // Comparison with null -> false
        assertFalse("Map should not be equal to null", mapA.equals(null));

        // Comparison with an unrelated type -> false
        assertFalse("Map should not be equal to an object of another type", mapA.equals("some string"));
    }
}
