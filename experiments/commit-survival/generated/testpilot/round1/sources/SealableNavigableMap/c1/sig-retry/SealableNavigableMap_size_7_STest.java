package com.cedarsoftware.util;

import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableNavigableMap_size_7_STest {

    @Test
    public void testSize() {
        // Create an empty SealableNavigableMap
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<String, Integer>();

        // Verify initial size is zero
        assertEquals("Empty map should have size 0", 0, map.size());

        // Add three entries and verify size
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        assertEquals("Map should contain 3 entries", 3, map.size());

        // Remove one entry and verify size decreases
        map.remove("two");
        assertEquals("After removal size should be 2", 2, map.size());

        // Seal the map – further modifications must be rejected
        ((Sealable) map).seal();

        // Attempt to add a new entry; expect UnsupportedOperationException
        try {
            map.put("four", 4);
            fail("Expected UnsupportedOperationException when modifying a sealed map");
        } catch (UnsupportedOperationException expected) {
            // expected behavior
        }
        // Size must remain unchanged after the failed put
        assertEquals("Size should remain 2 after failed put on sealed map", 2, map.size());

        // Attempt to remove an entry; also expect UnsupportedOperationException
        try {
            map.remove("one");
            fail("Expected UnsupportedOperationException when removing from a sealed map");
        } catch (UnsupportedOperationException expected) {
            // expected behavior
        }
        // Size must still be unchanged
        assertEquals("Size should still be 2 after failed remove on sealed map", 2, map.size());
    }
}
