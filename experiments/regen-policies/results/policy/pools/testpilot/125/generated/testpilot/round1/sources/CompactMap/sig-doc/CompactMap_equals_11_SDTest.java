package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class CompactMap_equals_11_SDTest {

    @Test
    public void testEquals() {
        // --- basic equality with another CompactMap having the same entries ---
        CompactMap<Integer, String> mapA = new CompactMap<>();
        mapA.put(1, "one");
        mapA.put(2, "two");

        CompactMap<Integer, String> mapB = new CompactMap<>();
        mapB.put(2, "two");
        mapB.put(1, "one"); // order different on purpose

        assertTrue("Two CompactMaps with identical mappings should be equal", mapA.equals(mapB));
        assertTrue("Equality should be symmetric", mapB.equals(mapA));

        // --- inequality when a value differs ---
        CompactMap<Integer, String> mapC = new CompactMap<>();
        mapC.put(1, "ONE"); // different case
        mapC.put(2, "two");

        assertFalse("Maps differing by at least one value must not be equal", mapA.equals(mapC));

        // --- inequality when a key is missing ---
        CompactMap<Integer, String> mapD = new CompactMap<>();
        mapD.put(1, "one"); // missing key 2

        assertFalse("Maps with different key sets must not be equal", mapA.equals(mapD));

        // --- comparison with null ---
        assertFalse("A map must not be equal to null", mapA.equals(null));

        // --- comparison with a non‑Map object ---
        assertFalse("A map must not be equal to an object of a different type", mapA.equals("not a map"));

        // --- equality with a standard java.util.Map implementation having the same entries ---
        Map<Integer, String> hashMap = new HashMap<>();
        hashMap.put(1, "one");
        hashMap.put(2, "two");

        assertTrue("CompactMap should be equal to any Map with the same entries", mapA.equals(hashMap));
        assertTrue("Equality should be symmetric with a HashMap", hashMap.equals(mapA));

        // --- reflexivity ---
        assertTrue("A map must be equal to itself", mapA.equals(mapA));
    }
}
