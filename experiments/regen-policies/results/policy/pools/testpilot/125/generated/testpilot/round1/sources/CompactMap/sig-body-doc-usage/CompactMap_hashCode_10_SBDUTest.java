package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_hashCode_10_SBDUTest {

    @Test
    public void testHashCode() {
        // Empty map should have hash code 0
        CompactMap<String, Integer> emptyMap = new CompactMap<>();
        assertEquals("Empty map hashCode should be 0", 0, emptyMap.hashCode());

        // Single entry
        CompactMap<String, Integer> singleMap = new CompactMap<>();
        singleMap.put("a", 1);
        int expected = ("a".hashCode() ^ Integer.valueOf(1).hashCode());
        assertEquals("Single entry hashCode mismatch", expected, singleMap.hashCode());

        // Multiple entries – verify the sum of entry hash codes
        CompactMap<String, Integer> multiMap = new CompactMap<>();
        multiMap.put("a", 1);
        multiMap.put("b", 2);
        multiMap.put(null, null); // include a null key/value pair

        expected = 0;
        expected += ("a".hashCode() ^ Integer.valueOf(1).hashCode());
        expected += ("b".hashCode() ^ Integer.valueOf(2).hashCode());
        expected += (0 ^ 0); // null key/value contribute 0

        assertEquals("Multiple entries hashCode mismatch", expected, multiMap.hashCode());

        // Verify that another CompactMap with the same content yields the same hashCode
        CompactMap<String, Integer> copyMap = new CompactMap<>();
        copyMap.put("a", 1);
        copyMap.put("b", 2);
        copyMap.put(null, null);
        assertEquals("Identical maps should have identical hashCodes", multiMap.hashCode(), copyMap.hashCode());
    }
}
