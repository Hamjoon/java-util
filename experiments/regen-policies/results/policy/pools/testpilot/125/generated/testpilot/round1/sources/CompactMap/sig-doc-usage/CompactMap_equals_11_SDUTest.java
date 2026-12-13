package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class CompactMap_equals_11_SDUTest {

    @Test
    public void testEquals() {
        // ---- basic equality with another CompactMap ----
        CompactMap<String, Integer> mapA = new CompactMap<>();
        mapA.put("one", 1);
        mapA.put("two", 2);
        mapA.put(null, null);               // include a null key/value pair

        CompactMap<String, Integer> mapB = new CompactMap<>();
        mapB.put("two", 2);
        mapB.put("one", 1);
        mapB.put(null, null);               // same null entry, different insertion order

        assertTrue("CompactMap should be equal to another CompactMap with same entries", mapA.equals(mapB));
        assertTrue("Equality should be symmetric", mapB.equals(mapA));

        // ---- equality with a standard HashMap ----
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("one", 1);
        hashMap.put("two", 2);
        hashMap.put(null, null);

        assertTrue("CompactMap should be equal to a HashMap with identical entries", mapA.equals(hashMap));
        assertTrue("HashMap should be equal to CompactMap with identical entries", hashMap.equals(mapA));

        // ---- inequality when a value differs ----
        CompactMap<String, Integer> mapC = new CompactMap<>();
        mapC.put("one", 1);
        mapC.put("two", 99);                 // different value
        mapC.put(null, null);

        assertFalse("CompactMap should not be equal when a value differs", mapA.equals(mapC));

        // ---- inequality when a key is missing ----
        CompactMap<String, Integer> mapD = new CompactMap<>();
        mapD.put("one", 1);
        // "two" entry omitted
        mapD.put(null, null);

        assertFalse("CompactMap should not be equal when a key is missing", mapA.equals(mapD));

        // ---- inequality with null argument ----
        assertFalse("CompactMap should not be equal to null", mapA.equals(null));

        // ---- inequality with an object of a different type ----
        assertFalse("CompactMap should not be equal to an object of a different class", mapA.equals("not a map"));

        // ---- equality with a LinkedHashMap preserving insertion order (order must not matter) ----
        Map<String, Integer> linkedMap = new LinkedHashMap<>();
        linkedMap.put("two", 2);
        linkedMap.put("one", 1);
        linkedMap.put(null, null);

        assertTrue("CompactMap should be equal to a LinkedHashMap with same entries regardless of order", mapA.equals(linkedMap));
    }
}
