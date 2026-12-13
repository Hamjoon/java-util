package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.SortedMap;
import java.util.NavigableMap;

public class SealableNavigableMap_subMap_28_STest {

    @Test
    public void testSubMap() {
        // Create a SealableNavigableMap and populate it with ordered keys
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<Integer, String>();
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        map.put(4, "four");
        map.put(5, "five");

        // Obtain a sub‑map view from key 2 (inclusive) to key 4 (exclusive)
        SortedMap<Integer, String> sub = map.subMap(2, 4);

        // Verify that the sub‑map contains exactly the expected entries
        assertEquals("Sub‑map should contain 2 entries", 2, sub.size());
        assertTrue("Sub‑map should contain key 2", sub.containsKey(2));
        assertTrue("Sub‑map should contain key 3", sub.containsKey(3));
        assertFalse("Sub‑map should not contain key 4 (exclusive)", sub.containsKey(4));
        assertEquals("Value for key 2 should be 'two'", "two", sub.get(2));
        assertEquals("Value for key 3 should be 'three'", "three", sub.get(3));

        // Modifying the sub‑map must affect the original map (since it is a view)
        sub.put(2, "TWO");
        assertEquals("Original map must reflect change made through sub‑map", "TWO", map.get(2));
        assertEquals("Sub‑map must reflect the updated value", "TWO", sub.get(2));

        // Seal the original map – the sub‑map should become sealed as well
        ((Sealable) map).seal();

        // Any attempt to modify the sealed sub‑map must throw IllegalStateException
        try {
            sub.put(3, "THREE");
            fail("Expected IllegalStateException when modifying a sealed sub‑map");
        } catch (IllegalStateException expected) {
            // expected exception
        }

        // Verify that the original map remains unchanged after the failed modification
        assertEquals("Original map must retain original value for key 3", "three", map.get(3));
        assertEquals("Sub‑map must retain original value for key 3", "three", sub.get(3));

        // Also verify that the sub‑map still reports the correct size after sealing
        assertEquals("Sub‑map size should still be 2 after sealing", 2, sub.size());

        // Ensure the sub‑map view is still a NavigableMap (implementation detail)
        assertTrue("sub should be instance of NavigableMap", sub instanceof NavigableMap);
    }
}
