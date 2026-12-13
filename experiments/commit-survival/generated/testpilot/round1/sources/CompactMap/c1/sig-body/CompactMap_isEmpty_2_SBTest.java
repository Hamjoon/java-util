package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() {
        // A newly created CompactMap must report as empty.
        CompactMap<String, Integer> map = new CompactMap<>();
        assertTrue("New CompactMap should be empty", map.isEmpty());

        // After adding an entry it must no longer be empty.
        map.put("key", 42);
        assertFalse("CompactMap with an entry should not be empty", map.isEmpty());

        // Clearing the map should bring it back to the empty state.
        map.clear();
        assertTrue("CompactMap after clear should be empty", map.isEmpty());
    }
}
