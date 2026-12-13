package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableNavigableMap_firstKey_10_SBTest {

    @Test
    public void testFirstKey() {
        // Create a mutable SealableNavigableMap and populate it with out‑of‑order keys
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>();
        map.put(5, "e");
        map.put(2, "b");
        map.put(9, "i");
        map.put(1, "a");
        map.put(3, "c");

        // The smallest key should be 1
        Integer first = map.firstKey();
        assertEquals(Integer.valueOf(1), first);

        // Remove the current smallest key and verify that firstKey updates correctly
        map.remove(1);
        Integer newFirst = map.firstKey();
        assertEquals(Integer.valueOf(2), newFirst);
    }
}
