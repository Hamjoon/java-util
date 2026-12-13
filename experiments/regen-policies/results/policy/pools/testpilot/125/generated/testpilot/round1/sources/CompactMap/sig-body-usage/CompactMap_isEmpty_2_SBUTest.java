package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_isEmpty_2_SBUTest {

    @Test
    public void testIsEmpty() {
        // A newly created CompactMap must be empty.
        CompactMap<String, Integer> map = new CompactMap<>();
        assertTrue("A new CompactMap should be empty", map.isEmpty());

        // Adding an entry should make it non‑empty.
        map.put("one", 1);
        assertFalse("CompactMap with an entry should not be empty", map.isEmpty());

        // Removing all entries (clear) should return it to the empty state.
        map.clear();
        assertTrue("CompactMap after clear() should be empty again", map.isEmpty());
    }
}
