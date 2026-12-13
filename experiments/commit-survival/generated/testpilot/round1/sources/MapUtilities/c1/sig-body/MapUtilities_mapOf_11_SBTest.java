package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;
import java.util.Iterator;
import java.util.Map.Entry;

/**
 * Tests for {@link MapUtilities#mapOf(Object, Object, Object, Object, Object, Object, Object, Object)}.
 */
public class MapUtilities_mapOf_11_SBTest {

    @Test
    public void testMapOf() {
        // Create the map with four distinct key/value pairs
        Map<String, Integer> map = MapUtilities.mapOf(
                "first", 1,
                "second", 2,
                "third", 3,
                "fourth", 4);

        // Verify the map contains exactly four entries
        assertEquals("Map should contain 4 entries", 4, map.size());

        // Verify each key maps to the expected value
        assertThat(map.get("first"), Matchers.is(1));
        assertThat(map.get("second"), Matchers.is(2));
        assertThat(map.get("third"), Matchers.is(3));
        assertThat(map.get("fourth"), Matchers.is(4));

        // Verify insertion order is preserved (LinkedHashMap semantics)
        Iterator<Entry<String, Integer>> it = map.entrySet().iterator();
        assertTrue(it.hasNext());
        Entry<String, Integer> e1 = it.next();
        assertEquals("first", e1.getKey());
        assertEquals(Integer.valueOf(1), e1.getValue());

        assertTrue(it.hasNext());
        Entry<String, Integer> e2 = it.next();
        assertEquals("second", e2.getKey());
        assertEquals(Integer.valueOf(2), e2.getValue());

        assertTrue(it.hasNext());
        Entry<String, Integer> e3 = it.next();
        assertEquals("third", e3.getKey());
        assertEquals(Integer.valueOf(3), e3.getValue());

        assertTrue(it.hasNext());
        Entry<String, Integer> e4 = it.next();
        assertEquals("fourth", e4.getKey());
        assertEquals(Integer.valueOf(4), e4.getValue());

        assertFalse("No more entries should be present", it.hasNext());

        // Verify the map is unmodifiable
        try {
            map.put("extra", 5);
            fail("Expected UnsupportedOperationException when modifying the returned map");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        try {
            map.remove("first");
            fail("Expected UnsupportedOperationException when removing from the returned map");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }
}
