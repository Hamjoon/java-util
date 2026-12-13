package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_isEmpty_3_SUTest {

    @Test
    public void testIsEmpty() {
        // A newly created CompactMap must be empty
        CompactMap<String, Integer> map = new CompactMap<>();
        assertTrue("New map should be empty", map.isEmpty());

        // Adding a single entry makes it non‑empty
        map.put("one", 1);
        assertFalse("Map with an entry should not be empty", map.isEmpty());

        // Removing the entry returns it to the empty state
        map.remove("one");
        assertTrue("Map should be empty after removing the only entry", map.isEmpty());

        // Adding again and then clearing should also result in an empty map
        map.put("two", 2);
        map.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());
    }
}
