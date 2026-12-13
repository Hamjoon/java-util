package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Iterator;

public class MapUtilities_mapOf_8_SBDTest {

    @Test
    public void testMapOf() {
        // 1. Empty arguments -> empty immutable map
        @SuppressWarnings("unchecked")
        Map<Object, Object> empty = (Map<Object, Object>) MapUtilities.mapOf();
        assertTrue("Map should be empty", empty.isEmpty());
        try {
            empty.put("x", "y");
            fail("Expected UnsupportedOperationException when modifying empty map");
        } catch (UnsupportedOperationException ignored) {
        }

        // 2. Normal usage with a few entries, verify order and immutability
        Map<String, Integer> map = MapUtilities.mapOf(
                "first", 1,
                "second", 2,
                "third", 3
        );
        assertEquals("Map should contain 3 entries", 3, map.size());
        Iterator<String> keyIter = map.keySet().iterator();
        assertEquals("first", keyIter.next());
        assertEquals("second", keyIter.next());
        assertEquals("third", keyIter.next());
        assertFalse("No more keys expected", keyIter.hasNext());

        assertEquals(Integer.valueOf(1), map.get("first"));
        assertEquals(Integer.valueOf(2), map.get("second"));
        assertEquals(Integer.valueOf(3), map.get("third"));

        try {
            map.put("fourth", 4);
            fail("Expected UnsupportedOperationException when modifying map");
        } catch (UnsupportedOperationException ignored) {
        }

        // 3. Odd number of arguments should throw IllegalArgumentException
        try {
            MapUtilities.mapOf("onlyKey");
            fail("Expected IllegalArgumentException for odd number of arguments");
        } catch (IllegalArgumentException expected) {
            assertEquals("Invalid number of arguments; keys and values must be paired.", expected.getMessage());
        }

        // 4. Exceeding the maximum allowed entries (10) should throw IllegalArgumentException
        // Build 11 key/value pairs (22 arguments)
        Object[] tooMany = new Object[22];
        for (int i = 0; i < 22; i += 2) {
            tooMany[i] = "k" + (i / 2);
            tooMany[i + 1] = i / 2;
        }
        try {
            MapUtilities.mapOf(tooMany);
            fail("Expected IllegalArgumentException for too many entries");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().startsWith("Too many entries"));
        }
    }
}
