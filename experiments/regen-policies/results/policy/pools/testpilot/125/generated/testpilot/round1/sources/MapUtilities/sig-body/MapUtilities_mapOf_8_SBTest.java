package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.Map;
import java.lang.reflect.Field;

public class MapUtilities_mapOf_8_SBTest {

    @Test
    public void testMapOf() {
        // 1. Normal usage – two entries, order preserved, unmodifiable
        Map<String, Integer> map = MapUtilities.mapOf("a", 1, "b", 2);
        assertEquals("Map should contain 2 entries", 2, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));

        // verify insertion order (LinkedHashMap semantics)
        Iterator<String> keyIter = map.keySet().iterator();
        assertEquals("First key should be 'a'", "a", keyIter.next());
        assertEquals("Second key should be 'b'", "b", keyIter.next());

        // map must be unmodifiable
        try {
            map.put("c", 3);
            fail("Expected UnsupportedOperationException when modifying the returned map");
        } catch (UnsupportedOperationException ignored) {
        }

        // 2. Empty map – no arguments
        Map<?, ?> empty = MapUtilities.mapOf();
        assertTrue("Map should be empty when no arguments are supplied", empty.isEmpty());

        // 3. Null var‑args – should behave like empty
        Map<?, ?> nullMap = MapUtilities.mapOf((Object[]) null);
        assertTrue("Map should be empty when null var‑args are supplied", nullMap.isEmpty());

        // 4. Odd number of arguments – should throw IllegalArgumentException
        try {
            MapUtilities.mapOf("onlyKey");
            fail("Expected IllegalArgumentException for odd number of arguments");
        } catch (IllegalArgumentException ignored) {
        }

        // 5. Too many entries – verify that the guard on MAX_ENTRIES works
        try {
            Field maxField = MapUtilities.class.getDeclaredField("MAX_ENTRIES");
            maxField.setAccessible(true);
            int max = (int) maxField.get(null); // static field, instance is null

            // Build an array with (max + 1) key/value pairs
            Object[] tooMany = new Object[(max + 1) * 2];
            for (int i = 0; i < tooMany.length; i++) {
                tooMany[i] = i; // simple distinct objects for keys/values
            }

            MapUtilities.mapOf(tooMany);
            fail("Expected IllegalArgumentException when exceeding MAX_ENTRIES");
        } catch (IllegalArgumentException ignored) {
            // expected outcome
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If MAX_ENTRIES is not accessible, we simply skip this part – the test still validates the other behaviours.
        }
    }
}
