package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;
import java.util.Iterator;

public class MapUtilities_mapOf_8_SBDTest {

    @Test
    public void testMapOf() {
        // 1. Normal usage – even number of arguments within limit
        Map<String, Integer> map = MapUtilities.mapOf("a", 1, "b", 2);
        assertEquals("Map should contain two entries", 2, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));

        // Verify insertion order is preserved
        Iterator<String> keyIter = map.keySet().iterator();
        assertEquals("First key should be 'a'", "a", keyIter.next());
        assertEquals("Second key should be 'b'", "b", keyIter.next());

        // Verify the map is immutable
        try {
            map.put("c", 3);
            fail("Expected UnsupportedOperationException when modifying the returned map");
        } catch (UnsupportedOperationException ignored) {
        }

        // 2. Null or empty input returns an empty immutable map
        Map<Object, Object> empty = MapUtilities.mapOf((Object[]) null);
        assertTrue("Map should be empty when null is passed", empty.isEmpty());
        try {
            empty.put("x", "y");
            fail("Expected UnsupportedOperationException on empty map");
        } catch (UnsupportedOperationException ignored) {
        }

        // 3. Odd number of arguments should throw IllegalArgumentException
        try {
            MapUtilities.mapOf("onlyKey");
            fail("Expected IllegalArgumentException for odd number of arguments");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Invalid number of arguments"));
        }

        // 4. More than 10 entries (i.e., >20 arguments) should throw IllegalArgumentException
        Object[] tooMany = new Object[22]; // 11 key/value pairs
        for (int i = 0; i < 22; i++) {
            tooMany[i] = "v" + i;
        }
        try {
            MapUtilities.mapOf(tooMany);
            fail("Expected IllegalArgumentException for too many entries");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Too many entries"));
        }
    }
}
