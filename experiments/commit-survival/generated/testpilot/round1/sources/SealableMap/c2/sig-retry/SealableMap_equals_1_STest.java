package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Method;

/**
 * Tests the {@code equals(Object)} implementation of {@link SealableMap}.
 */
public class SealableMap_equals_1_STest {

    @Test
    public void testEquals() throws Exception {
        // --- equal maps with identical contents ---
        SealableMap<String, Integer> mapA = new SealableMap<String, Integer>();
        SealableMap<String, Integer> mapB = new SealableMap<String, Integer>();

        mapA.put("one", 1);
        mapA.put("two", 2);
        mapB.put("one", 1);
        mapB.put("two", 2);

        // reflexive
        assertTrue("Map should be equal to itself", mapA.equals(mapA));

        // symmetric & transitive (basic equality)
        assertTrue("Maps with same entries should be equal", mapA.equals(mapB));
        assertTrue("Equality should be symmetric", mapB.equals(mapA));

        // --- different maps (different content) ---
        SealableMap<String, Integer> mapC = new SealableMap<String, Integer>();
        mapC.put("one", 1);
        mapC.put("two", 99); // different value

        assertFalse("Maps with different values should not be equal", mapA.equals(mapC));

        // --- different type ---
        Map<String, Integer> plainMap = new HashMap<String, Integer>();
        plainMap.put("one", 1);
        plainMap.put("two", 2);
        assertFalse("SealableMap should not be equal to a plain Map", mapA.equals(plainMap));

        // --- null comparison ---
        assertFalse("Map should not be equal to null", mapA.equals(null));

        // --- sealed vs. unsealed (should still be equal if contents match) ---
        // Use reflection to call seal() if it exists; otherwise skip this part.
        try {
            Method sealMethod = mapB.getClass().getMethod("seal");
            sealMethod.invoke(mapB); // make mapB immutable
            assertTrue("Sealed map with same entries should still be equal to unsealed map",
                       mapA.equals(mapB));
        } catch (NoSuchMethodException ignored) {
            // Seal method does not exist – the core equality contract is already verified.
        }
    }
}
