package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SealableMap_equals_1_SBTest {

    @Test
    public void testEquals() {
        // Two SealableMap instances with identical contents should be equal
        SealableMap<String, Integer> map1 = new SealableMap<String, Integer>();
        SealableMap<String, Integer> map2 = new SealableMap<String, Integer>();
        map1.put("a", 1);
        map1.put("b", 2);
        map2.put("a", 1);
        map2.put("b", 2);
        assertTrue(map1.equals(map2));
        assertTrue(map2.equals(map1));

        // A SealableMap should be equal to a plain Map with the same entries
        Map<String, Integer> plainMap = new HashMap<>();
        plainMap.put("a", 1);
        plainMap.put("b", 2);
        assertTrue(map1.equals(plainMap));
        // HashMap's equals also treats any Map with the same entries as equal
        assertTrue(plainMap.equals(map1));

        // Different contents must yield inequality
        SealableMap<String, Integer> map3 = new SealableMap<String, Integer>();
        map3.put("a", 1);
        map3.put("c", 3);
        assertFalse(map1.equals(map3));

        // Equality with null must be false
        assertFalse(map1.equals(null));

        // Equality with an unrelated type must be false
        assertFalse(map1.equals("not a map"));
    }
}
