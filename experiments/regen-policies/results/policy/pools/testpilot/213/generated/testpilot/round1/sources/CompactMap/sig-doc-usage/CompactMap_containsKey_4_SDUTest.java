package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_containsKey_4_SDUTest {

    @Test
    public void testContainsKey() {
        // Create an empty CompactMap
        CompactMap<String, Integer> map = new CompactMap<>();

        // Empty map should not contain any key
        assertFalse("Empty map should not contain key \"a\"", map.containsKey("a"));

        // Populate the map
        map.put("a", 1);
        map.put("b", 2);

        // Keys that were added must be reported as present
        assertTrue("Map should contain key \"a\" after insertion", map.containsKey("a"));
        assertTrue("Map should contain key \"b\" after insertion", map.containsKey("b"));

        // A key that was never added must be reported as absent
        assertFalse("Map should not contain key \"c\" which was never added", map.containsKey("c"));

        // CompactMap supports null keys – verify that behavior
        map.put(null, 99);
        assertTrue("Map should contain null key after insertion", map.containsKey(null));

        // Ensure that calling containsKey does not mutate the map's size
        int sizeBefore = map.size();
        map.containsKey("a");
        map.containsKey("nonexistent");
        assertEquals("Map size must remain unchanged after containsKey calls", sizeBefore, map.size());
    }
}
