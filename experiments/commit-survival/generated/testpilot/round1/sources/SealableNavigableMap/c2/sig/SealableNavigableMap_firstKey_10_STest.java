package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NoSuchElementException;

public class SealableNavigableMap_firstKey_10_STest {

    @Test
    public void testFirstKey() {
        // 1. Verify firstKey returns the lowest key in a populated map
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>();
        map.put(5, "five");
        map.put(2, "two");
        map.put(9, "nine");
        assertEquals("The first (lowest) key should be 2", Integer.valueOf(2), map.firstKey());

        // 2. Verify firstKey still works after the map is sealed (made immutable)
        map.seal();   // make the map read‑only
        assertEquals("After sealing, the first key should remain 2", Integer.valueOf(2), map.firstKey());

        // 3. Verify that calling firstKey on an empty SealableNavigableMap throws NoSuchElementException
        SealableNavigableMap<Integer, String> empty = new SealableNavigableMap<>();
        try {
            empty.firstKey();
            fail("Calling firstKey() on an empty map should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // Expected exception – test passes
        }
    }
}
