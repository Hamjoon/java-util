package com.cedarsoftware.util;

import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableNavigableMap_isEmpty_4_STest {

    @Test
    public void testIsEmpty() {
        // Create an empty SealableNavigableMap with explicit type arguments
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<String, Integer>();

        // Initially it must be empty
        assertTrue("Map should be empty right after construction", map.isEmpty());

        // Add an entry and verify it is no longer empty
        map.put("one", 1);
        assertFalse("Map should not be empty after adding an element", map.isEmpty());

        // Remove the entry and verify it becomes empty again
        map.remove("one");
        assertTrue("Map should be empty after removing the only element", map.isEmpty());

        // Add another entry, seal the map and verify isEmpty still reflects the content
        map.put("two", 2);
        // Seal the map via the Sealable interface (the concrete class does not expose a public seal() method)
        ((Sealable) map).seal();
        assertFalse("Sealed map should still report not empty when it contains entries", map.isEmpty());

        // The sealed map cannot be cleared, but we can still query its emptiness
        // (no further modifications are attempted here)
    }
}
