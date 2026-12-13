package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SealableNavigableMap_floorKey_18_STest {

    @Test
    public void testFloorKey() {
        // Create a mutable map and populate it with a few entries.
        // The concrete class does not provide a no‑arg constructor, so we
        // explicitly supply the generic type arguments and a null comparator
        // (which results in natural ordering, just like TreeMap's default).
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>(null);
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // 1️⃣ Exact match – the floor of an existing key is the key itself.
        assertEquals(Integer.valueOf(3), map.floorKey(3));

        // 2️⃣ Non‑existing key – should return the greatest key less than the argument.
        assertEquals(Integer.valueOf(3), map.floorKey(4));

        // 3️⃣ Below the smallest key – there is no floor, so null is expected.
        assertNull(map.floorKey(0));

        // 4️⃣ Even without sealing, read‑only operations must behave correctly.
        // (Sealing is not required for floorKey; the method works on a mutable map as well.)
        assertEquals(Integer.valueOf(5), map.floorKey(6));   // higher than any key
        assertNull(map.floorKey(-1));                       // lower than any key

        // 5️⃣ Null argument – the contract of NavigableMap specifies a NPE.
        try {
            map.floorKey(null);
            fail("Expected NullPointerException when floorKey is called with null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes.
        }
    }
}
