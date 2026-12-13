package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.SortedMap;
import java.util.Map;

public class SealableNavigableMap_subMap_28_SBTest {

    @Test
    public void testSubMap() {
        // Create a SealableNavigableMap and populate it with ordered keys
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>();
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        map.put(4, "four");
        map.put(5, "five");

        // Obtain a sub‑map from key 2 (inclusive) to key 4 (exclusive)
        SortedMap<Integer, String> sub = map.subMap(2, 4);

        // Verify that the sub‑map contains exactly the expected entries
        assertEquals("Sub‑map should contain 2 entries", 2, sub.size());
        assertTrue("Sub‑map should contain key 2", sub.containsKey(2));
        assertTrue("Sub‑map should contain key 3", sub.containsKey(3));
        assertFalse("Sub‑map should not contain key 4 (exclusive)", sub.containsKey(4));
        assertEquals("Value for key 2 should be 'two'", "two", sub.get(2));
        assertEquals("Value for key 3 should be 'three'", "three", sub.get(3));

        // Modifying the sub‑map should affect the original map
        sub.remove(2);
        assertFalse("Original map should no longer contain key 2 after removal via sub‑map", map.containsKey(2));
        assertEquals("Sub‑map size should now be 1 after removal", 1, sub.size());

        // Adding a new entry through the sub‑map should be reflected in the original map
        sub.put(3, "THREE"); // replace existing value
        sub.put(4, "four");  // this key is the upper bound and should be allowed because subMap is a view
        // However, according to the contract of subMap(fromKey, toKey) the toKey is exclusive,
        // so putting the upper bound should throw IllegalArgumentException.
        // We verify that the map enforces this rule.
        try {
            sub.put(4, "four");
            fail("Putting the exclusive upper bound key should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected behavior
        }

        // Ensure the original map still reflects the change to key 3
        assertEquals("Original map should reflect updated value for key 3", "THREE", map.get(3));
    }
}
