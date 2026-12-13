package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.SortedMap;

/**
 * Fixed test for {@link SealableNavigableMap#subMap(Object, Object)}.
 * The original test failed because the diamond operator (<>)
 * could not infer the generic type arguments for {@code SealableNavigableMap}.
 * The fix is to supply the type arguments explicitly when constructing the map.
 */
public class SealableNavigableMap_subMap_28_STest {

    @Test
    @SuppressWarnings("unchecked")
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

        // The sub‑map should contain exactly the keys 2 and 3
        assertEquals("Sub‑map should contain exactly two entries", 2, sub.size());
        assertTrue("Sub‑map should contain key 2", sub.containsKey(2));
        assertTrue("Sub‑map should contain key 3", sub.containsKey(3));
        assertFalse("Sub‑map should not contain key 4 (exclusive upper bound)", sub.containsKey(4));
        assertEquals("Value for key 2 should be 'two'", "two", sub.get(2));

        // Modifying the sub‑map must affect the original map because it is a view
        sub.put(2, "TWO");
        assertEquals("Original map should reflect change made through sub‑map", "TWO", map.get(2));

        // Removing an entry via the sub‑map must also remove it from the original map
        sub.remove(3);
        assertFalse("Original map should no longer contain key 3 after removal via sub‑map", map.containsKey(3));
        assertEquals("Original map size should be reduced after removal", 4, map.size());

        // Verify that an illegal range (fromKey > toKey) throws IllegalArgumentException
        try {
            map.subMap(4, 2);
            fail("Expected IllegalArgumentException when fromKey > toKey");
        } catch (IllegalArgumentException expected) {
            // Expected exception – test passes
        }
    }
}
