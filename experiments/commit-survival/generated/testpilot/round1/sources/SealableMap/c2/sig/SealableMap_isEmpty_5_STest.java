package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableMap_isEmpty_5_STest {

    @Test
    public void testIsEmpty() {
        // a newly created SealableMap must be empty
        SealableMap<String, Integer> map = new SealableMap<>();
        assertTrue("New map should be empty", map.isEmpty());

        // after adding an entry it must report non‑empty
        map.put("one", 1);
        assertFalse("Map with an entry should not be empty", map.isEmpty());

        // clearing the map returns it to the empty state
        map.clear();
        assertTrue("Map after clear should be empty", map.isEmpty());

        // put another entry, seal the map and verify isEmpty still reflects the content
        map.put("two", 2);
        map.seal();                     // make the map immutable
        assertFalse("Sealed map with an entry should not be empty", map.isEmpty());

        // attempts to modify a sealed map should fail, but isEmpty must still be correct
        try {
            map.put("three", 3);
            fail("Expected UnsupportedOperationException when modifying a sealed map");
        } catch (UnsupportedOperationException ignored) {
            // expected behaviour
        }
        assertFalse("Sealed map should still report non‑empty after failed modification", map.isEmpty());
    }
}
