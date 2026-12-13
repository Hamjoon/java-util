package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#headMap(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_headMap_8_SBUTest {

    @Test
    public void testHeadMap() {
        // Create a map and populate it with a few entries.
        ConcurrentNavigableMap<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);

        // headMap(toKey) should return a view of the map whose keys are *strictly* less than toKey.
        ConcurrentNavigableMap<String, Integer> head = map.headMap("B");

        // Verify the view contains only the expected entry.
        assertEquals("headMap should contain exactly one entry", 1, head.size());
        assertTrue("headMap should contain key \"A\"", head.containsKey("A"));
        assertFalse("headMap should not contain the toKey \"B\"", head.containsKey("B"));
        assertFalse("headMap should not contain keys greater than toKey", head.containsKey("C"));

        // Changes made through the view must be reflected in the original map.
        head.put("AA", 0);
        assertEquals("Modification through headMap must be visible in the original map",
                Integer.valueOf(0), map.get("AA"));

        // Verify that the original map still contains the other entries.
        assertEquals("Original map should still contain key \"B\"", Integer.valueOf(2), map.get("B"));
        assertEquals("Original map should still contain key \"C\"", Integer.valueOf(3), map.get("C"));

        // Passing a null key to headMap should not throw an exception; it should return an empty view
        // according to the null‑safety contract of ConcurrentNavigableMapNullSafe.
        ConcurrentNavigableMap<String, Integer> nullHead = map.headMap(null);
        assertNotNull("headMap(null) should return a non‑null map view", nullHead);
        assertTrue("headMap(null) should be empty", nullHead.isEmpty());
    }
}
