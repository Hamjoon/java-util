package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Comparator;
import java.util.Map;

/**
 * Test for {@link SealableNavigableMap#pollLastEntry()} including the behavior after the map is sealed.
 */
public class SealableNavigableMap_pollLastEntry_35_STest {

    @Test
    public void testPollLastEntry() {
        // Create a mutable SealableNavigableMap (the default constructor requires a Comparator)
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(Comparator.naturalOrder());

        // Populate the map
        map.put(1, "one");
        map.put(3, "three");
        map.put(2, "two");

        // pollLastEntry should return the entry with the highest key (3)
        Map.Entry<Integer, String> lastEntry = map.pollLastEntry();
        assertNotNull("pollLastEntry should return a non‑null entry", lastEntry);
        assertEquals("Key of the last entry should be 3", Integer.valueOf(3), lastEntry.getKey());
        assertEquals("Value of the last entry should be \"three\"", "three", lastEntry.getValue());

        // The map should now contain only the remaining two entries
        assertEquals("Map size should be reduced after pollLastEntry", 2, map.size());
        assertNull("Key 3 should no longer be present", map.get(3));
        assertEquals("Key 1 should still map to \"one\"", "one", map.get(1));
        assertEquals("Key 2 should still map to \"two\"", "two", map.get(2));

        // Seal the map – further mutating operations should be prohibited.
        // The Sealable interface (implemented by SealableNavigableMap) defines the seal() method.
        ((com.cedarsoftware.util.Sealable) map).seal();

        // After sealing, pollLastEntry must throw UnsupportedOperationException
        try {
            map.pollLastEntry();
            fail("Expected UnsupportedOperationException when calling pollLastEntry on a sealed map");
        } catch (UnsupportedOperationException expected) {
            // Expected exception – test passes
        }
    }
}
