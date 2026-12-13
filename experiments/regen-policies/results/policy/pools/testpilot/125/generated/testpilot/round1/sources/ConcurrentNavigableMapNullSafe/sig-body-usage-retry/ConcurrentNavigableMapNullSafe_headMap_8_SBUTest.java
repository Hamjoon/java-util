package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

public class ConcurrentNavigableMapNullSafe_headMap_8_SBUTest {

    @Test
    public void testHeadMap() {
        // Create a null‑safe concurrent navigable map backed by a SkipListMap
        ConcurrentNavigableMapNullSafe<String, Integer> map =
                new ConcurrentNavigableMapNullSafe<>(new ConcurrentSkipListMap<String, Integer>());

        // Populate the map
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);

        // headMap(K) should be equivalent to headMap(K, false) – exclusive upper bound
        ConcurrentNavigableMap<String, Integer> head = map.headMap("B");

        // Verify that only entries strictly less than "B" are present
        assertEquals("Head map should contain exactly one entry", 1, head.size());
        assertTrue("Head map should contain key \"A\"", head.containsKey("A"));
        assertFalse("Head map should not contain key \"B\"", head.containsKey("B"));
        assertFalse("Head map should not contain key \"C\"", head.containsKey("C"));

        // Verify that the returned map is a live view: modifications affect the original map
        head.put("AA", 10);
        assertEquals("Original map should reflect changes made through head view", Integer.valueOf(10), map.get("AA"));
        assertTrue("Head view should also contain the newly added entry", head.containsKey("AA"));

        // Verify that passing a null key throws NullPointerException (null‑safety contract)
        try {
            map.headMap(null);
            fail("Expected NullPointerException when calling headMap(null)");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
