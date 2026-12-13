package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class CompactMap_putAll_9_STest {

    @Test
    public void testPutAll() {
        // initial CompactMap with two entries
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);

        // map to be merged – overwrites "b" and adds "c"
        Map<String, Integer> other = new HashMap<>();
        other.put("b", 20);
        other.put("c", 3);

        map.putAll(other);

        // verify size and values after merge
        assertEquals("Map should contain three entries after putAll", 3, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(20), map.get("b"));
        assertEquals(Integer.valueOf(3), map.get("c"));

        // merging an empty map must not change the map
        Map<String, Integer> empty = new HashMap<>();
        map.putAll(empty);
        assertEquals("Size should remain unchanged after putting an empty map", 3, map.size());

        // merging a map with a null value should store the null
        Map<String, Integer> withNull = new HashMap<>();
        withNull.put("d", null);
        map.putAll(withNull);
        assertTrue("Map should contain key 'd' after putAll with null value", map.containsKey("d"));
        assertNull("Value for key 'd' should be null", map.get("d"));
        assertEquals("Size should increase after adding a new key with null value", 4, map.size());

        // passing null to putAll should be a no‑op (CompactMap tolerates null arguments)
        // It must not throw an exception and must leave the map unchanged.
        try {
            map.putAll(null);
        } catch (Exception e) {
            fail("CompactMap.putAll(null) should not throw any exception, but threw: " + e);
        }
        assertEquals("Size should remain unchanged after putAll(null)", 4, map.size());
        assertTrue("Map should still contain key 'd'", map.containsKey("d"));
        assertNull("Value for key 'd' should still be null", map.get("d"));
    }
}
