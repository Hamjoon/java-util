package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link CompactMap#equals(Object)}.
 */
public class CompactMap_equals_11_STest {

    @Test
    public void testEquals() {
        // Create two CompactMap instances with identical content, including a null key.
        CompactMap<String, Integer> mapA = new CompactMap<>();
        mapA.put("one", 1);
        mapA.put("two", 2);
        mapA.put(null, 99);

        CompactMap<String, Integer> mapB = new CompactMap<>();
        mapB.put("one", 1);
        mapB.put("two", 2);
        mapB.put(null, 99);

        // Reflexive: an object must equal itself.
        assertTrue("CompactMap should be equal to itself", mapA.equals(mapA));

        // Symmetric and content‑based equality.
        assertTrue("CompactMaps with identical entries should be equal", mapA.equals(mapB));
        assertTrue("Equality must be symmetric", mapB.equals(mapA));

        // Changing a value makes the maps unequal.
        mapB.put("two", 22);
        assertFalse("Maps with different values should not be equal", mapA.equals(mapB));
        assertFalse("Equality must be symmetric when values differ", mapB.equals(mapA));

        // Null comparison.
        assertFalse("CompactMap should not be equal to null", mapA.equals(null));

        // Different type comparison – CompactMap treats any Map with the same entries as equal.
        Map<String, Integer> plainMap = new HashMap<>();
        plainMap.put("one", 1);
        plainMap.put("two", 2);
        plainMap.put(null, 99);
        assertTrue("CompactMap should be equal to another Map implementation with identical entries", mapA.equals(plainMap));
        assertTrue("Equality should be symmetric with another Map implementation", plainMap.equals(mapA));

        // Different size comparison.
        CompactMap<String, Integer> mapC = new CompactMap<>();
        mapC.put("one", 1);
        mapC.put(null, 99);
        assertFalse("Maps with different sizes should not be equal", mapA.equals(mapC));
    }
}
