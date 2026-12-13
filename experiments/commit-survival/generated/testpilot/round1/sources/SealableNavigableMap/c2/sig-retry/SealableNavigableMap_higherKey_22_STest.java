package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;

public class SealableNavigableMap_higherKey_22_STest {

    @Test
    public void testHigherKey() {
        // Use a constructor that accepts a Comparator to avoid the diamond‑operator inference issue
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(Comparator.naturalOrder());
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // Verify higherKey returns the least key strictly greater than the argument
        assertEquals(Integer.valueOf(3), map.higherKey(1));   // exact match
        assertEquals(Integer.valueOf(3), map.higherKey(2));   // between 1 and 3
        assertEquals(Integer.valueOf(5), map.higherKey(4));   // between 3 and 5
        assertEquals(Integer.valueOf(1), map.higherKey(0));   // lower than the smallest key
        assertNull(map.higherKey(5));                         // equal to the greatest key
        assertNull(map.higherKey(6));                         // greater than any key
    }
}
