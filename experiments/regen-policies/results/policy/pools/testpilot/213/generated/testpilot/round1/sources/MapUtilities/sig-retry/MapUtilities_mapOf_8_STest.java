package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Iterator;
import java.util.Map.Entry;

public class MapUtilities_mapOf_8_STest {

    @Test
    public void testMapOf() {
        // Normal usage: even number of arguments, mixed key/value types
        Map<String, Integer> map = MapUtilities.mapOf("one", 1, "two", 2, "three", 3);
        assertNotNull("Returned map should not be null", map);
        assertEquals("Map should contain three entries", 3, map.size());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(3), map.get("three"));

        // Verify iteration order is the same as insertion order (LinkedHashMap semantics)
        Iterator<Entry<String, Integer>> it = map.entrySet().iterator();
        Entry<String, Integer> e1 = it.next();
        assertEquals("one", e1.getKey());
        assertEquals(Integer.valueOf(1), e1.getValue());
        Entry<String, Integer> e2 = it.next();
        assertEquals("two", e2.getKey());
        assertEquals(Integer.valueOf(2), e2.getValue());
        Entry<String, Integer> e3 = it.next();
        assertEquals("three", e3.getKey());
        assertEquals(Integer.valueOf(3), e3.getValue());
        assertFalse("No more entries expected", it.hasNext());

        // Edge case: odd number of arguments should throw IllegalArgumentException
        try {
            MapUtilities.mapOf("onlyKey");
            fail("Expected IllegalArgumentException when an odd number of arguments is supplied");
        } catch (IllegalArgumentException expected) {
            // The exact message may vary; we only verify that the exception type is correct.
            assertNotNull("Exception should have a message", expected.getMessage());
        }

        // Edge case: null key and null value are allowed
        Map<String, String> nullMap = MapUtilities.mapOf(null, null);
        assertEquals(1, nullMap.size());
        assertTrue(nullMap.containsKey(null));
        assertNull(nullMap.get(null));
    }
}
