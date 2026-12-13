package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_isEmpty_9_STest {

    @Test
    public void testIsEmpty() {
        // A newly created map must report empty
        CaseInsensitiveMap map = new CaseInsensitiveMap();
        assertTrue("A new map should be empty", map.isEmpty());

        // After adding an entry the map must no longer be empty
        map.put("Key", "Value");
        assertFalse("Map with an entry should not be empty", map.isEmpty());

        // Clearing the map must bring it back to the empty state
        map.clear();
        assertTrue("Map after clear should be empty again", map.isEmpty());
    }
}
