package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link SealableMap#equals(Object)}.
 */
public class SealableMap_equals_1_STest {

    @Test
    public void testEquals() {
        // Create two identical SealableMap instances
        SealableMap<String, Integer> map1 = new SealableMap<>();
        map1.put("a", 1);
        map1.put("b", 2);

        SealableMap<String, Integer> map2 = new SealableMap<>();
        map2.put("a", 1);
        map2.put("b", 2);

        // Equality should be true for identical content
        assertTrue("Two maps with same entries should be equal", map1.equals(map2));
        assertTrue("Symmetric equality should hold", map2.equals(map1));

        // Equality should also succeed when compared to a plain HashMap with the same entries
        Map<String, Integer> plainMap = new HashMap<>();
        plainMap.put("a", 1);
        plainMap.put("b", 2);
        assertTrue("SealableMap should be equal to a regular Map with same entries", map1.equals(plainMap));

        // Seal one of the maps – the sealed flag must not affect equality
        map2.seal();
        assertTrue("Sealed map should still be equal to an unsealed map with same entries", map1.equals(map2));

        // Different content – should not be equal
        SealableMap<String, Integer> map3 = new SealableMap<>();
        map3.put("a", 1);
        assertFalse("Maps with different entries must not be equal", map1.equals(map3));

        // Null comparison – must be false
        assertFalse("Map must not be equal to null", map1.equals(null));

        // Different type – must be false
        assertFalse("Map must not be equal to an object of another type", map1.equals("some string"));
    }
}
